package com.universalblock.managers;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hides players per pair and per reason. A hook can't reveal a target that's still hidden by
 * the VISIBILITY flag or by another hook.
 */
public final class VisibilityManager {

    private static final String BASE_REASON = "visibility";

    private final UniversalBlock plugin;
    private final BlockManager blockManager;
    private final Map<UUID, Map<UUID, Set<String>>> reasons = new ConcurrentHashMap<>();
    private final Map<UUID, Set<UUID>> hiddenByUs = new ConcurrentHashMap<>();

    public VisibilityManager(UniversalBlock plugin, BlockManager blockManager) {
        this.plugin = plugin;
        this.blockManager = blockManager;
    }

    public void apply(Player viewer, Player target) {
        if (viewer == null || target == null || viewer.equals(target)) {
            return;
        }
        setReason(viewer, target, BASE_REASON, blockManager.isBlocked(
                viewer.getUniqueId(), target.getUniqueId(), BlockFlag.VISIBILITY));
    }

    /** Temporary reason used by hooks like GSit. Main thread only. */
    public void setAuxiliaryHidden(Player viewer, Player target, String reason, boolean hidden) {
        if (reason == null || reason.isBlank() || BASE_REASON.equals(reason)
                || viewer == null || target == null || viewer.equals(target)) {
            return;
        }
        setReason(viewer, target, reason, hidden);
    }

    private void setReason(Player viewer, Player target, String reason, boolean hidden) {
        UUID viewerId = viewer.getUniqueId();
        UUID targetId = target.getUniqueId();
        Map<UUID, Set<String>> viewerReasons = reasons.get(viewerId);
        if (!hidden && (viewerReasons == null || !viewerReasons.containsKey(targetId))) {
            Set<UUID> ours = hiddenByUs.get(viewerId);
            if (ours != null && ours.remove(targetId)) {
                if (!viewer.canSee(target)) {
                    viewer.showPlayer(plugin, target);
                }
                if (ours.isEmpty()) {
                    hiddenByUs.remove(viewerId);
                }
            }
            return;
        }
        if (viewerReasons == null) {
            viewerReasons = new ConcurrentHashMap<>();
            reasons.put(viewerId, viewerReasons);
        }
        Set<String> targetReasons = viewerReasons.get(targetId);
        if (targetReasons == null) {
            targetReasons = ConcurrentHashMap.newKeySet();
            viewerReasons.put(targetId, targetReasons);
        }
        if (hidden) {
            targetReasons.add(reason);
        } else {
            targetReasons.remove(reason);
        }

        Set<UUID> viewerHidden = hiddenByUs.computeIfAbsent(
                viewerId, ignored -> ConcurrentHashMap.newKeySet());
        if (!targetReasons.isEmpty()) {
            if (viewer.canSee(target)) {
                viewer.hidePlayer(plugin, target);
            }
            viewerHidden.add(targetId);
            return;
        }

        viewerReasons.remove(targetId);
        if (viewerReasons.isEmpty()) {
            reasons.remove(viewerId);
        }
        if (viewerHidden.remove(targetId) && !viewer.canSee(target)) {
            viewer.showPlayer(plugin, target);
        }
        if (viewerHidden.isEmpty()) {
            hiddenByUs.remove(viewerId);
        }
    }

    public void applyForViewer(Player viewer) {
        for (Player target : Bukkit.getOnlinePlayers()) {
            apply(viewer, target);
            reapplyReasons(viewer, target);
        }
    }

    public void applyForTarget(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            apply(viewer, target);
            reapplyReasons(viewer, target);
        }
    }

    private void reapplyReasons(Player viewer, Player target) {
        Set<String> active = reasons.getOrDefault(viewer.getUniqueId(), Map.of())
                .get(target.getUniqueId());
        if (active != null && !active.isEmpty() && viewer.canSee(target)) {
            viewer.hidePlayer(plugin, target);
        }
    }

    public void clear(UUID viewer) {
        reasons.remove(viewer);
        hiddenByUs.remove(viewer);
    }

    public void forgetTarget(UUID target) {
        for (Map.Entry<UUID, Map<UUID, Set<String>>> entry : reasons.entrySet()) {
            Map<UUID, Set<String>> map = entry.getValue();
            map.remove(target);
            if (map.isEmpty()) {
                reasons.remove(entry.getKey(), map);
            }
        }
        // Kept so visibility can be restored after an offline unblock + rejoin.
    }

    /** Removes only UniversalBlock's own hides on disable/reload. */
    public void shutdown() {
        for (Map.Entry<UUID, Set<UUID>> entry : hiddenByUs.entrySet()) {
            Player viewer = Bukkit.getPlayer(entry.getKey());
            if (viewer == null) {
                continue;
            }
            for (UUID targetId : entry.getValue()) {
                Player target = Bukkit.getPlayer(targetId);
                if (target != null) {
                    viewer.showPlayer(plugin, target);
                }
            }
        }
        reasons.clear();
        hiddenByUs.clear();
    }
}
