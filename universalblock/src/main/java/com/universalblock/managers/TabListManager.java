package com.universalblock.managers;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-pair TAB list handling with Paper 26.1's own API.
 *
 * {@link Player#unlistPlayer(Player)} tells us whether we actually removed the entry, so
 * undoing a flag never reverts another plugin's vanish or unlist.
 */
public final class TabListManager {

    private final BlockManager blockManager;
    private final Map<UUID, Set<UUID>> unlistedByUs = new ConcurrentHashMap<>();
    private final BukkitTask reconcileTask;

    public TabListManager(UniversalBlock plugin, BlockManager blockManager) {
        this.blockManager = blockManager;
        this.reconcileTask = Bukkit.getScheduler().runTaskTimer(
                plugin, this::reconcile, 20L, 20L);
    }

    public void apply(Player viewer, Player target) {
        if (viewer == null || target == null || viewer.equals(target)) {
            return;
        }
        UUID viewerId = viewer.getUniqueId();
        UUID targetId = target.getUniqueId();
        Set<UUID> targets = unlistedByUs.computeIfAbsent(
                viewerId, ignored -> ConcurrentHashMap.newKeySet());

        if (blockManager.isBlocked(viewerId, targetId, BlockFlag.TAB)) {
            if (viewer.isListed(target) && viewer.unlistPlayer(target)) {
                targets.add(targetId);
            }
            cleanupEmpty(viewerId, targets);
            return;
        }

        boolean removedByUs = targets.remove(targetId);
        if (removedByUs && viewer.canSee(target) && !viewer.isListed(target)) {
            try {
                viewer.listPlayer(target);
            } catch (IllegalStateException ignored) {
                // Another plugin hid the target between canSee and listPlayer, don't reveal it.
            }
        }
        cleanupEmpty(viewerId, targets);
    }

    public void applyForViewer(Player viewer) {
        for (Player target : Bukkit.getOnlinePlayers()) {
            apply(viewer, target);
        }
    }

    public void applyForTarget(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            apply(viewer, target);
        }
    }

    public void clear(UUID viewer) {
        unlistedByUs.remove(viewer);
    }

    public void forgetTarget(UUID target) {
        // Kept so we can relist after an offline unblock + rejoin.
    }

    /** Restores only the entries this manager removed. */
    public void shutdown() {
        reconcileTask.cancel();
        for (Map.Entry<UUID, Set<UUID>> entry : unlistedByUs.entrySet()) {
            Player viewer = Bukkit.getPlayer(entry.getKey());
            if (viewer == null) {
                continue;
            }
            for (UUID targetId : entry.getValue()) {
                Player target = Bukkit.getPlayer(targetId);
                if (target != null && viewer.canSee(target) && !viewer.isListed(target)) {
                    try {
                        viewer.listPlayer(target);
                    } catch (IllegalStateException ignored) {
                        // Leave other plugins' hides alone.
                    }
                }
            }
        }
        unlistedByUs.clear();
    }

    /** Undoes relists from TAB or other plugins without looping over every online pair. */
    private void reconcile() {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            UUID viewerId = viewer.getUniqueId();
            for (UUID targetId : blockManager.getBlockedTargets(viewerId)) {
                if (!blockManager.isBlocked(viewerId, targetId, BlockFlag.TAB)) {
                    continue;
                }
                Player target = Bukkit.getPlayer(targetId);
                if (target != null) {
                    apply(viewer, target);
                }
            }
        }
    }

    private void cleanupEmpty(UUID viewer, Set<UUID> targets) {
        if (targets.isEmpty()) {
            unlistedByUs.remove(viewer, targets);
        }
    }
}
