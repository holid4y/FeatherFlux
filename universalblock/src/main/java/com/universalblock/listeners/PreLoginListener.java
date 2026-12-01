package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.util.concurrent.TimeUnit;

/** Loads everything before join so there's never a moment without blocks applied. */
public final class PreLoginListener implements Listener {

    private final UniversalBlock plugin;

    public PreLoginListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        if (!plugin.getBlockManager().preparePlayer(event.getUniqueId(), 10, TimeUnit.SECONDS)) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    Component.text("Não foi possível carregar suas preferências de bloqueio. Tente novamente."));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void cleanupRejected(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            plugin.getBlockManager().discardPreparedPlayer(event.getUniqueId());
        }
    }
}
