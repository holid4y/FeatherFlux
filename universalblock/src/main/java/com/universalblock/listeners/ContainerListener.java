package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.hooks.CoreProtectHook;
import com.universalblock.hooks.GriefPreventionHook;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Mutual container blocking, without running CoreProtect lookups on the main thread. */
public final class ContainerListener implements Listener {

    private final UniversalBlock plugin;

    public ContainerListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player opener)) {
            return;
        }
        List<Block> blocks = resolveBlocks(event.getInventory().getHolder());
        if (blocks.isEmpty()) {
            return;
        }
        CoreProtectHook coreProtect = plugin.getHookManager().getHook(CoreProtectHook.class)
                .filter(CoreProtectHook::isEnabled).orElse(null);
        GriefPreventionHook griefPrevention = plugin.getHookManager().getHook(GriefPreventionHook.class)
                .filter(GriefPreventionHook::isEnabled).orElse(null);
        if (coreProtect == null && griefPrevention == null) {
            return;
        }

        if (coreProtect == null || blocks.stream().allMatch(coreProtect::hasCachedContainerOwner)) {
            List<UUID> owners = blocks.stream()
                    .map(block -> resolveCachedOwner(block, coreProtect, griefPrevention))
                    .toList();
            denyIfNeeded(event, opener, owners);
            return;
        }

        // CoreProtect lookups have to be async. Stop the first open and only reopen once the owner
        // is known, so there's no lag and no single frame of access.
        event.setCancelled(true);
        Inventory inventory = event.getInventory();
        coreProtect.resolveContainerOwners(blocks, owners -> {
            if (!plugin.isEnabled() || !coreProtect.isEnabled() || !opener.isOnline()) {
                return;
            }
            List<UUID> resolved = new ArrayList<>(owners.size());
            for (int i = 0; i < owners.size(); i++) {
                UUID owner = owners.get(i);
                if (owner == null && griefPrevention != null) {
                    owner = griefPrevention.getClaimOwner(blocks.get(i).getLocation()).orElse(null);
                }
                resolved.add(owner);
            }
            if (isBlocked(opener.getUniqueId(), resolved)) {
                plugin.getMessages().send(opener, "container-bloqueado");
            } else {
                opener.openInventory(inventory);
            }
        });
    }

    private UUID resolveCachedOwner(Block block, CoreProtectHook coreProtect,
                                    GriefPreventionHook griefPrevention) {
        if (coreProtect != null) {
            UUID owner = coreProtect.getCachedContainerOwner(block).orElse(null);
            if (owner != null) {
                return owner;
            }
        }
        return griefPrevention == null ? null
                : griefPrevention.getClaimOwner(block.getLocation()).orElse(null);
    }

    private void denyIfNeeded(InventoryOpenEvent event, Player opener, List<UUID> owners) {
        if (isBlocked(opener.getUniqueId(), owners)) {
            event.setCancelled(true);
            plugin.getMessages().send(opener, "container-bloqueado");
        }
    }

    private boolean isBlocked(UUID opener, List<UUID> owners) {
        for (UUID owner : owners) {
            if (owner == null || owner.equals(opener)) {
                continue;
            }
            if (plugin.getBlockManager().isBlocked(opener, owner, BlockFlag.CONTAINERS)
                    || plugin.getBlockManager().isBlockedConsideringOffline(
                    owner, opener, BlockFlag.CONTAINERS)) {
                return true;
            }
        }
        return false;
    }

    private List<Block> resolveBlocks(InventoryHolder holder) {
        List<Block> blocks = new ArrayList<>(2);
        if (holder instanceof DoubleChest doubleChest) {
            addChestSide(blocks, doubleChest.getLeftSide());
            addChestSide(blocks, doubleChest.getRightSide());
        } else if (holder instanceof Container container) {
            blocks.add(container.getBlock());
        }
        return blocks;
    }

    private void addChestSide(List<Block> blocks, InventoryHolder side) {
        if (side instanceof Container container) {
            blocks.add(container.getBlock());
        }
    }
}
