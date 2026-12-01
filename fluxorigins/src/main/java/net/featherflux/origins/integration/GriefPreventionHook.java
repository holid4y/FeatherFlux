package net.featherflux.origins.integration;

import net.featherflux.origins.FluxOrigins;

/**
 * GriefPrevention hook. No GP imports here, {@link GriefPreventionClaimService} has those and is
 * only created once GP is installed.
 */
public class GriefPreventionHook extends AbstractIntegrationHook {

    private ClaimProtectionService service = ClaimProtectionService.ALLOW_ALL;

    GriefPreventionHook(FluxOrigins plugin) {
        super(plugin, "GriefPrevention", "GriefPrevention", "griefprevention");
    }

    @Override
    protected void onEnable() {
        var cfg = plugin.getConfig();
        String base = "integrations.griefprevention.";
        service = new GriefPreventionClaimService(plugin,
                cfg.getBoolean(base + "protect-claims-from-origin-aoe", true),
                cfg.getBoolean(base + "block-hostile-origin-effects-in-other-claims", true),
                cfg.getBoolean(base + "allow-effects-in-own-claims", true),
                cfg.getBoolean(base + "allow-effects-in-admin-claims", false));
        plugin.log().info("GriefPrevention detected: origin abilities will respect land claims.");
    }

    @Override
    protected void onDisable() {
        service = ClaimProtectionService.ALLOW_ALL;
    }

    /** The active claim checks, or {@code ALLOW_ALL} while the hook is inactive. */
    ClaimProtectionService service() {
        return isActive() ? service : ClaimProtectionService.ALLOW_ALL;
    }
}
