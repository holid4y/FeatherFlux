package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Hides the real player while they sit/crawl/pose and removes GSit's fake pose NPC for the
 * viewer too, otherwise the pose would give them away.
 */
public final class GSitHook extends DetectHook {

    private static final String VISIBILITY_REASON = "gsit";

    private Method isSitting;
    private Method isPosing;
    private Method isCrawling;
    private Method getPose;
    private BukkitTask reconcileTask;
    private final Map<Object, Set<UUID>> hiddenPoseViewers = new HashMap<>();
    private final Set<UUID> activeTargets = new HashSet<>();

    public GSitHook(UniversalBlock plugin) {
        super(plugin, "GSit", Set.of(BlockFlag.GSIT));
    }

    @Override
    public void enable() {
        try {
            Plugin gSit = Bukkit.getPluginManager().getPlugin("GSit");
            if (gSit == null) {
                return;
            }
            Class<?> api = Class.forName("dev.geco.gsit.api.GSitAPI", true,
                    gSit.getClass().getClassLoader());
            this.isSitting = api.getMethod("isEntitySitting", LivingEntity.class);
            this.isPosing = api.getMethod("isPlayerPosing", Player.class);
            this.isCrawling = api.getMethod("isPlayerCrawling", Player.class);
            this.getPose = api.getMethod("getPoseByPlayer", Player.class);
            this.reconcileTask = Bukkit.getScheduler().runTaskTimer(
                    plugin, this::reconcile, 1L, 5L);
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            plugin.getLogger().warning("Não foi possível habilitar GSit: "
                    + throwable.getMessage());
        }
    }

    @Override
    public void onFlagChanged(Player viewer, Player target, BlockFlag flag, boolean enabled) {
        reconcile();
    }

    @Override
    public void onPlayerReady(Player player) {
        reconcile();
    }

    private void reconcile() {
        if (!enabled) {
            return;
        }
        Set<Object> activePoses = new HashSet<>();
        Set<UUID> currentActiveTargets = new HashSet<>();
        for (Player target : Bukkit.getOnlinePlayers()) {
            Object pose = invoke(getPose, target);
            if (pose != null) {
                activePoses.add(pose);
            }
            boolean active = pose != null || booleanInvoke(isSitting, target)
                    || booleanInvoke(isPosing, target) || booleanInvoke(isCrawling, target);
            UUID targetId = target.getUniqueId();
            if (active) {
                currentActiveTargets.add(targetId);
            } else if (!activeTargets.contains(targetId)) {
                // Players who were never in a GSit state don't need the full
                // viewer x target pass every time.
                continue;
            }
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if (viewer.equals(target)) {
                    continue;
                }
                boolean blocked = active && plugin.getBlockManager().isBlocked(
                        viewer.getUniqueId(), targetId, BlockFlag.GSIT);
                plugin.getVisibilityManager().setAuxiliaryHidden(
                        viewer, target, VISIBILITY_REASON, blocked);
                if (pose != null) {
                    setPoseVisible(pose, viewer, !blocked);
                }
            }
        }
        activeTargets.clear();
        activeTargets.addAll(currentActiveTargets);
        hiddenPoseViewers.keySet().removeIf(pose -> !activePoses.contains(pose));
    }

    private void setPoseVisible(Object pose, Player viewer, boolean visible) {
        Set<UUID> hidden = hiddenPoseViewers.computeIfAbsent(pose, ignored -> new HashSet<>());
        boolean wasHidden = hidden.contains(viewer.getUniqueId());
        if (!visible && !wasHidden) {
            // Keep the viewer in GSit's internal set so its proximity check doesn't respawn the NPC
            // next tick, and send the remove packet once.
            addToNearbySet(pose, viewer);
            invokePrivate(pose, "removeViewerPlayer", viewer);
            hidden.add(viewer.getUniqueId());
        } else if (visible && wasHidden) {
            if (isNearby(pose, viewer)) {
                invokePrivate(pose, "addViewerPlayer", viewer);
            }
            hidden.remove(viewer.getUniqueId());
        }
        if (hidden.isEmpty()) {
            hiddenPoseViewers.remove(pose);
        }
    }

    @SuppressWarnings("unchecked")
    private void addToNearbySet(Object pose, Player viewer) {
        Field field = findField(pose.getClass(), "nearbyPlayers");
        if (field == null) {
            return;
        }
        try {
            field.setAccessible(true);
            Object value = field.get(pose);
            if (value instanceof Set<?> set) {
                ((Set<Player>) set).add(viewer);
            }
        } catch (ReflectiveOperationException ignored) {
            // The remove packet still works, the next pass will retry if needed.
        }
    }

    private boolean isNearby(Object pose, Player viewer) {
        Field field = findField(pose.getClass(), "nearbyPlayers");
        if (field == null) {
            return false;
        }
        try {
            field.setAccessible(true);
            Object value = field.get(pose);
            return value instanceof Set<?> set && set.contains(viewer);
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }

    private void invokePrivate(Object target, String name, Player player) {
        Method method = findMethod(target.getClass(), name, Player.class);
        if (method == null) {
            return;
        }
        try {
            method.setAccessible(true);
            method.invoke(target, player);
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("GSit " + name + " indisponível: " + exception.getMessage());
        }
    }

    private Method findMethod(Class<?> type, String name, Class<?> parameter) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name, parameter);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private Object invoke(Method method, Player player) {
        try {
            return method.invoke(null, player);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private boolean booleanInvoke(Method method, Player player) {
        return Boolean.TRUE.equals(invoke(method, player));
    }

    @Override
    public void disable() {
        enabled = false;
        if (reconcileTask != null) {
            reconcileTask.cancel();
        }
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            for (Player target : Bukkit.getOnlinePlayers()) {
                plugin.getVisibilityManager().setAuxiliaryHidden(
                        viewer, target, VISIBILITY_REASON, false);
            }
        }
        hiddenPoseViewers.clear();
        activeTargets.clear();
    }

    @Override
    public void onPlayerQuit(UUID player) {
        activeTargets.remove(player);
        hiddenPoseViewers.values().forEach(viewers -> viewers.remove(player));
        hiddenPoseViewers.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }
}
