package net.featherflux.origins.integration;

import net.featherflux.origins.FluxOrigins;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

/**
 * AxGraves hook: keeps origin wings out of graves (see {@link AxGravesGraveListener}). No AxGraves
 * imports in here, so this class loads fine without it.
 */
public class AxGravesHook extends AbstractIntegrationHook {

    private Listener listener;

    AxGravesHook(FluxOrigins plugin) {
        super(plugin, "AxGraves", "AxGraves", "axgraves");
    }

    @Override
    protected void onEnable() {
        listener = new AxGravesGraveListener();
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        plugin.log().info("AxGraves detected: origin wings will stay out of death graves.");
    }

    @Override
    protected void onDisable() {
        if (listener != null) {
            HandlerList.unregisterAll(listener);
            listener = null;
        }
    }
}
