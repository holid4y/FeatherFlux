package com.universalblock.gui;

import com.universalblock.UniversalBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

/**
 * Base for every GUI in the plugin.
 *
 * Each GUI is its own {@link InventoryHolder}, so listeners can tell them apart without
 * comparing titles, and they can carry their own state (page, filter, target...).
 */
public abstract class Gui implements InventoryHolder {

    protected final UniversalBlock plugin;
    protected final Player viewer;
    protected Inventory inventory;

    protected Gui(UniversalBlock plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    /** Builds or refreshes the contents. */
    public abstract void build();

    /** Handles a click. The event comes in already cancelled. */
    public abstract void handleClick(InventoryClickEvent event);

    /** Opens it for the viewer. */
    public void open() {
        if (inventory == null) {
            build();
        }
        viewer.openInventory(inventory);
    }

    public Player viewer() {
        return viewer;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
