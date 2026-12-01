package com.universalblock.managers;

import com.universalblock.UniversalBlock;
import com.universalblock.gui.PlayerListGui;
import com.universalblock.gui.PlayerSettingsGui;
import com.universalblock.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Opens the GUIs and runs the chat search flow.
 *
 * Search goes through chat (no NMS needed): click "Pesquisar", type a name and the list
 * reopens filtered.
 */
public final class GUIManager {

    private final UniversalBlock plugin;
    private final Set<UUID> awaitingSearch = ConcurrentHashMap.newKeySet();
    private final Set<UUID> closingForSearch = ConcurrentHashMap.newKeySet();

    public GUIManager(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    /** Opens the player list at this page and filter. */
    public void openList(Player viewer, int page, String filter) {
        cancelSearch(viewer.getUniqueId());
        PlayerListGui gui = new PlayerListGui(plugin, viewer, page, filter);
        gui.build();
        gui.open();
    }

    /** Opens the settings screen for a target. */
    public void openSettings(Player viewer, OfflinePlayer target) {
        cancelSearch(viewer.getUniqueId());
        PlayerSettingsGui gui = new PlayerSettingsGui(plugin, viewer, target);
        gui.build();
        gui.open();
    }

    /** Starts a chat search. */
    public void startSearch(Player viewer) {
        UUID id = viewer.getUniqueId();
        awaitingSearch.add(id);
        closingForSearch.add(id);
        viewer.closeInventory();
        viewer.sendMessage(TextUtil.color(plugin.getMessages().prefixRaw()
                + "&eDigite no chat o nome do jogador. Digite &fcancelar &epara voltar."));
    }

    /** {@code true} if this close is part of the search flow (don't cancel it). */
    public boolean isClosingForSearch(UUID uuid) {
        return closingForSearch.remove(uuid);
    }

    public boolean isAwaitingSearch(UUID uuid) {
        return awaitingSearch.contains(uuid);
    }

    /**
     * Handles what the player typed during a search. Pass the raw text; reopening the GUI is
     * scheduled on the main thread.
     */
    public void handleSearchInput(Player viewer, String text) {
        awaitingSearch.remove(viewer.getUniqueId());
        String input = text.trim();
        String filter = "cancelar".equalsIgnoreCase(input) ? ""
                : input.substring(0, Math.min(input.length(), 16));
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (viewer.isOnline()) {
                openList(viewer, 0, filter);
            }
        });
    }

    public void cancelSearch(UUID uuid) {
        awaitingSearch.remove(uuid);
        closingForSearch.remove(uuid);
    }
}
