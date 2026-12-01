package net.featherflux.origins.power.shared;

import net.featherflux.origins.api.TickCadence;
import net.featherflux.origins.util.ParticleUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

/**
 * Ambient particles based on the biome, the cosmetic side of {@link BiomeEffectPower}. Slow and
 * sparse on purpose. Fires inside a set of biomes (a demon shivering in the cold) or outside it (a
 * bear away from forests).
 */
public class BiomeParticlePower extends AbstractPower {

    private final Set<Biome> biomes;
    private final boolean applyWhenInSet;
    private final TickCadence cadence;
    private final int count;
    private final List<Particle> particles;

    public BiomeParticlePower(String id, Set<Biome> biomes, boolean applyWhenInSet,
                              TickCadence cadence, int count, Particle... particles) {
        super(id);
        this.biomes = biomes;
        this.applyWhenInSet = applyWhenInSet;
        this.cadence = cadence;
        this.count = count;
        this.particles = List.of(particles);
    }

    @Override
    public TickCadence getTickCadence() {
        return cadence;
    }

    @Override
    public void onTick(Player player) {
        boolean inSet = biomes.contains(player.getWorld().getBiome(player.getLocation()));
        if (inSet != applyWhenInSet) {
            return;
        }
        Location loc = player.getLocation().add(0, 1.0, 0);
        for (Particle particle : particles) {
            ParticleUtil.spawnTrail(particle, loc, count, 0.5);
        }
    }
}
