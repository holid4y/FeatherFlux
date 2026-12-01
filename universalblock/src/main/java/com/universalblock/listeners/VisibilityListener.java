package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerShowEntityEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Reapplies visibility when the client may have reset what it sees (respawn and world
 * change), so blocked players stay hidden.
 */
public final class VisibilityListener implements Listener {

    private final UniversalBlock plugin;

    public VisibilityListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        reapplyNextTick(event.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        reapplyNextTick(event.getPlayer());
    }

    @EventHandler
    public void onPlayerShown(PlayerShowEntityEvent event) {
        if (event.getEntity() instanceof Player target) {
            reapplyPairNextTick(event.getPlayer(), target);
        }
    }

    private void reapplyNextTick(Player player) {
        // Wait a tick so this runs after the client has respawned its entities.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            plugin.getVisibilityManager().applyForViewer(player);
            plugin.getVisibilityManager().applyForTarget(player);
            plugin.getTabListManager().applyForViewer(player);
            plugin.getTabListManager().applyForTarget(player);
        });
    }

    private void reapplyPairNextTick(Player viewer, Player target) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (viewer.isOnline() && target.isOnline()) {
                plugin.getVisibilityManager().apply(viewer, target);
                plugin.getTabListManager().apply(viewer, target);
            }
        });
    }
}
