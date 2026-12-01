package net.featherflux.origins.power.origins.raccoon;

import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ArmorUtil;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;

/**
 * While sneaking, hostile mobs only notice the raccoon up close. Mobs already chasing it keep
 * chasing. Heavy chestplates turn it off.
 */
public class SneakyPawsPower extends AbstractPower {

    /** Squared detection radius (blocks) while sneaking. */
    private static final double SNEAK_RANGE_SQUARED = 8.0 * 8.0;

    public SneakyPawsPower(String id) {
        super(id);
    }

    @Override
    public void onEntityTarget(EntityTargetEvent e) {
        if (!(e.getTarget() instanceof Player raccoon) || !raccoon.isSneaking()
                || !(e.getEntity() instanceof Monster)) {
            return;
        }
        if (ArmorUtil.isWearingHeavyChest(raccoon)) {
            return;
        }
        if (e.getEntity().getLocation().distanceSquared(raccoon.getLocation()) > SNEAK_RANGE_SQUARED) {
            e.setCancelled(true);
        }
    }
}
