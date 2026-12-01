package com.universalblock.hooks;

import com.universalblock.api.BlockFlag;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;

/**
 * An optional hook into another plugin.
 *
 * If that plugin isn't installed the hook just stays off and the GUI marks the flag as
 * unavailable.
 *
 * Adding a new one means implementing this and registering it in {@link HookManager}.
 */
public interface Hook {

    /** Bukkit plugin name this hook needs (e.g. "TAB"). */
    String pluginName();

    /** Flags this hook handles. */
    Set<BlockFlag> handledFlags();

    /** {@code true} when the plugin was found and the hook is running. */
    boolean isEnabled();

    /** Tries to turn the hook on. Must never throw. */
    void enable();

    /** Cleans up on disable. */
    default void disable() {
    }

    /**
     * A flag this hook handles just changed. Apply it right away if possible.
     */
    default void onFlagChanged(Player viewer, Player target, BlockFlag flag, boolean enabled) {
    }

    /** Reapplies state once a player finishes joining. */
    default void onPlayerReady(Player player) {
    }

    /** Reloads config values only, without registering listeners twice. */
    default void reload() {
    }

    /** Drops temporary state for a session that ended. */
    default void onPlayerQuit(UUID player) {
    }
}
