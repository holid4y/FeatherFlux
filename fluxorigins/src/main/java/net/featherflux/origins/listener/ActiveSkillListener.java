package net.featherflux.origins.listener;

import net.featherflux.origins.FluxOrigins;
import net.featherflux.origins.api.ActivePowerType;
import net.featherflux.origins.api.PowerType;
import net.featherflux.origins.registry.PlayerOriginData;
import net.featherflux.origins.util.CooldownUtil;
import net.featherflux.origins.util.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

/** Active-skill input: sneak + swap-hands (F). Triggers the origin's single ActivePowerType. */
public class ActiveSkillListener implements Listener {

    private final FluxOrigins plugin;

    public ActiveSkillListener(FluxOrigins plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent e) {
        Player player = e.getPlayer();
        if (!player.isSneaking()) {
            return; // F without crouch -> normal hand swap, left untouched
        }
        PlayerOriginData data = plugin.data().get(player.getUniqueId());
        if (data == null || !data.hasOrigin()) {
            return; // plugin isn't managing this player yet -> leave the vanilla swap alone
        }

        ActivePowerType active = findActive(data);
        if (active == null) {
            return; // passive-only origin: preserve the normal hand swap
        }
        // Crouch + F belongs to the active skill only when this origin actually has one.
        e.setCancelled(true);

        try {
            // Precondition gate (e.g. "must be in water"): consumes the input, never starts the
            // cooldown. The power itself gives the player feedback about why it didn't fire.
            if (!active.canActivate(player)) {
                plugin.log().debug(player.getName() + " tried " + active.getId()
                        + " but canActivate() denied it.");
                return;
            }

            long cooldownTicks = Math.max(0L, active.getCooldownTicks(player));
            if (cooldownTicks > 0
                    && !CooldownUtil.isReady(data.getCooldowns(), active.getId(), cooldownTicks)) {
                long remaining = CooldownUtil.remainingSeconds(
                        data.getCooldowns(), active.getId(), cooldownTicks);
                player.sendActionBar(TextUtil.msg("§cHabilidade em recarga: §f" + remaining + "s"));
                plugin.log().debug(player.getName() + " tried " + active.getId()
                        + " but it's on cooldown (" + remaining + "s).");
                return;
            }

            plugin.log().debug(player.getName() + " activating skill: " + active.getId());
            active.onActivate(player);
            CooldownUtil.trigger(data.getCooldowns(), active.getId());
            plugin.data().persistence().save(player.getUniqueId(), data.getOrigin().id(),
                    data.getProgressMap(), data.getCooldowns());
        } catch (Exception ex) {
            plugin.log().warn("Active skill error in " + active.getId()
                    + " for " + player.getName(), ex);
        }
    }

    /**
     * If a skill item gets dropped anyway (death, some other plugin), cancel it. Shouldn't happen
     * since the swap itself is cancelled.
     */
    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        // Currently a no-op guard; extend if specific skill items are introduced in the future.
    }

    private ActivePowerType findActive(PlayerOriginData data) {
        for (PowerType power : data.getPowers()) {
            if (power instanceof ActivePowerType active) {
                return active;
            }
        }
        return null;
    }
}
