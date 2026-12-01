package net.featherflux.origins.listener;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import net.featherflux.origins.FluxOrigins;
import net.featherflux.origins.api.PowerType;
import net.featherflux.origins.registry.PlayerOriginData;
import net.featherflux.origins.util.SitStackUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.function.Consumer;

/**
 * Single listener that fans every relevant Bukkit event out to the active powers of the
 * relevant player. See {@link PowerType} for the victim/attacker dispatch convention.
 */
public class PowerEventListener implements Listener {

    private final FluxOrigins plugin;

    public PowerEventListener(FluxOrigins plugin) {
        this.plugin = plugin;
    }

    private void dispatch(Player player, Consumer<PowerType> action) {
        if (player == null) {
            return;
        }
        PlayerOriginData data = plugin.data().get(player.getUniqueId());
        if (data == null) {
            return;
        }
        for (PowerType power : data.getPowers()) {
            try {
                action.accept(power);
            } catch (Exception e) {
                plugin.log().warn("Power " + power.getId() + " failed for " + player.getName(), e);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        // Victim-side: fire for the player being hurt.
        if (e.getEntity() instanceof Player victim) {
            dispatch(victim, p -> p.onDamage(e));
        }

        // Attacker-side: only run if the event is still live, a victim's immunity power may have
        // already cancelled it, and we must not inflate damage on a cancelled event.
        if (e instanceof EntityDamageByEntityEvent ede && !ede.isCancelled()) {
            Player attacker = resolveAttacker(ede.getDamager());
            if (attacker != null) {
                plugin.log().debug(attacker.getName() + " attacking "
                        + ede.getEntity().getType() + " base=" + String.format("%.2f", ede.getDamage()));
                dispatch(attacker, p -> p.onDamageByEntity(ede));
                plugin.log().debug("  -> final damage=" + String.format("%.2f", ede.getDamage()));
            }
        }
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player p) {
            return p;
        }
        if (damager instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            return p;
        }
        return null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (!e.hasChangedPosition()) {
            return;
        }
        dispatch(e.getPlayer(), p -> p.onMove(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onFood(FoodLevelChangeEvent e) {
        if (e.getEntity() instanceof Player player) {
            dispatch(player, p -> p.onFoodChange(e));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        dispatch(e.getPlayer(), p -> p.onItemConsume(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent e) {
        dispatch(e.getPlayer(), p -> p.onBlockBreak(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDrop(BlockDropItemEvent e) {
        dispatch(e.getPlayer(), p -> p.onBlockDropItem(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onArmorChange(PlayerArmorChangeEvent e) {
        dispatch(e.getPlayer(), p -> p.onArmorChange(e));
    }

    /**
     * Not {@code ignoreCancelled}: Bukkit reports every air click as cancelled (there is no block to
     * use), so that flag silently dropped all RIGHT_CLICK_AIR input. Only skip when the item use
     * itself was denied too, i.e. another plugin really cancelled it.
     */
    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.useItemInHand() == Event.Result.DENY && e.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        dispatch(e.getPlayer(), p -> p.onInteract(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent e) {
        if (e.getTarget() instanceof Player target) {
            dispatch(target, p -> p.onEntityTarget(e));
            // A player riding (or being ridden by) another via plugins like GSit's
            // player-sit counts as the same "target" for protective powers, e.g. a
            // feline's creeper-scare aura should also cover whoever it's stacked with.
            for (Player linked : SitStackUtil.linkedPlayers(target)) {
                if (e.isCancelled()) {
                    break;
                }
                dispatch(linked, p -> p.onEntityTarget(e));
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionEffect(EntityPotionEffectEvent e) {
        if (e.getEntity() instanceof Player player) {
            dispatch(player, p -> p.onPotionEffect(e));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBedEnter(PlayerBedEnterEvent e) {
        dispatch(e.getPlayer(), p -> p.onBedEnter(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileLaunch(PlayerLaunchProjectileEvent e) {
        dispatch(e.getPlayer(), p -> p.onProjectileLaunch(e));
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent e) {
        if (e.getEntity().getShooter() instanceof Player shooter) {
            dispatch(shooter, p -> p.onProjectileHit(e));
        }
    }

    @EventHandler
    public void onEntityDeath(org.bukkit.event.entity.EntityDeathEvent e) {
        if (e.getEntity().getKiller() != null) {
            dispatch(e.getEntity().getKiller(), p -> p.onEntityDeath(e));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPurchase(io.papermc.paper.event.player.PlayerPurchaseEvent e) {
        dispatch(e.getPlayer(), p -> p.onVillagerTrade(e));
    }
}
