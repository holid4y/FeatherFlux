package net.featherflux.origins.power.shared;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import net.featherflux.origins.FluxOrigins;
import net.featherflux.origins.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;
import java.util.UUID;

/** Grants a permanent, protected Elytra in the chest slot that re-equips itself if removed. */
public class ElytraFlightPower extends AbstractPower {

    /** Shared marker on every origin's wings, so a single guard can recognise them generically. */
    private static final String PROTECTED_MARKER = "protected_wings";

    private final NamespacedKey markerKey;
    private final String displayName;

    public ElytraFlightPower(String id, String markerName, String displayName) {
        super(id);
        this.markerKey = new NamespacedKey(plugin(), markerName);
        this.displayName = displayName;
    }

    private ItemStack makeWings() {
        ItemStack wings = new ItemStack(Material.ELYTRA);
        wings.editMeta(meta -> {
            meta.getPersistentDataContainer().set(markerKey, PersistentDataType.BYTE, (byte) 1);
            meta.getPersistentDataContainer().set(protectedKey(), PersistentDataType.BYTE, (byte) 1);
            meta.setUnbreakable(true);
            meta.displayName(TextUtil.item("§d" + displayName));
        });
        return wings;
    }

    private static NamespacedKey protectedKey() {
        return new NamespacedKey(FluxOrigins.instance(), PROTECTED_MARKER);
    }

    /**
     * True for any origin's permanent wings, regardless of which origin minted them. Used by the
     * inventory/death guard to keep these items locked to the chest slot (anti-duplication).
     */
    public static boolean isProtectedWings(ItemStack item) {
        return item != null
                && item.getType() == Material.ELYTRA
                && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer()
                .has(protectedKey(), PersistentDataType.BYTE);
    }

    private boolean isWings(ItemStack item) {
        return item != null
                && item.getType() == Material.ELYTRA
                && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer()
                .has(markerKey, PersistentDataType.BYTE);
    }

    private void equip(Player player) {
        PlayerInventory inv = player.getInventory();
        // Remove any stray copies of the wings that may already be in the inventory.
        for (int i = 0; i < inv.getSize(); i++) {
            if (isWings(inv.getItem(i))) {
                inv.setItem(i, null);
            }
        }
        // Return the current chestplate to the player before replacing it with wings.
        ItemStack existing = inv.getChestplate();
        if (existing != null && !existing.getType().isAir() && !isWings(existing)) {
            Map<Integer, ItemStack> leftover = inv.addItem(existing);
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        inv.setChestplate(makeWings());
    }

    @Override
    public void onApply(Player player) {
        if (!isWings(player.getInventory().getChestplate())) {
            equip(player);
        }
    }

    @Override
    public void onArmorChange(PlayerArmorChangeEvent e) {
        if (e.getSlot() != EquipmentSlot.CHEST) {
            return;
        }
        if (!isWings(e.getNewItem())) {
            UUID playerId = e.getPlayer().getUniqueId();
            plugin().getServer().getScheduler().runTaskLater(plugin(), () -> {
                Player player = resolveActivePlayer(playerId);
                if (player != null) {
                    equip(player);
                }
            }, 1L);
        }
    }

    /**
     * Catches plugins that write the inventory directly (graves, /give...) and skip
     * PlayerArmorChangeEvent. The real wings only live in the chest slot, so a protected copy
     * anywhere else is a dupe and gets removed.
     */
    @Override
    public void onTick(Player player) {
        if (player.isDead()) {
            return; // on the death screen; ElytraGuardListener#onRespawn re-equips after respawn
        }
        PlayerInventory inv = player.getInventory();
        if (!isWings(inv.getChestplate())) {
            equip(player); // missing from the chest -> re-grant (also strips strays)
            return;
        }
        // Chest already holds the wings, strip any stray protected copy elsewhere.
        ItemStack[] storage = inv.getStorageContents();
        boolean changed = false;
        for (int i = 0; i < storage.length; i++) {
            if (isProtectedWings(storage[i])) {
                storage[i] = null;
                changed = true;
            }
        }
        if (changed) {
            inv.setStorageContents(storage);
        }
        if (isProtectedWings(inv.getItemInOffHand())) {
            inv.setItemInOffHand(null);
        }
    }

    @Override
    public void onRemove(Player player) {
        PlayerInventory inv = player.getInventory();
        if (isWings(inv.getChestplate())) {
            inv.setChestplate(null);
        }
        ItemStack[] storage = inv.getStorageContents();
        boolean changed = false;
        for (int i = 0; i < storage.length; i++) {
            if (isWings(storage[i])) {
                storage[i] = null;
                changed = true;
            }
        }
        if (changed) {
            inv.setStorageContents(storage);
        }
        if (isWings(inv.getItemInOffHand())) {
            inv.setItemInOffHand(null);
        }
    }
}
