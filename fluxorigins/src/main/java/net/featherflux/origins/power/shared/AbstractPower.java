package net.featherflux.origins.power.shared;

import net.featherflux.origins.FluxOrigins;
import net.featherflux.origins.api.PowerType;
import net.featherflux.origins.api.TickCadence;
import net.featherflux.origins.integration.ClaimProtectionService;
import net.featherflux.origins.integration.IntegrationManager;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Convenience base storing the power id and exposing the plugin singleton. */
public abstract class AbstractPower implements PowerType {

    /** Per-class cache of "does this power actually override onTick?" (see {@link #getTickCadence}). */
    private static final Map<Class<?>, Boolean> OVERRIDES_ON_TICK = new ConcurrentHashMap<>();

    protected final String id;
    private final TickCadence defaultCadence;

    protected AbstractPower(String id) {
        this.id = id;
        this.defaultCadence = overridesOnTick(getClass()) ? TickCadence.EVERY_SECOND : TickCadence.EVENT_ONLY;
    }

    @Override
    public String getId() {
        return id;
    }

    /**
     * Powers with no onTick anywhere get skipped by the dispatcher automatically. Slower powers
     * override this.
     */
    @Override
    public TickCadence getTickCadence() {
        return defaultCadence;
    }

    private static boolean overridesOnTick(Class<?> type) {
        return OVERRIDES_ON_TICK.computeIfAbsent(type, t -> {
            try {
                return t.getMethod("onTick", org.bukkit.entity.Player.class).getDeclaringClass() != PowerType.class;
            } catch (NoSuchMethodException e) {
                return true; // can't tell, err on the side of ticking
            }
        });
    }

    protected FluxOrigins plugin() {
        return FluxOrigins.instance();
    }

    /** Claim-protection checks (GriefPrevention when present, otherwise allow-all). */
    protected ClaimProtectionService claims() {
        IntegrationManager integrations = plugin().integrations();
        return integrations == null ? ClaimProtectionService.ALLOW_ALL : integrations.claims();
    }

    /**
     * Gets the online player and checks this exact power is still applied. Use it in delayed
     * callbacks instead of holding on to the Player, it also keeps a reload from handing you a new
     * power with the same id.
     */
    protected Player resolveActivePlayer(UUID playerId) {
        Player player = plugin().getServer().getPlayer(playerId);
        if (player == null) {
            return null;
        }
        var data = plugin().data().get(playerId);
        return data != null && data.getPowers().contains(this) ? player : null;
    }

    @Override
    public void onApply(org.bukkit.entity.Player player) {}

    @Override
    public void onRemove(org.bukkit.entity.Player player) {}

    /**
     * True when the player's main hand holds any tier of spear, the vanilla 26.x charge weapon.
     * Used to cap coelho/cabra dash hits (RabbitDashPower / LeapPower).
     */
    protected static boolean isHoldingSpear(org.bukkit.entity.Player player) {
        return player.getInventory().getItemInMainHand().getType().name().endsWith("_SPEAR");
    }
}
