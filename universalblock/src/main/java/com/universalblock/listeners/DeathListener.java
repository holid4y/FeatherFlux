package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Hides a player's death message from people who blocked them.
 */
public final class DeathListener implements Listener {

    private final UniversalBlock plugin;

    public DeathListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        Component message = event.deathMessage();
        if (message == null) {
            return;
        }

        // Drop the broadcast and resend it to everyone who didn't block.
        event.deathMessage(null);
        Bukkit.getConsoleSender().sendMessage(message);
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!plugin.getBlockManager().isBlocked(online.getUniqueId(), victim.getUniqueId(), BlockFlag.DEATH)) {
                online.sendMessage(message);
            }
        }
    }
}
