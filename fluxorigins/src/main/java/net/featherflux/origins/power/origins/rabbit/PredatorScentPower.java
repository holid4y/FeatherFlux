package net.featherflux.origins.power.origins.rabbit;

import net.featherflux.origins.api.TickCadence;
import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ParticleUtil;
import net.featherflux.origins.util.PerfStats;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

/**
 * Prey instinct: senses nearby predators (wolves, foxes, cats/ocelots) and marks them with a clear
 * danger flag so the rabbit gets a moment to flee. Pure awareness, no combat.
 */
public class PredatorScentPower extends AbstractPower {

    private static final double RANGE = 16.0;

    public PredatorScentPower(String id) {
        super(id);
    }

    /** Awareness only, a 2s pulse is still plenty of warning at 16 blocks, at half the scan cost. */
    @Override
    public TickCadence getTickCadence() {
        return TickCadence.EVERY_2_SECONDS;
    }

    @Override
    public void onTick(Player player) {
        boolean sensed = false;
        PerfStats.entityScan();
        for (LivingEntity entity : player.getWorld()
                .getNearbyEntitiesByType(LivingEntity.class, player.getLocation(), RANGE)) {
            if (!isPredator(entity)) {
                continue;
            }
            sensed = true;
            Location head = entity.getLocation().add(0, entity.getHeight() + 0.4, 0);
            ParticleUtil.spawn(Particle.ANGRY_VILLAGER, head, 2, 0.15, 0.1, 0.15, 0.0);
        }
        if (sensed) {
            // A nervous twitch of scent above the rabbit while a predator is in range.
            ParticleUtil.spawnTrail(Particle.WARPED_SPORE, player.getLocation().add(0, 1.0, 0), 3, 0.3);
        }
    }

    private boolean isPredator(LivingEntity entity) {
        EntityType type = entity.getType();
        if (type == EntityType.WOLF || type == EntityType.FOX
                || type == EntityType.CAT || type == EntityType.OCELOT) {
            return true;
        }
        if (entity instanceof Player p) {
            net.featherflux.origins.registry.PlayerOriginData data = plugin().data().get(p.getUniqueId());
            if (data != null && data.hasOrigin()) {
                String id = data.getOrigin().id();
                return id.equals("wolf") || id.equals("fox") || id.equals("feline");
            }
        }
        return false;
    }
}
