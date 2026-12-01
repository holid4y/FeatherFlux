package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.gui.Gui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Sends inventory clicks to the matching {@link Gui} and keeps items from being moved
 * around inside plugin screens.
 */
public final class GUIListener implements Listener {

    private final UniversalBlock plugin;

    public GUIListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof Gui gui)) {
            return;
        }
        // Never let items be taken out of a GUI.
        event.setCancelled(true);
        if (!event.getWhoClicked().getUniqueId().equals(gui.viewer().getUniqueId())) {
            return;
        }
        gui.handleClick(event);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof Gui) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        if (!(event.getInventory().getHolder() instanceof Gui)) {
            return;
        }
        if (plugin.getGuiManager().isClosingForSearch(player.getUniqueId())) {
            return;
        }
        if (plugin.getGuiManager().isAwaitingSearch(player.getUniqueId())) {
            plugin.getGuiManager().cancelSearch(player.getUniqueId());
        }
    }
}
