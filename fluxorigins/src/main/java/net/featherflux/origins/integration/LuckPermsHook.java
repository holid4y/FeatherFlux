package net.featherflux.origins.integration;

import net.featherflux.origins.FluxOrigins;

/** Only detects LuckPerms for now, so /origin debug integrations shows the right status. */
public class LuckPermsHook extends AbstractIntegrationHook {

    LuckPermsHook(FluxOrigins plugin) {
        super(plugin, "LuckPerms", "LuckPerms", "luckperms");
    }

    @Override
    protected void onEnable() {
        plugin.log().info("LuckPerms detected: permission integration not implemented yet.");
    }
}
