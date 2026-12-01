package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Loads the player's data on join, reapplies visibility and hides the join message from
 * people who blocked them.
 */
public final class JoinListener implements Listener {

    private final UniversalBlock plugin;

    public JoinListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();

        // Load what this player blocked and hide those targets once it's done.
        plugin.getBlockManager().loadPlayer(joined.getUniqueId(), () -> {
            plugin.getVisibilityManager().applyForViewer(joined);
            plugin.getTabListManager().applyForViewer(joined);
            plugin.getHookManager().onPlayerReady(joined);
        });

        // Hide the new player from viewers (already loaded) who blocked them.
        plugin.getVisibilityManager().applyForTarget(joined);
        plugin.getTabListManager().applyForTarget(joined);

        Component message = event.joinMessage();
        if (message == null) {
            return;
        }
        event.joinMessage(null);
        broadcastFiltered(message, joined);
    }

    private void broadcastFiltered(Component message, Player joined) {
        Bukkit.getConsoleSender().sendMessage(message);
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!plugin.getBlockManager().isBlocked(online.getUniqueId(), joined.getUniqueId(), BlockFlag.JOIN_QUIT)) {
                online.sendMessage(message);
            }
        }
    }
}
