package com.universalblock.managers;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Applies the effects of a block change right away.
 *
 * Keeps {@link BlockManager} from knowing about visibility and the hooks directly.
 */
public final class EffectManager {

    private final UniversalBlock plugin;
    private final VisibilityManager visibilityManager;
    private final TabListManager tabListManager;
    private final HookManager hookManager;
    private final BlockManager blockManager;

    public EffectManager(UniversalBlock plugin, VisibilityManager visibilityManager,
                         TabListManager tabListManager, HookManager hookManager,
                         BlockManager blockManager) {
        this.plugin = plugin;
        this.visibilityManager = visibilityManager;
        this.tabListManager = tabListManager;
        this.hookManager = hookManager;
        this.blockManager = blockManager;
    }

    /** Applies every flag a change touched, including the ones pulled in as dependencies. */
    public void onMaskChanged(UUID viewer, UUID target, long beforeMask, long afterMask) {
        Player viewerP = Bukkit.getPlayer(viewer);
        Player targetP = Bukkit.getPlayer(target);
        long changed = beforeMask ^ afterMask;

        if (viewerP != null && targetP != null) {
            if ((changed & BlockFlag.VISIBILITY.mask()) != 0L) {
                visibilityManager.apply(viewerP, targetP);
            }
            // showPlayer can put the target back in the list, so TAB gets reapplied whenever
            // VISIBILITY changes, even if its own bit stayed on.
            if ((changed & (BlockFlag.TAB.mask() | BlockFlag.VISIBILITY.mask())) != 0L) {
                tabListManager.apply(viewerP, targetP);
            }
        }
        for (BlockFlag flag : BlockFlag.values()) {
            if ((changed & flag.mask()) != 0L) {
                hookManager.onFlagChanged(
                        viewerP, targetP, flag, (afterMask & flag.mask()) != 0L);
            }
        }
    }

    /** Reapplies everything for a pair (after toggling all or unblocking). */
    public void onBulkChanged(UUID viewer, UUID target) {
        Player viewerP = Bukkit.getPlayer(viewer);
        Player targetP = Bukkit.getPlayer(target);

        if (viewerP != null && targetP != null) {
            visibilityManager.apply(viewerP, targetP);
            tabListManager.apply(viewerP, targetP);
        }
        for (BlockFlag flag : BlockFlag.values()) {
            if (flag == BlockFlag.VISIBILITY) {
                continue;
            }
            hookManager.onFlagChanged(viewerP, targetP, flag, blockManager.isBlocked(viewer, target, flag));
        }
    }
}
