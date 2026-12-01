package net.featherflux.origins.power.shared;

import net.featherflux.origins.registry.PlayerOriginData;
import net.featherflux.origins.util.AttributeUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base for each origin's progression: earns its XP and applies the level milestones. Milestones are
 * read from the current level every time, so level-ups, /origin setlevel and switching origins
 * never leave them out of sync.
 *
 * Attribute milestones have to go through {@link #attr}. Re-adding a {@code MAX_HEALTH} modifier
 * every tick clamps health and slowly drains it.
 */
public abstract class ProgressionPower extends AbstractPower {

    private static final double MAX_CREDITED_MOVE_DISTANCE = 32.0;

    /** Horizontal distance banked per player toward the next distance-XP chunk. */
    private final Map<UUID, Double> distanceAcc = new ConcurrentHashMap<>();
    /** Last tick (1/s) a rate-limited XP award fired, per player. */
    private final Map<UUID, Long> xpCooldowns = new ConcurrentHashMap<>();

    protected ProgressionPower(String id) {
        super(id);
    }

    /** Current level of the player's active origin (1 if unknown). */
    protected int level(Player player) {
        PlayerOriginData data = plugin().data().get(player.getUniqueId());
        return data == null ? 1 : data.level();
    }

    /** Grants XP toward the player's current origin. No-op for amount &le; 0. */
    protected void award(Player player, int amount) {
        plugin().progression().awardXp(player, amount);
    }

    /**
     * Adds up horizontal distance and gives {@code xp} each time it passes {@code blocks}, so the
     * progress bar doesn't flicker on every step.
     */
    protected void accrueDistance(Player player, PlayerMoveEvent e, double blocks, int xp) {
        if (e.getTo() == null || blocks <= 0 || xp <= 0 || e instanceof PlayerTeleportEvent) {
            return;
        }
        if (player.isInsideVehicle()) {
            return; // riding a boat/cart isn't self-locomotion, blocks AFK loop farms
        }
        double dx = e.getTo().getX() - e.getFrom().getX();
        double dz = e.getTo().getZ() - e.getFrom().getZ();
        double moved = Math.sqrt(dx * dx + dz * dz);
        if (moved <= 0 || moved > MAX_CREDITED_MOVE_DISTANCE) {
            return;
        }
        UUID id = player.getUniqueId();
        double acc = distanceAcc.getOrDefault(id, 0.0) + moved;
        if (acc >= blocks) {
            int chunks = (int) (acc / blocks);
            distanceAcc.put(id, acc - chunks * blocks);
            award(player, (int) Math.min(Integer.MAX_VALUE, (long) xp * chunks));
        } else {
            distanceAcc.put(id, acc);
        }
    }

    /**
     * Sets the modifier only when the value actually changes, removes it at 0. Fine to call every
     * tick.
     */
    protected void attr(Player player, Attribute attribute, String subId,
                        double amount, AttributeModifier.Operation operation) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        NamespacedKey key = AttributeUtil.key(subId);
        AttributeModifier existing = inst.getModifier(key);
        if (amount == 0.0) {
            if (existing != null) {
                inst.removeModifier(key);
            }
            return;
        }
        if (existing != null && existing.getAmount() == amount && existing.getOperation() == operation) {
            return; // already exactly what we want, leave it alone
        }
        if (existing != null) {
            inst.removeModifier(key);
        }
        inst.addModifier(new AttributeModifier(key, amount, operation));
    }

    /** Removes a milestone attribute modifier keyed by {@code subId}. */
    protected void clearAttr(Player player, Attribute attribute, String subId) {
        AttributeUtil.clear(player, attribute, subId);
    }

    /**
     * Per-player rate limit for spammy event-driven XP (e.g. dive hits): returns true at most once
     * per {@code seconds}, recording the award when it does. Uses the 1/s global tick as its clock.
     */
    protected boolean readyForXp(Player player, long seconds) {
        long now = plugin().tick();
        UUID id = player.getUniqueId();
        Long last = xpCooldowns.get(id);
        if (last != null && now - last < seconds) {
            return false;
        }
        xpCooldowns.put(id, now);
        return true;
    }

    @Override
    public void onRemove(Player player) {
        distanceAcc.remove(player.getUniqueId());
        xpCooldowns.remove(player.getUniqueId());
    }
}
