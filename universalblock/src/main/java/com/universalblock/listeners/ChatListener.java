package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Filters public chat per viewer and picks up the search input.
 */
public final class ChatListener implements Listener {

    private final UniversalBlock plugin;

    public ChatListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void captureSearch(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        if (plugin.getGuiManager().isAwaitingSearch(sender.getUniqueId())) {
            event.setCancelled(true);
            String text = PlainTextComponentSerializer.plainText().serialize(event.message());
            plugin.getGuiManager().handleSearchInput(sender, text);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void filterRecipients(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        event.viewers().removeIf(audience -> isBlockedViewer(audience, sender));
    }

    private boolean isBlockedViewer(Audience audience, Player sender) {
        if (audience instanceof Player viewer) {
            return plugin.getChatManager().shouldHideChat(viewer.getUniqueId(), sender.getUniqueId());
        }
        return false;
    }
}
