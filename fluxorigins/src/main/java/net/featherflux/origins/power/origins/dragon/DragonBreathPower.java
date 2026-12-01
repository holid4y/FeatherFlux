package net.featherflux.origins.power.origins.dragon;

import net.featherflux.origins.api.ActivePowerType;
import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.util.ParticleUtil;
import net.featherflux.origins.util.PerfStats;
import net.featherflux.origins.util.SafeTargetUtil;
import net.featherflux.origins.util.TextUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/**
 * Active skill: exhales a short frontal cone of fire. Deals modest direct damage to everything
 * caught in the cone and sets it ablaze, so the lingering burn does most of the work. Kept on the
 * utility/crowd-control side with a long cooldown, the dragon already runs hot on raw stats.
 */
public class DragonBreathPower extends AbstractPower implements ActivePowerType {

    private static final double RANGE = 5.0;          // blocks the breath reaches
    private static final double HALF_ANGLE_COS = 0.766; // cos(40°): ~80° total cone
    private static final double DIRECT_DAMAGE = 4.0;  // 2 hearts up front
    private static final int FIRE_TICKS = 100;        // 5s of burning afterwards
    private static final long COOLDOWN_TICKS = 1000L; // 50s

    public DragonBreathPower(String id) {
        super(id);
    }

    @Override
    public void onActivate(Player player) {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        World world = player.getWorld();

        int level = levelOf(player);
        double range = RANGE + (level >= 3 ? 2.0 : 0.0);          // Nv3 "Chama Longa"
        int fireTicks = FIRE_TICKS + (level >= 10 ? 60 : 0);       // Nv10 "Cataclismo"

        world.playSound(eye, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.2f);
        spawnConeParticles(world, eye, dir, range);

        int hits = 0;
        PerfStats.entityScan();
        for (Entity entity : player.getNearbyEntities(range, range, range)) {
            if (!(entity instanceof LivingEntity target) || entity.equals(player)
                    || entity instanceof ArmorStand) {
                continue;
            }
            // The cone is untargeted area damage: never roast pets or name-tagged mobs.
            if (SafeTargetUtil.isProtectedFromHostile(player, target)) {
                continue;
            }
            // Respect land claims (per-target, so the breath still works outside the claim).
            if (!claims().canDamage(player, target)) {
                continue;
            }
            // Aim at the target's torso, then keep only what falls inside the forward cone.
            Vector toTarget = target.getLocation().add(0, target.getHeight() * 0.5, 0)
                    .toVector().subtract(eye.toVector());
            double distance = toTarget.length();
            if (distance < 0.001 || distance > range) {
                continue;
            }
            if (toTarget.normalize().dot(dir) < HALF_ANGLE_COS) {
                continue;
            }
            if (!player.hasLineOfSight(target)) {
                continue; // fire doesn't curve around walls
            }
            target.damage(DIRECT_DAMAGE, player); // attribute the hit so kills credit the dragon
            target.setFireTicks(fireTicks);
            hits++;
        }

        if (hits > 0) {
            plugin().progression().awardXp(player, 5 * hits); // "Queimar inimigos com o Sopro"
            player.sendActionBar(TextUtil.msg("§6Sopro de dragão atingiu §f" + hits + "§6 alvo(s)!"));
        }
    }

    private int levelOf(Player player) {
        var data = plugin().data().get(player.getUniqueId());
        return data == null ? 1 : data.level();
    }

    private void spawnConeParticles(World world, Location eye, Vector dir, double range) {
        // Core fire: flame + lava + the signature dragon breath haze.
        ParticleUtil.spawnCone(Particle.FLAME, eye, dir, range, 0.6, 0.5, 6, 0.01);
        ParticleUtil.spawnCone(Particle.LAVA, eye, dir, range, 0.6, 0.7, 1, 0.0);
        ParticleUtil.spawnCone(Particle.DRAGON_BREATH, eye, dir, range, 0.6, 0.5, 4, 0.0);
        // Smoky cone edges + a lingering residual smoke.
        ParticleUtil.spawnCone(Particle.ASH, eye, dir, range, 0.7, 1.0, 3, 0.0);
        ParticleUtil.spawnCone(Particle.LARGE_SMOKE, eye, dir, range, 0.7, 1.0, 1, 0.0);
        ParticleUtil.spawnCone(Particle.CAMPFIRE_COSY_SMOKE, eye, dir, range, 0.5, 1.5, 1, 0.0);
    }

    @Override
    public long getCooldownTicks(Player player) {
        // Nv6 "Brasa Eterna": the breath recharges faster.
        if (levelOf(player) >= 6) {
            return (long) (COOLDOWN_TICKS * 0.6);
        }
        return COOLDOWN_TICKS;
    }
}
