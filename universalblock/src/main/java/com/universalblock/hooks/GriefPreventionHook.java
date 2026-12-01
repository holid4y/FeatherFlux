package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * GriefPrevention hook, all through reflection.
 *
 * Finds the claim owner at a location, which is used for two things:
 * - owner of containers inside a claim, for {@link BlockFlag#CONTAINERS}
 * - blocking interaction inside a blocked player's claim
 * ({@link BlockFlag#CLAIMS})
 *
 * Since it's all reflection inside try/catch, an incompatible version just turns the
 * feature off.
 */
public final class GriefPreventionHook implements Hook {

    private final UniversalBlock plugin;

    private boolean enabled;
    private Object dataStore;
    private Method getClaimAt;
    private Object[] claimArgsTemplate;
    private Method getOwnerId;
    private Field ownerIdField;

    public GriefPreventionHook(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @Override
    public String pluginName() {
        return "GriefPrevention";
    }

    @Override
    public Set<BlockFlag> handledFlags() {
        return Set.of(BlockFlag.CONTAINERS, BlockFlag.CLAIMS, BlockFlag.CLAIM_ENTRY);
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void enable() {
        try {
            Plugin gp = Bukkit.getPluginManager().getPlugin("GriefPrevention");
            if (gp == null) {
                return;
            }
            // GriefPrevention keeps a public 'dataStore' field.
            Field dataStoreField = gp.getClass().getField("dataStore");
            this.dataStore = dataStoreField.get(gp);
            if (dataStore == null) {
                return;
            }
            // getClaimAt(Location, ...) changed signature between versions, so look it up loosely.
            for (Method m : dataStore.getClass().getMethods()) {
                if (m.getName().equals("getClaimAt")
                        && m.getParameterCount() >= 3
                        && m.getParameterTypes()[0] == Location.class) {
                    this.getClaimAt = m;
                    this.claimArgsTemplate = buildArgsTemplate(m.getParameterTypes());
                    break;
                }
            }
            if (getClaimAt == null) {
                plugin.getLogger().warning("GriefPrevention encontrado, mas getClaimAt não pôde ser resolvido.");
                return;
            }
            this.enabled = true;
        } catch (Throwable t) {
            this.enabled = false;
            plugin.getLogger().warning("Não foi possível habilitar a integração com o GriefPrevention: " + t.getMessage());
        }
    }

    /**
     * Owner of the claim at this location.
     *
     * @return the owner, or empty if there's no claim, it's an admin claim, or GP isn't usable.
     */
    public Optional<UUID> getClaimOwner(Location location) {
        if (!enabled) {
            return Optional.empty();
        }
        try {
            Object[] args = claimArgsTemplate.clone();
            args[0] = location;
            Object claim = getClaimAt.invoke(dataStore, args);
            if (claim == null) {
                return Optional.empty();
            }
            Object ownerId = extractOwnerId(claim);
            return ownerId instanceof UUID uuid ? Optional.of(uuid) : Optional.empty();
        } catch (Throwable t) {
            return Optional.empty();
        }
    }

    private Object extractOwnerId(Object claim) throws Exception {
        if (getOwnerId == null && ownerIdField == null) {
            try {
                getOwnerId = claim.getClass().getMethod("getOwnerID");
            } catch (NoSuchMethodException e) {
                ownerIdField = claim.getClass().getField("ownerID");
            }
        }
        if (getOwnerId != null) {
            return getOwnerId.invoke(claim);
        }
        return ownerIdField.get(claim);
    }

    /**
     * Arguments for getClaimAt. Every boolean is {@code false}; ignoreHeight=false matters, it
     * keeps blocks above/below the claim's vertical limits from counting.
     */
    private Object[] buildArgsTemplate(Class<?>[] types) {
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            if (i == 0) {
                args[i] = null; // Location, filled in on every call
            } else if (types[i] == boolean.class) {
                args[i] = false;
            } else {
                args[i] = null;
            }
        }
        return args;
    }
}
