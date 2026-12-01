package net.featherflux.origins.api;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.entity.Player;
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

/**
 * Base for every power. All hooks have empty defaults, override what you need.
 *
 * {@link #onDamage(EntityDamageEvent)} fires for the victim (cast to
 * {@code EntityDamageByEntityEvent} if you need the attacker),
 * {@link #onDamageByEntity(EntityDamageByEntityEvent)} fires for the attacker, projectiles
 * included, and {@link #onTick(Player)} runs once a second from the global tick.
 */
public interface PowerType {

    String getId();

    void onApply(Player player);

    void onRemove(Player player);

    default void onDamage(EntityDamageEvent e) {}

    default void onDamageByEntity(EntityDamageByEntityEvent e) {}

    default void onMove(PlayerMoveEvent e) {}

    /**
     * Called from the single global scheduler for each online player that has this power, at the
     * rate declared by {@link #getTickCadence()}. Never called for {@link TickCadence#EVENT_ONLY}.
     */
    default void onTick(Player player) {}

    /**
     * How often {@link #onTick} should be dispatched. {@code AbstractPower} narrows the default to
     * {@link TickCadence#EVENT_ONLY} automatically for classes that don't override {@code onTick}.
     */
    default TickCadence getTickCadence() {
        return TickCadence.EVERY_SECOND;
    }

    default void onFoodChange(FoodLevelChangeEvent e) {}

    default void onItemConsume(PlayerItemConsumeEvent e) {}

    default void onBlockBreak(BlockBreakEvent e) {}

    default void onBlockDropItem(BlockDropItemEvent e) {}

    default void onArmorChange(PlayerArmorChangeEvent e) {}

    default void onInteract(PlayerInteractEvent e) {}

    default void onEntityTarget(EntityTargetEvent e) {}

    default void onPotionEffect(EntityPotionEffectEvent e) {}

    default void onBedEnter(PlayerBedEnterEvent e) {}

    default void onProjectileLaunch(PlayerLaunchProjectileEvent e) {}

    default void onProjectileHit(ProjectileHitEvent e) {}

    default void onEntityDeath(org.bukkit.event.entity.EntityDeathEvent e) {}

    /** Fired when the player completes a merchant purchase (villager / wandering trader). */
    default void onVillagerTrade(io.papermc.paper.event.player.PlayerPurchaseEvent e) {}
}
