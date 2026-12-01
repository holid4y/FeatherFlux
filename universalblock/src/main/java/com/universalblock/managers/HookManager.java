package com.universalblock.managers;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.hooks.AxGravesHook;
import com.universalblock.hooks.CoreProtectHook;
import com.universalblock.hooks.EssentialsHook;
import com.universalblock.hooks.GSitHook;
import com.universalblock.hooks.GriefPreventionHook;
import com.universalblock.hooks.Hook;
import com.universalblock.hooks.InteractionVisualizerHook;
import com.universalblock.hooks.ProtocolLibHook;
import com.universalblock.hooks.TABHook;
import com.universalblock.hooks.VoiceChatHook;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Finds and manages the optional hooks.
 *
 * If a plugin isn't installed its hook stays off and the rest keeps working.
 */
public final class HookManager {

    private final UniversalBlock plugin;
    private final List<Hook> hooks = new ArrayList<>();

    public HookManager(UniversalBlock plugin) {
        this.plugin = plugin;
        // Every hook. New ones go here.
        hooks.add(new EssentialsHook(plugin));
        hooks.add(new VoiceChatHook(plugin));
        // Don't load compileOnly classes when ProtocolLib isn't installed.
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
            hooks.add(new ProtocolLibHook(plugin));
        }
        hooks.add(new TABHook(plugin));
        hooks.add(new GSitHook(plugin));
        hooks.add(new InteractionVisualizerHook(plugin));
        hooks.add(new AxGravesHook(plugin));
        hooks.add(new CoreProtectHook(plugin));
        hooks.add(new GriefPreventionHook(plugin));
    }

    public void onPlayerReady(Player player) {
        for (Hook hook : hooks) {
            if (!hook.isEnabled()) {
                continue;
            }
            try {
                hook.onPlayerReady(player);
            } catch (Throwable throwable) {
                plugin.getLogger().warning("Erro ao preparar " + hook.pluginName() + ": "
                        + throwable.getMessage());
            }
        }
    }

    /** Turns on every hook whose plugin is present. */
    public void detectAll() {
        for (Hook hook : hooks) {
            boolean present = Bukkit.getPluginManager().getPlugin(hook.pluginName()) != null;
            if (!present) {
                continue;
            }
            try {
                hook.enable();
                if (hook.isEnabled()) {
                    plugin.getLogger().info("Integração habilitada: " + hook.pluginName());
                }
            } catch (Throwable t) {
                plugin.getLogger().warning("Falha ao habilitar integração " + hook.pluginName() + ": " + t.getMessage());
            }
        }
    }

    /** Tells the hooks behind a flag that it just changed. */
    public void onFlagChanged(Player viewer, Player target, BlockFlag flag, boolean enabled) {
        for (Hook hook : hooks) {
            if (hook.isEnabled() && hook.handledFlags().contains(flag)) {
                try {
                    hook.onFlagChanged(viewer, target, flag, enabled);
                } catch (Throwable t) {
                    plugin.getLogger().warning("Erro no hook " + hook.pluginName() + ": " + t.getMessage());
                }
            }
        }
    }

    /**
     * Whether a flag actually works on this server (built in, or its plugin is installed).
     * The GUI uses this to mark missing integrations.
     */
    public boolean isFlagSupported(BlockFlag flag) {
        if (flag.requiredPlugin().isEmpty()) {
            return true;
        }
        if (flag == BlockFlag.SOUNDS || flag == BlockFlag.PARTICLES
                || flag == BlockFlag.SCOREBOARD) {
            return getHook(ProtocolLibHook.class).map(ProtocolLibHook::isEnabled).orElse(false);
        }
        return hooks.stream().anyMatch(h -> h.isEnabled() && h.handledFlags().contains(flag));
    }

    /** Looks up a hook by type. */
    @SuppressWarnings("unchecked")
    public <T extends Hook> Optional<T> getHook(Class<T> type) {
        return hooks.stream().filter(type::isInstance).map(h -> (T) h).findFirst();
    }

    public void disableAll() {
        for (Hook hook : hooks) {
            try {
                hook.disable();
            } catch (Throwable ignored) {
                // Ignore errors on disable.
            }
        }
    }

    public void reload() {
        for (Hook hook : hooks) {
            if (!hook.isEnabled()) {
                continue;
            }
            try {
                hook.reload();
            } catch (Throwable throwable) {
                plugin.getLogger().warning("Falha ao recarregar " + hook.pluginName() + ": "
                        + throwable.getMessage());
            }
        }
    }

    public void onPlayerQuit(Player player) {
        for (Hook hook : hooks) {
            if (!hook.isEnabled()) {
                continue;
            }
            try {
                hook.onPlayerQuit(player.getUniqueId());
            } catch (Throwable throwable) {
                plugin.getLogger().fine("Falha ao limpar sessão em " + hook.pluginName() + ": "
                        + throwable.getMessage());
            }
        }
    }
}
