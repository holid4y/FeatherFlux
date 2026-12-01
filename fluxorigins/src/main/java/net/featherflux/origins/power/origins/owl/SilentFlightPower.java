package net.featherflux.origins.power.origins.owl;

import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ParticleUtil;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;

/**
 * Mobs only notice a gliding owl up close. Follow range doesn't affect being detected, so targeting
 * from too far away gets cancelled instead.
 */
public class SilentFlightPower extends AbstractPower {

    /** Squared detection radius (blocks) while gliding. Beyond this, mobs lose/ignore the owl. */
    private static final double SILENT_RANGE_SQUARED = 7.0 * 7.0;

    public SilentFlightPower(String id) {
        super(id);
    }

    @Override
    public void onEntityTarget(EntityTargetEvent e) {
        if (!(e.getTarget() instanceof Player owl) || !owl.isGliding()) {
            return;
        }
        if (e.getEntity().getLocation().distanceSquared(owl.getLocation()) > SILENT_RANGE_SQUARED) {
            e.setCancelled(true);
        }
    }

    @Override
    public void onTick(Player player) {
        if (player.isGliding()) {
            ParticleUtil.spawnTrail(Particle.WHITE_ASH, player.getLocation(), 2, 0.3);
        }
    }
}
