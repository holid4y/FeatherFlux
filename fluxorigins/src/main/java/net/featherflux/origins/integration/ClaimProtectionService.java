package net.featherflux.origins.integration;

import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

/**
 * Claim checks that area and hostile abilities run per target before acting, so protected targets
 * just get skipped.
 *
 * Uses GriefPrevention when it's there, otherwise {@link #ALLOW_ALL}. Pets and named mobs are
 * handled separately by {@code SafeTargetUtil}.
 */
public interface ClaimProtectionService {

    /** May {@code source}'s area ability damage {@code target} where it stands? */
    boolean canDamage(Player source, LivingEntity target);

    /** May {@code source} apply a non-damage effect (glowing, buffs, debuffs) to {@code target}? */
    boolean canAffectPlayer(Player source, Player target);

    /** May {@code source}'s ability modify {@code block} (ignite, grow, break, place)? */
    boolean canModifyBlock(Player source, Block block);

    /** No protection plugin present: everything allowed (the plugin's standalone behavior). */
    ClaimProtectionService ALLOW_ALL = new ClaimProtectionService() {
        @Override
        public boolean canDamage(Player source, LivingEntity target) {
            return true;
        }

        @Override
        public boolean canAffectPlayer(Player source, Player target) {
            return true;
        }

        @Override
        public boolean canModifyBlock(Player source, Block block) {
            return true;
        }
    };
}
