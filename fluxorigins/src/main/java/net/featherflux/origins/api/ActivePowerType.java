package net.featherflux.origins.api;

import org.bukkit.entity.Player;

/**
 * A power that can be triggered manually with the active-skill input (sneak + swap hands / F).
 * Each origin has at most one {@code ActivePowerType}.
 */
public interface ActivePowerType extends PowerType {

    void onActivate(Player player);

    /** Cooldown in ticks. Return 0 for no cooldown. */
    long getCooldownTicks(Player player);

    /**
     * Checked before {@link #onActivate}. Return false when the skill can't fire right now (like
     * the shark's dash out of water). A false here uses up the key press but not the cooldown, so
     * tell the player why on the action bar.
     */
    default boolean canActivate(Player player) {
        return true;
    }
}
