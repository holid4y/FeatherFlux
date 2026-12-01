package net.featherflux.origins.power.origins.wolf;

import net.featherflux.origins.api.TickCadence;
import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.power.shared.ToggleablePower;
import net.featherflux.origins.util.EffectPrefs;
import net.featherflux.origins.util.ParticleUtil;
import net.featherflux.origins.util.PerfStats;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/** Periodically highlights nearby living creatures with a glow. */
public class HuntersSensePower extends AbstractPower implements ToggleablePower {

    public HuntersSensePower(String id) {
        super(id);
    }

    @Override
    public TickCadence getTickCadence() {
        return TickCadence.EVERY_2_SECONDS; // 60-tick glow overlaps, so the highlight stays continuous
    }

    @Override
    public EffectPrefs.Toggle toggle() {
        return EffectPrefs.Toggle.REVEAL;
    }

    @Override
    public void onTick(Player player) {
        if (!EffectPrefs.enabled(player, toggle())) {
            return;
        }
        PerfStats.entityScan();
        for (LivingEntity entity : player.getWorld().getNearbyEntitiesByType(LivingEntity.class, player.getLocation(), 16)) {
            if (entity.equals(player)) {
                continue;
            }
            entity.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, true, false, false));
        }
        // Faint sensory aura as the wolf reads its surroundings.
        ParticleUtil.spawnTrail(Particle.SCULK_SOUL, player.getLocation().add(0, 1.0, 0), 2, 0.4);
        ParticleUtil.spawnTrail(Particle.ENCHANT, player.getLocation().add(0, 1.0, 0), 2, 0.4);
    }
}
