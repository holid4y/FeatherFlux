package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.hooks.GriefPreventionHook;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps a player out of another player's claim when {@link BlockFlag#CLAIM_ENTRY} is
 * blocked either way. Uses GriefPrevention to find the owner.
 *
 * Covers walking and teleports. It only checks when the block changes, and the owner can be
 * offline.
 */
public final class MovementListener implements Listener {

    private final UniversalBlock plugin;
    // Message cooldown per player.
    private final Map<UUID, Long> lastMessage = new ConcurrentHashMap<>();

    public MovementListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) {
            return;
        }
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || sameBlock(from, to)) {
            return;
        }
        Player player = event.getPlayer();
        if (isEntryBlocked(player, from, to)) {
            // Put them back where they were (outside the claim) without trapping them.
            Location safe = from.clone();
            safe.setX(from.getBlockX() + 0.5);
            safe.setZ(from.getBlockZ() + 0.5);
            event.setTo(safe);
            notify(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }
        Player player = event.getPlayer();
        if (isEntryBlocked(player, from, to)) {
            event.setCancelled(true);
            notify(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastMessage.remove(event.getPlayer().getUniqueId());
    }

    /**
     * {@code true} if the player is <b>entering</b> a claim whose owner has a mutual CLAIM_ENTRY
     * block. If they were already inside that same claim it doesn't count, so turning the block
     * on while someone is inside doesn't trap them.
     */
    private boolean isEntryBlocked(Player player, Location from, Location to) {
        GriefPreventionHook gp = plugin.getHookManager().getHook(GriefPreventionHook.class)
                .filter(GriefPreventionHook::isEnabled).orElse(null);
        if (gp == null) {
            return false;
        }
        Optional<UUID> ownerTo = gp.getClaimOwner(to);
        if (ownerTo.isEmpty() || ownerTo.get().equals(player.getUniqueId())) {
            return false;
        }
        UUID ownerId = ownerTo.get();

        boolean blocked = plugin.getBlockManager().isBlocked(player.getUniqueId(), ownerId, BlockFlag.CLAIM_ENTRY)
                || plugin.getBlockManager().isBlockedConsideringOffline(ownerId, player.getUniqueId(), BlockFlag.CLAIM_ENTRY);
        if (!blocked) {
            return false;
        }
        // Already inside the same claim, so this isn't an entry.
        Optional<UUID> ownerFrom = gp.getClaimOwner(from);
        return ownerFrom.isEmpty() || !ownerFrom.get().equals(ownerId);
    }

    private boolean sameBlock(Location a, Location b) {
        return a.getWorld() == b.getWorld()
                && a.getBlockX() == b.getBlockX()
                && a.getBlockY() == b.getBlockY()
                && a.getBlockZ() == b.getBlockZ();
    }

    private void notify(Player player) {
        long now = System.currentTimeMillis();
        Long last = lastMessage.get(player.getUniqueId());
        if (last == null || now - last > 2000L) {
            lastMessage.put(player.getUniqueId(), now);
            plugin.getMessages().send(player, "claim-entrada-bloqueada");
        }
    }
}
