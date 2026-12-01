package com.universalblock.gui;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.model.PlayerBlockSettings;
import com.universalblock.util.ItemBuilder;
import com.universalblock.util.PlayerHeads;
import com.universalblock.util.Sounds;
import com.universalblock.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Per-target settings. Toggles apply right away and the screen updates in place without
 * closing the inventory.
 */
public final class PlayerSettingsGui extends Gui {

    private static final int SLOT_BACK = 0;
    private static final int SLOT_HEAD = 4;
    private static final int SLOT_MASTER = 8;

    // Rows 2 to 4, enough for every flag.
    private static final int[] CONTENT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    private final OfflinePlayer target;
    private final Map<Integer, BlockFlag> slotFlags = new HashMap<>();

    public PlayerSettingsGui(UniversalBlock plugin, Player viewer, OfflinePlayer target) {
        super(plugin, viewer);
        this.target = target;
    }

    @Override
    public void build() {
        String title = plugin.getConfig().getString("gui.titulo-config", "&8Bloqueio &7- &f%jogador%")
                .replace("%jogador%", target.getName() == null ? "?" : target.getName());
        this.inventory = Bukkit.createInventory(this, 54, TextUtil.color(title));
        render();
        refreshHeadWhenLoaded();
    }

    /** Refills the open inventory instead of reopening it. */
    public void render() {
        PlayerBlockSettings settings = plugin.getBlockManager().getSettings(viewer.getUniqueId(), target.getUniqueId());

        ItemStack filler = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name(Component.text(" ")).build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, filler);
        }

        inventory.setItem(SLOT_BACK, new ItemBuilder(Material.ARROW)
                .name(TextUtil.item("&fVoltar"))
                .lore(TextUtil.item("&7Voltar à lista de jogadores."))
                .build());
        inventory.setItem(SLOT_HEAD, headItem(settings));
        inventory.setItem(SLOT_MASTER, masterItem(settings));

        slotFlags.clear();
        BlockFlag[] flags = BlockFlag.values();
        for (int i = 0; i < flags.length && i < CONTENT_SLOTS.length; i++) {
            int slot = CONTENT_SLOTS[i];
            slotFlags.put(slot, flags[i]);
            inventory.setItem(slot, toggleItem(flags[i], settings));
        }
    }

    private ItemStack headItem(PlayerBlockSettings settings) {
        List<Component> lore = new ArrayList<>();
        lore.add(TextUtil.item(target.isOnline() ? "&aStatus: Online" : "&7Status: Offline"));
        lore.add(TextUtil.item("&7Bloqueios ativos: &f" + settings.enabledCount()));
        String name = target.getName() == null ? "?" : target.getName();
        return ItemBuilder.head(target)
                .name(TextUtil.item("&f" + name))
                .lore(lore)
                .build();
    }

    private void refreshHeadWhenLoaded() {
        PlayerHeads.loadAsync(target).thenAccept(loaded -> {
            if (!loaded || !plugin.isEnabled()) {
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!viewer.isOnline()
                        || viewer.getOpenInventory().getTopInventory().getHolder() != this) {
                    return;
                }
                PlayerBlockSettings settings = plugin.getBlockManager()
                        .getSettings(viewer.getUniqueId(), target.getUniqueId());
                inventory.setItem(SLOT_HEAD, headItem(settings));
            });
        });
    }

    private ItemStack masterItem(PlayerBlockSettings settings) {
        Material mat;
        String status;
        if (settings.allEnabled()) {
            mat = Material.LIME_DYE;
            status = "&aTUDO ATIVADO";
        } else if (settings.anyEnabled()) {
            mat = Material.ORANGE_DYE;
            status = "&6PARCIAL";
        } else {
            mat = Material.RED_DYE;
            status = "&cTUDO DESATIVADO";
        }
        return new ItemBuilder(mat)
                .name(TextUtil.item("&6Ativar Bloqueio"))
                .lore(
                        TextUtil.item("&7Liga ou desliga todas as opções"),
                        TextUtil.item("&7de uma só vez."),
                        Component.empty(),
                        TextUtil.item("&8» " + status),
                        Component.empty(),
                        TextUtil.item("&eClique para alternar.")
                )
                .glow(settings.anyEnabled())
                .build();
    }

    private ItemStack toggleItem(BlockFlag flag, PlayerBlockSettings settings) {
        boolean enabled = settings.has(flag);
        List<Component> lore = new ArrayList<>();
        for (String line : flag.description()) {
            lore.add(TextUtil.item("&7" + line));
        }
        lore.add(Component.empty());
        lore.add(TextUtil.item(enabled ? "&8» &aATIVADO" : "&8» &cDESATIVADO"));
        BlockFlag.requiredBy(settings.mask(), flag).ifPresent(required ->
                lore.add(TextUtil.item("&6Obrigatório por: &f" + required.displayName())));

        if (!plugin.getHookManager().isFlagSupported(flag)) {
            String req = flag.requiredPlugin().orElse("?");
            lore.add(TextUtil.item("&8(integração ausente: " + req + ")"));
        }
        lore.add(Component.empty());
        lore.add(TextUtil.item("&eClique para alternar."));

        return new ItemBuilder(flag.icon())
                .name(TextUtil.item((enabled ? "&a" : "&c") + flag.displayName()))
                .lore(lore)
                .glow(enabled)
                .build();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= inventory.getSize()) {
            return;
        }

        if (slot == SLOT_BACK) {
            Sounds.play(plugin, viewer, "clique");
            plugin.getGuiManager().openList(viewer, 0, "");
            return;
        }

        if (slot == SLOT_MASTER) {
            PlayerBlockSettings settings = plugin.getBlockManager().getSettings(viewer.getUniqueId(), target.getUniqueId());
            boolean enableAll = !settings.allEnabled();
            plugin.getBlockManager().setAll(viewer.getUniqueId(), target.getUniqueId(), enableAll);
            Sounds.play(plugin, viewer, enableAll ? "ligar" : "desligar");
            render();
            return;
        }

        BlockFlag flag = slotFlags.get(slot);
        if (flag != null) {
            PlayerBlockSettings settings = plugin.getBlockManager().getSettings(viewer.getUniqueId(), target.getUniqueId());
            boolean newState = !settings.has(flag);
            if (!newState) {
                BlockFlag required = BlockFlag.requiredBy(settings.mask(), flag).orElse(null);
                if (required != null) {
                    plugin.getMessages().send(viewer, "opcao-dependente",
                            "%opcao%", flag.displayName(),
                            "%requisito%", required.displayName());
                    Sounds.play(plugin, viewer, "clique");
                    render();
                    return;
                }
            }
            boolean changed = plugin.getBlockManager().setBlocked(
                    viewer.getUniqueId(), target.getUniqueId(), flag, newState);
            Sounds.play(plugin, viewer, changed ? (newState ? "ligar" : "desligar") : "clique");
            render();
        }
    }

    public OfflinePlayer target() {
        return target;
    }
}
