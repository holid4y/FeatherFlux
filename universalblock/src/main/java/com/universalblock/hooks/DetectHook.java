package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;

import java.util.Set;

/**
 * Shared detection and enabled state for optional hooks.
 *
 * Hooks with flags override {@link #enable()} and the callbacks; detect-only hooks just
 * report that the plugin is there.
 */
public abstract class DetectHook implements Hook {

    protected final UniversalBlock plugin;
    private final String pluginName;
    private final Set<BlockFlag> flags;
    protected boolean enabled;

    protected DetectHook(UniversalBlock plugin, String pluginName, Set<BlockFlag> flags) {
        this.plugin = plugin;
        this.pluginName = pluginName;
        this.flags = flags;
    }

    @Override
    public String pluginName() {
        return pluginName;
    }

    @Override
    public Set<BlockFlag> handledFlags() {
        return flags;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public abstract void enable();
}
