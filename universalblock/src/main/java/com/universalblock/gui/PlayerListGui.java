package com.universalblock.gui;

import com.universalblock.UniversalBlock;
import com.universalblock.model.PlayerBlockSettings;
import com.universalblock.util.ItemBuilder;
import com.universalblock.util.PlayerDirectory;
import com.universalblock.util.PlayerHeads;
import com.universalblock.util.Sounds;
import com.universalblock.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Main screen: every known player as a head, with pages and search.
 */
public final class PlayerListGui extends Gui {

    private static final int SLOT_PREV = 45;
    private static final int SLOT_SEARCH = 47;
    private static final int SLOT_CLOSE = 49;
    private static final int SLOT_NEXT = 53;

    private final String filter;
    private final int perPage;
    private int page;
    private int totalPages;
    private List<OfflinePlayer> pageEntries = new ArrayList<>();

    public PlayerListGui(UniversalBlock plugin, Player viewer, int page, String filter) {
        super(plugin, viewer);
        this.page = Math.max(0, page);
        this.filter = filter == null ? "" : filter;
        this.perPage = Math.max(1, Math.min(45,
                plugin.getConfig().getInt("gui.jogadores-por-pagina", 45)));
    }

    @Override
    public void build() {
        List<OfflinePlayer> all = PlayerDirectory.list(viewer.getUniqueId(), filter);
        totalPages = Math.max(1, (int) Math.ceil(all.size() / (double) perPage));
        page = Math.min(page, totalPages - 1);

        int start = page * perPage;
        int end = Math.min(start + perPage, all.size());
        pageEntries = all.subList(start, end);

        String title = plugin.getConfig().getString("gui.titulo-lista", "&8Bloquear Jogador");
        if (!filter.isEmpty()) {
            title += " &7(" + filter + ")";
        }
        this.inventory = Bukkit.createInventory(this, 54, TextUtil.color(title));

        for (int i = 0; i < pageEntries.size(); i++) {
            OfflinePlayer target = pageEntries.get(i);
            inventory.setItem(i, headItem(target));
            refreshHeadWhenLoaded(i, target);
        }

        fillNavigation();
    }

    private void fillNavigation() {
        Component fillerName = Component.text(" ");
        for (int slot = perPage; slot < 54; slot++) {
            inventory.setItem(slot, new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(fillerName).build());
        }

        if (page > 0) {
            inventory.setItem(SLOT_PREV, new ItemBuilder(Material.ARROW)
                    .name(TextUtil.item("&aPágina anterior"))
                    .lore(TextUtil.item("&7Página " + page + "/" + totalPages))
                    .build());
        }
        if (page < totalPages - 1) {
            inventory.setItem(SLOT_NEXT, new ItemBuilder(Material.ARROW)
                    .name(TextUtil.item("&aPróxima página"))
                    .lore(TextUtil.item("&7Página " + (page + 2) + "/" + totalPages))
                    .build());
        }
        inventory.setItem(SLOT_SEARCH, new ItemBuilder(Material.COMPASS)
                .name(TextUtil.item("&ePesquisar jogador"))
                .lore(TextUtil.item("&7Clique para digitar um nome."))
                .build());
        inventory.setItem(SLOT_CLOSE, new ItemBuilder(Material.BARRIER)
                .name(TextUtil.item("&cFechar"))
                .build());
    }

    private org.bukkit.inventory.ItemStack headItem(OfflinePlayer target) {
        boolean online = target.isOnline();
        PlayerBlockSettings settings = plugin.getBlockManager().getSettings(viewer.getUniqueId(), target.getUniqueId());
        int active = settings.enabledCount();

        List<Component> lore = new ArrayList<>();
        lore.add(TextUtil.item(online ? "&aStatus: Online" : "&7Status: Offline"));
        if (active > 0) {
            lore.add(TextUtil.item("&cBloqueios ativos: &f" + active));
        } else {
            lore.add(TextUtil.item("&7Nenhum bloqueio ativo."));
        }
        lore.add(Component.empty());
        lore.add(TextUtil.item("&eClique para configurar."));

        return ItemBuilder.head(target)
                .name(TextUtil.item((online ? "&a" : "&f") + target.getName()))
                .lore(lore)
                .glow(active > 0)
                .build();
    }

    private void refreshHeadWhenLoaded(int slot, OfflinePlayer target) {
        PlayerHeads.loadAsync(target).thenAccept(loaded -> {
            if (!loaded || !plugin.isEnabled()) {
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!viewer.isOnline()
                        || viewer.getOpenInventory().getTopInventory().getHolder() != this
                        || slot >= pageEntries.size()
                        || !pageEntries.get(slot).getUniqueId().equals(target.getUniqueId())) {
                    return;
                }
                inventory.setItem(slot, headItem(target));
            });
        });
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= inventory.getSize()) {
            return; // clicks in the player's own inventory
        }

        switch (slot) {
            case SLOT_PREV -> {
                if (page > 0) {
                    Sounds.play(plugin, viewer, "clique");
                    plugin.getGuiManager().openList(viewer, page - 1, filter);
                }
                return;
            }
            case SLOT_NEXT -> {
                if (page < totalPages - 1) {
                    Sounds.play(plugin, viewer, "clique");
                    plugin.getGuiManager().openList(viewer, page + 1, filter);
                }
                return;
            }
            case SLOT_SEARCH -> {
                Sounds.play(plugin, viewer, "clique");
                plugin.getGuiManager().startSearch(viewer);
                return;
            }
            case SLOT_CLOSE -> {
                viewer.closeInventory();
                return;
            }
            default -> {
                if (slot < pageEntries.size()) {
                    OfflinePlayer target = pageEntries.get(slot);
                    Sounds.play(plugin, viewer, "clique");
                    plugin.getGuiManager().openSettings(viewer, target);
                }
            }
        }
    }
}
