package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Hides the quit message per viewer and unloads the player's data.
 */
public final class QuitListener implements Listener {

    private final UniversalBlock plugin;

    public QuitListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent event) {
        Player quitter = event.getPlayer();

        Component message = event.quitMessage();
        if (message != null) {
            event.quitMessage(null);
            Bukkit.getConsoleSender().sendMessage(message);
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.equals(quitter)) {
                    continue;
                }
                if (!plugin.getBlockManager().isBlocked(online.getUniqueId(), quitter.getUniqueId(), BlockFlag.JOIN_QUIT)) {
                    online.sendMessage(message);
                }
            }
        }

        plugin.getHookManager().onPlayerQuit(quitter);
        plugin.getVisibilityManager().clear(quitter.getUniqueId());
        plugin.getVisibilityManager().forgetTarget(quitter.getUniqueId());
        plugin.getTabListManager().clear(quitter.getUniqueId());
        plugin.getTabListManager().forgetTarget(quitter.getUniqueId());
        plugin.getGuiManager().cancelSearch(quitter.getUniqueId());
        plugin.getBlockManager().unloadPlayer(quitter.getUniqueId());
    }
}
