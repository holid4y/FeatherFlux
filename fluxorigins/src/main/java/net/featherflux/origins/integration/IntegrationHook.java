package net.featherflux.origins.integration;

/**
 * Optional hook into another plugin. Never import that plugin's classes here: put them in a
 * separate class that's only created from {@link #onEnable()}, otherwise loading this class throws
 * {@code NoClassDefFoundError} when the plugin is missing.
 */
public interface IntegrationHook {

    /** Display name used in logs and {@code /origin debug integrations}. */
    String name();

    /** Exact plugin name as registered with the {@code PluginManager}. */
    String pluginName();

    /** Key under {@code integrations.<key>} in config.yml. */
    String configKey();

    /** Whether the third-party plugin is installed (set by the manager during detection). */
    boolean isPresent();

    /** Whether the hook is currently enabled and running. */
    boolean isActive();

    /** Human-readable state for status displays. */
    String status();
}
