package com.universalblock.api;

import com.universalblock.managers.BlockManager;
import com.universalblock.model.PlayerBlockSettings;
import org.bukkit.OfflinePlayer;

import java.util.UUID;

/**
 * Public API for other plugins.
 *
 * Example:
 * <pre>{@code
 * BlockAPI.isBlocked(viewer, target, BlockFlag.CHAT);
 * BlockAPI.isBlocked(viewer, target, BlockFlag.VOICE);
 * BlockAPI.getSettings(viewer, target);
 * BlockAPI.setBlocked(viewer, target, BlockFlag.CHAT, true);
 * }</pre>
 *
 * Every check reads the in-memory cache of the online viewer, so it's cheap.
 */
public final class BlockAPI {

    private static volatile BlockManager blockManager;

    private BlockAPI() {
    }

    /** Called by the plugin on enable. */
    public static void init(BlockManager manager) {
        blockManager = manager;
    }

    /** Cleared on disable/reload. */
    public static void shutdown() {
        blockManager = null;
    }

    /** {@code true} once the plugin has set the API up. */
    public static boolean isReady() {
        return blockManager != null;
    }

    /** Whether {@code viewer} blocked {@code target} on this flag. */
    public static boolean isBlocked(UUID viewer, UUID target, BlockFlag flag) {
        return blockManager != null && blockManager.isBlocked(viewer, target, flag);
    }

    /** Same, for {@link OfflinePlayer}. */
    public static boolean isBlocked(OfflinePlayer viewer, OfflinePlayer target, BlockFlag flag) {
        return viewer != null && target != null
                && isBlocked(viewer.getUniqueId(), target.getUniqueId(), flag);
    }

    /**
     * Returns a copy. Changing it doesn't touch the cache or the database, use
     * {@link #setBlocked(UUID, UUID, BlockFlag, boolean)} for that.
     */
    public static PlayerBlockSettings getSettings(UUID viewer, UUID target) {
        return blockManager == null ? new PlayerBlockSettings(target) : blockManager.getSettings(viewer, target);
    }

    /** Same, for {@link OfflinePlayer}. */
    public static PlayerBlockSettings getSettings(OfflinePlayer viewer, OfflinePlayer target) {
        return viewer == null || target == null
                ? new PlayerBlockSettings(target == null ? null : target.getUniqueId())
                : getSettings(viewer.getUniqueId(), target.getUniqueId());
    }

    /**
     * Sets a flag and applies the effect right away.
     *
     * @return {@code true} if something changed.
     */
    public static boolean setBlocked(UUID viewer, UUID target, BlockFlag flag, boolean enabled) {
        return blockManager != null && blockManager.setBlocked(viewer, target, flag, enabled);
    }

    /** Same, for {@link OfflinePlayer}. */
    public static boolean setBlocked(OfflinePlayer viewer, OfflinePlayer target, BlockFlag flag, boolean enabled) {
        return viewer != null && target != null
                && setBlocked(viewer.getUniqueId(), target.getUniqueId(), flag, enabled);
    }
}
