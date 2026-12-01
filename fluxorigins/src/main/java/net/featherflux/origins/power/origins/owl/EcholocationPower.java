package net.featherflux.origins.power.origins.owl;

import net.featherflux.origins.api.ActivePowerType;
import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ParticleUtil;
import net.featherflux.origins.util.PerfStats;
import net.featherflux.origins.util.SafeTargetUtil;
import net.featherflux.origins.util.TextUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/** Reveals nearby living entities with the Glowing effect, a magical sonar pulse. */
public class EcholocationPower extends AbstractPower implements ActivePowerType {

    private static final double RANGE = 12.0;

    public EcholocationPower(String id) {
        super(id);
    }

    @Override
    public void onActivate(Player player) {
        Location origin = player.getLocation().add(0, 1.0, 0);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 0.5f, 1.6f);
        // Three expanding sonar rings.
        for (double r = 2.0; r <= 6.0; r += 2.0) {
            ParticleUtil.spawnRing(Particle.SCULK_SOUL, origin, r, 24, 0.0);
            ParticleUtil.spawnRing(Particle.END_ROD, origin, r, 16, 0.0);
        }

        int count = 0;
        PerfStats.entityScan();
        for (LivingEntity entity : player.getWorld()
                .getNearbyEntitiesByType(LivingEntity.class, player.getLocation(), RANGE)) {
            if (entity.equals(player)) {
                continue;
            }
            if (SafeTargetUtil.isProtectedFromHostile(player, entity)) {
                continue;
            }
            // The nearby lookup is a box; keep the original spherical range.
            if (entity.getLocation().distanceSquared(player.getLocation()) > RANGE * RANGE) {
                continue;
            }
            // Revealing a player's position is a hostile effect, respect claim protection.
            if (entity instanceof Player target && !claims().canAffectPlayer(player, target)) {
                continue;
            }
            entity.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false, false));
            Location head = entity.getLocation().add(0, entity.getHeight() + 0.3, 0);
            ParticleUtil.spawnTrail(Particle.ENCHANT, head, 6, 0.2);
            ParticleUtil.spawn(Particle.END_ROD, head, 3, 0.1, 0.1, 0.1, 0.0);
            count++;
        }
        player.sendActionBar(TextUtil.msg("§bEcolocalização revelou " + count + " entidade(s)!"));
    }

    @Override
    public long getCooldownTicks(Player player) {
        var data = plugin().data().get(player.getUniqueId());
        if (data != null && data.level() >= 6) { // Nv6 "Sonar Apurado": faster recharge
            return 360L;
        }
        return 600L;
    }
}
