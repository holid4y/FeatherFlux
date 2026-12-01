package net.featherflux.origins.power.origins.raccoon;

import net.featherflux.origins.listener.PlacedBlockTracker;
import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ParticleUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Kills and digging leaves, gravel or dirt sometimes drop a small bit of junk. Never anything
 * valuable: low chance, a 5s cooldown per player, player-placed blocks don't count and cancelled
 * breaks (claims) never get here.
 */
public class ScavengersLuckPower extends AbstractPower {

    /** Deliberately junk-tier. Anything valuable (ores, gear, gems) is out of bounds. */
    private static final List<Material> TRINKETS = List.of(
            Material.STRING, Material.BONE, Material.STICK, Material.PAPER,
            Material.IRON_NUGGET, Material.BREAD, Material.COAL, Material.LEATHER,
            Material.GLASS_BOTTLE, Material.ROTTEN_FLESH, Material.SWEET_BERRIES);

    private static final Set<Material> DIGGABLES = Set.of(
            Material.GRAVEL, Material.DIRT, Material.COARSE_DIRT, Material.ROOTED_DIRT,
            Material.GRASS_BLOCK, Material.PODZOL, Material.MYCELIUM, Material.MUD);

    private static final long FIND_INTERVAL_SECONDS = 5;

    private final double chance;

    /** Last tick (1/s) a trinket dropped, per player, caps the find rate. */
    private final Map<UUID, Long> lastFind = new ConcurrentHashMap<>();

    public ScavengersLuckPower(String id, double chance) {
        super(id);
        this.chance = chance;
    }

    private int levelOf(Player player) {
        var data = plugin().data().get(player.getUniqueId());
        return data == null ? 1 : data.level();
    }

    @Override
    public void onEntityDeath(EntityDeathEvent e) {
        Player killer = e.getEntity().getKiller();
        if (killer == null || e.getEntity() instanceof Player) {
            return; // never scavenge from player deaths
        }
        if (e.getEntity() instanceof Monster || e.getEntity() instanceof Animals) {
            tryFind(killer, e.getEntity().getLocation());
        }
    }

    @Override
    public void onBlockBreak(BlockBreakEvent e) {
        Material type = e.getBlock().getType();
        boolean diggable = DIGGABLES.contains(type) || type.name().endsWith("_LEAVES");
        if (!diggable || PlacedBlockTracker.isPlayerPlaced(e.getBlock())) {
            return;
        }
        // A later, higher-priority protection listener may still cancel BlockBreakEvent. Defer the
        // reward one tick and require the block to have actually changed before dropping anything.
        UUID playerId = e.getPlayer().getUniqueId();
        UUID worldId = e.getBlock().getWorld().getUID();
        int x = e.getBlock().getX();
        int y = e.getBlock().getY();
        int z = e.getBlock().getZ();
        plugin().getServer().getScheduler().runTask(plugin(), () -> {
            Player player = resolveActivePlayer(playerId);
            World world = plugin().getServer().getWorld(worldId);
            if (player == null || world == null || world.getBlockAt(x, y, z).getType() == type) {
                return;
            }
            tryFind(player, new Location(world, x + 0.5, y + 0.5, z + 0.5));
        });
    }

    private void tryFind(Player player, Location where) {
        if (!claims().canModifyBlock(player, where.getBlock())) {
            return;
        }
        long now = plugin().tick();
        Long last = lastFind.get(player.getUniqueId());
        if (last != null && now - last < FIND_INTERVAL_SECONDS) {
            return;
        }
        // Nv3 "Mãos Habilidosas": better odds of turning something up.
        double effective = chance * (levelOf(player) >= 3 ? 1.5 : 1.0);
        if (ThreadLocalRandom.current().nextDouble() >= effective) {
            return;
        }
        lastFind.put(player.getUniqueId(), now);
        Material trinket = TRINKETS.get(ThreadLocalRandom.current().nextInt(TRINKETS.size()));
        where.getWorld().dropItemNaturally(where, new ItemStack(trinket));
        ParticleUtil.spawnTrail(Particle.HAPPY_VILLAGER, where.clone().add(0, 0.4, 0), 4, 0.25);
        plugin().progression().awardXp(player, 8); // "Vasculhar o mundo"
    }

    @Override
    public void onRemove(Player player) {
        lastFind.remove(player.getUniqueId());
    }
}
