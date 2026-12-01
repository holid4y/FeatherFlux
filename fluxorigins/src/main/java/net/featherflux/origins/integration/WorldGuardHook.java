package net.featherflux.origins.integration;

import net.featherflux.origins.FluxOrigins;

/** Only detects WorldGuard for now. Region checks like the GriefPrevention ones aren't done yet. */
public class WorldGuardHook extends AbstractIntegrationHook {

    WorldGuardHook(FluxOrigins plugin) {
        super(plugin, "WorldGuard", "WorldGuard", "worldguard");
    }

    @Override
    protected void onEnable() {
        plugin.log().info("WorldGuard detected: region checks not implemented yet.");
    }
}
