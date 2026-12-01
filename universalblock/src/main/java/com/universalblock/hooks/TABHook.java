package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Goes with the ProtocolLib filter: uses TAB's own API so TAB's teams don't bring the
 * nametag back. The player list entry itself is filtered in ProtocolLibHook.
 */
public final class TABHook extends DetectHook {

    private Object api;
    private Object nameTagManager;
    private Method getPlayer;
    private Method hideNameTag;
    private Method showNameTag;
    private final Set<String> hiddenByUs = new HashSet<>();

    public TABHook(UniversalBlock plugin) {
        super(plugin, "TAB", Set.of(BlockFlag.TAB));
    }

    @Override
    public void enable() {
        try {
            Plugin tab = Bukkit.getPluginManager().getPlugin("TAB");
            if (tab == null) {
                return;
            }
            ClassLoader loader = tab.getClass().getClassLoader();
            Class<?> apiClass = Class.forName("me.neznamy.tab.api.TabAPI", true, loader);
            this.api = apiClass.getMethod("getInstance").invoke(null);
            this.getPlayer = apiClass.getMethod("getPlayer", UUID.class);
            this.nameTagManager = apiClass.getMethod("getNameTagManager").invoke(api);
            if (nameTagManager == null) {
                plugin.getLogger().info("TAB detectado sem NameTagManager; a lista ainda será "
                        + "filtrada pelo ProtocolLib.");
                return;
            }
            for (Method method : nameTagManager.getClass().getMethods()) {
                if (method.getParameterCount() == 2 && method.getName().equals("hideNameTag")) {
                    hideNameTag = method;
                } else if (method.getParameterCount() == 2
                        && method.getName().equals("showNameTag")) {
                    showNameTag = method;
                }
            }
            if (hideNameTag == null || showNameTag == null) {
                throw new NoSuchMethodException("hideNameTag/showNameTag por viewer");
            }
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            plugin.getLogger().warning("Não foi possível habilitar a API do TAB: "
                    + throwable.getMessage());
        }
    }

    @Override
    public void onFlagChanged(Player viewer, Player target, BlockFlag flag, boolean enabled) {
        if (viewer != null && target != null) {
            apply(viewer, target, enabled);
        }
    }

    @Override
    public void onPlayerReady(Player player) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other.equals(player)) {
                continue;
            }
            apply(player, other, plugin.getBlockManager().isBlocked(
                    player.getUniqueId(), other.getUniqueId(), BlockFlag.TAB));
            apply(other, player, plugin.getBlockManager().isBlocked(
                    other.getUniqueId(), player.getUniqueId(), BlockFlag.TAB));
        }
    }

    private void apply(Player viewer, Player target, boolean hide) {
        String key = viewer.getUniqueId() + "|" + target.getUniqueId();
        try {
            Object tabViewer = getPlayer.invoke(api, viewer.getUniqueId());
            Object tabTarget = getPlayer.invoke(api, target.getUniqueId());
            if (tabViewer == null || tabTarget == null) {
                return;
            }
            if (hide && hiddenByUs.add(key)) {
                hideNameTag.invoke(nameTagManager, tabTarget, tabViewer);
            } else if (!hide && hiddenByUs.remove(key)) {
                showNameTag.invoke(nameTagManager, tabTarget, tabViewer);
            }
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("TAB não pôde atualizar " + key + ": "
                    + exception.getMessage());
        }
    }

    @Override
    public void disable() {
        if (enabled) {
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                for (Player target : Bukkit.getOnlinePlayers()) {
                    if (!viewer.equals(target)) {
                        apply(viewer, target, false);
                    }
                }
            }
        }
        enabled = false;
        hiddenByUs.clear();
    }

    @Override
    public void onPlayerQuit(UUID player) {
        String id = player.toString();
        hiddenByUs.removeIf(key -> key.startsWith(id + "|") || key.endsWith("|" + id));
    }
}
