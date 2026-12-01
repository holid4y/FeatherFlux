package net.featherflux.origins.integration;

import net.featherflux.origins.FluxOrigins;

/**
 * Only detects PlaceholderAPI for now. Placeholders like {@code %fluxorigins_origin%} would need
 * PAPI as a compile dependency.
 */
public class PlaceholderAPIHook extends AbstractIntegrationHook {

    PlaceholderAPIHook(FluxOrigins plugin) {
        super(plugin, "PlaceholderAPI", "PlaceholderAPI", "placeholderapi");
    }

    @Override
    protected void onEnable() {
        plugin.log().info("PlaceholderAPI detected: placeholder expansion not implemented yet.");
    }
}
