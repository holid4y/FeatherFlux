package net.featherflux.origins.power.origins.goat;

import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ParticleUtil;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Set;

/**
 * Goats eat anything: sneak + right-click the air with a non-food item to eat one of it for +1 food
 * point. Normal food still works the normal way.
 *
 * Only right-click air, so it never gets in the way of placing blocks or using tools. Items that do
 * something in the air (pearls, potions, buckets, horns, heads...), tools, weapons, armour and
 * containers with stuff inside are skipped, and so is looking steeply down, since that's the
 * bridging pose.
 */
public class GoatGrazePower extends AbstractPower {

    private static final int FOOD_PER_BITE = 1;
    private static final float MAX_GRAZE_PITCH = 50.0f;

    /** Used in the air (thrown, drunk, played, opened, aimed) or doubles as a plugin tool. */
    private static final Set<Material> USABLE = EnumSet.of(
            Material.ENDER_PEARL, Material.ENDER_EYE, Material.SNOWBALL, Material.SPLASH_POTION,
            Material.LINGERING_POTION, Material.EXPERIENCE_BOTTLE, Material.FIRE_CHARGE,
            Material.WIND_CHARGE, Material.FIREWORK_ROCKET, Material.GOAT_HORN, Material.SPYGLASS,
            Material.GLASS_BOTTLE, Material.MAP, Material.WRITABLE_BOOK, Material.WRITTEN_BOOK,
            Material.KNOWLEDGE_BOOK, Material.COMPASS, Material.RECOVERY_COMPASS, Material.CLOCK,
            Material.STICK, Material.TOTEM_OF_UNDYING);

    public GoatGrazePower(String id) {
        super(id);
    }

    @Override
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR || e.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = e.getPlayer();
        if (!player.isSneaking() || player.getFoodLevel() >= 20
                || player.getLocation().getPitch() > MAX_GRAZE_PITCH) {
            return;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir() || item.getType().isEdible() || isUsable(item)) {
            return;
        }
        // Tools, weapons and armour are exactly the items with durability.
        if (item.getType().getMaxDurability() > 0) {
            return;
        }
        if (item.hasItemMeta() && item.getItemMeta() instanceof org.bukkit.inventory.meta.BlockStateMeta) {
            return;
        }

        e.setCancelled(true);
        ItemStack crumb = item.clone();
        item.setAmount(item.getAmount() - 1);
        player.getInventory().setItemInMainHand(item.getAmount() <= 0 ? null : item);

        player.setFoodLevel(Math.min(20, player.getFoodLevel() + FOOD_PER_BITE));
        player.setSaturation(Math.min(player.getFoodLevel(), player.getSaturation() + 0.5f));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EAT, 0.7f, 1.2f);
        ParticleUtil.spawn(Particle.ITEM, player.getEyeLocation(), 8, 0.15, 0.1, 0.15, 0.05, crumb);
    }

    private static boolean isUsable(ItemStack item) {
        if (item.hasData(DataComponentTypes.CONSUMABLE) || item.hasData(DataComponentTypes.EQUIPPABLE)
                || item.hasData(DataComponentTypes.BLOCKS_ATTACKS)) {
            return true;
        }
        Material type = item.getType();
        String name = type.name();
        return USABLE.contains(type) || Tag.ITEMS_EGGS.isTagged(type)
                || name.endsWith("_SPAWN_EGG") || name.endsWith("BUCKET") || name.endsWith("BUNDLE");
    }
}
