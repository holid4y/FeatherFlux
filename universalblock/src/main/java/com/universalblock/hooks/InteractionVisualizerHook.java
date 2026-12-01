package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * InteractionVisualizer doesn't record which player caused a visual, so it gets assigned once
 * to the nearest player at the moment the entity shows up.
 */
public final class InteractionVisualizerHook extends DetectHook {

    private volatile Map<Object, Collection<Player>> active;
    private volatile Map<Object, Boolean> loaded;
    private Field activeField;
    private Field loadedField;
    private final Map<Object, UUID> ownerByVisual = new HashMap<>();
    private final Map<Object, Set<UUID>> removedByUs = new HashMap<>();
    private final Map<Object, Collection<Player>> baseAudiences = new HashMap<>();
    private final Map<Object, Set<Player>> effectiveAudiences = new HashMap<>();
    private final Map<String, Method> removeMethods = new HashMap<>();
    private final Map<String, Method> spawnMethods = new HashMap<>();
    private final Map<Class<?>, Method> entityIdMethods =
            new java.util.concurrent.ConcurrentHashMap<>();
    private volatile Set<Integer> visualEntityIds = Set.of();
    private volatile int indexedVisualCount = -1;
    private BukkitTask reconcileTask;
    private double attributionRadiusSquared;

    public InteractionVisualizerHook(UniversalBlock plugin) {
        super(plugin, "InteractionVisualizer", Set.of(BlockFlag.INTERACTION_VISUALIZER));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void enable() {
        try {
            Plugin interactionVisualizer = Bukkit.getPluginManager()
                    .getPlugin("InteractionVisualizer");
            if (interactionVisualizer == null) {
                return;
            }
            ClassLoader loader = interactionVisualizer.getClass().getClassLoader();
            Class<?> manager = Class.forName(
                    "com.loohp.interactionvisualizer.managers.PacketManager", true, loader);
            this.activeField = manager.getField("active");
            this.loadedField = manager.getField("loaded");
            this.active = (Map<Object, Collection<Player>>) activeField.get(null);
            this.loaded = (Map<Object, Boolean>) loadedField.get(null);
            indexMethods(manager);
            loadSettings();
            this.reconcileTask = Bukkit.getScheduler().runTaskTimer(
                    plugin, this::reconcile, 1L, 2L);
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            plugin.getLogger().warning("Não foi possível habilitar InteractionVisualizer: "
                    + throwable.getMessage());
        }
    }

    private void loadSettings() {
        double configured = plugin.getConfig()
                .getDouble("integracoes.raio-atribuicao-interaction-visualizer", 3.0D);
        double radius = Double.isFinite(configured)
                ? Math.max(0.5D, Math.min(6.0D, configured)) : 3.0D;
        this.attributionRadiusSquared = radius * radius;
    }

    @Override
    public void reload() {
        loadSettings();
    }

    private void indexMethods(Class<?> manager) {
        for (Method method : manager.getMethods()) {
            String name = method.getName();
            if ((name.equals("removeArmorStand") || name.equals("removeItem")
                    || name.equals("removeItemFrame")) && method.getParameterCount() == 4) {
                removeMethods.put(typeKey(name), method);
            } else if ((name.equals("sendArmorStandSpawn") || name.equals("sendItemSpawn")
                    || name.equals("sendItemFrameSpawn")) && method.getParameterCount() == 2) {
                spawnMethods.put(typeKey(name), method);
            }
        }
    }

    private String typeKey(String methodName) {
        if (methodName.contains("ArmorStand")) {
            return "ArmorStand";
        }
        if (methodName.contains("ItemFrame")) {
            return "ItemFrame";
        }
        return "Item";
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
        if (!enabled || !refreshMaps()) {
            return;
        }
        Set<Object> current = new HashSet<>(active.keySet());
        refreshEntityIds(current);
        ownerByVisual.keySet().removeIf(visual -> !current.contains(visual));
        removedByUs.keySet().removeIf(visual -> !current.contains(visual));
        baseAudiences.keySet().removeIf(visual -> !current.contains(visual));
        effectiveAudiences.keySet().removeIf(visual -> !current.contains(visual));

        for (Object visual : current) {
            try {
                Set<Player> audience = effectiveAudience(visual);
                Collection<Player> baseAudience = baseAudiences.get(visual);
                if (audience == null || baseAudience == null) {
                    continue;
                }
                UUID owner = ownerByVisual.computeIfAbsent(visual, this::inferOwner);
                if (owner == null) {
                    ownerByVisual.remove(visual);
                    continue;
                }
                Set<UUID> removed = removedByUs.computeIfAbsent(visual, ignored -> new HashSet<>());
                for (Player viewer : Bukkit.getOnlinePlayers()) {
                    boolean eligible = baseAudience.contains(viewer);
                    boolean blocked = plugin.getBlockManager().isBlocked(
                            viewer.getUniqueId(), owner, BlockFlag.INTERACTION_VISUALIZER);
                    boolean wasRemoved = removed.contains(viewer.getUniqueId());
                    if (eligible && blocked && audience.contains(viewer)) {
                        audience.remove(viewer);
                        removeVisual(visual, viewer);
                        removed.add(viewer.getUniqueId());
                    } else if (eligible && !blocked && wasRemoved) {
                        audience.add(viewer);
                        if (Boolean.TRUE.equals(loaded.get(visual))) {
                            spawnVisual(visual, viewer);
                        }
                        removed.remove(viewer.getUniqueId());
                    } else if (eligible && !blocked) {
                        audience.add(viewer);
                    } else if (!eligible) {
                        audience.remove(viewer);
                        removed.remove(viewer.getUniqueId());
                    }
                }
                audience.removeIf(player -> !player.isOnline() || !baseAudience.contains(player));
                removed.removeIf(uuid -> Bukkit.getPlayer(uuid) == null);
                if (removed.isEmpty()) {
                    removedByUs.remove(visual);
                }
            } catch (RuntimeException exception) {
                plugin.getLogger().fine("Audience do InteractionVisualizer é incompatível: "
                        + exception.getMessage());
            }
        }
    }

    private Set<Player> effectiveAudience(Object visual) {
        Collection<Player> currentAudience = active.get(visual);
        if (currentAudience == null) {
            return null;
        }
        Set<Player> effective = effectiveAudiences.get(visual);
        if (effective != null && currentAudience == effective) {
            return effective;
        }

        // InteractionVisualizer hands out a live view of the global preferences. Never change it,
        // a per-entity copy keeps a block from changing the player's own settings.
        Set<Player> replacement = java.util.concurrent.ConcurrentHashMap.newKeySet();
        replacement.addAll(currentAudience);
        baseAudiences.put(visual, currentAudience);
        effectiveAudiences.put(visual, replacement);
        active.put(visual, replacement);
        return replacement;
    }

    @SuppressWarnings("unchecked")
    private boolean refreshMaps() {
        try {
            this.active = (Map<Object, Collection<Player>>) activeField.get(null);
            this.loaded = (Map<Object, Boolean>) loadedField.get(null);
            return active != null && loaded != null;
        } catch (IllegalAccessException exception) {
            return false;
        }
    }

    private UUID inferOwner(Object visual) {
        Location location = locationOf(visual);
        if (location == null || location.getWorld() == null) {
            return null;
        }
        Player nearest = null;
        double best = attributionRadiusSquared;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getWorld().equals(location.getWorld())) {
                continue;
            }
            double distance = player.getLocation().distanceSquared(location);
            if (distance <= best) {
                best = distance;
                nearest = player;
            }
        }
        return nearest == null ? null : nearest.getUniqueId();
    }

    private Location locationOf(Object visual) {
        try {
            Object result = visual.getClass().getMethod("getLocation").invoke(visual);
            return result instanceof Location location ? location : null;
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    /** Read-only check used by the ProtocolLib SPAWN_ENTITY filter. */
    public boolean isVisualizerEntity(int entityId) {
        Map<Object, Collection<Player>> current = active;
        if (!enabled || current == null) {
            return false;
        }
        if (visualEntityIds.contains(entityId)) {
            return true;
        }
        if (current.size() != indexedVisualCount) {
            refreshEntityIds(current.keySet());
        }
        return visualEntityIds.contains(entityId);
    }

    private void refreshEntityIds(Collection<?> visuals) {
        Set<Integer> updated = new HashSet<>();
        for (Object visual : visuals) {
            try {
                Method method = entityIdMethods.computeIfAbsent(visual.getClass(), type -> {
                    try {
                        return type.getMethod("getEntityId");
                    } catch (NoSuchMethodException exception) {
                        return null;
                    }
                });
                if (method != null) {
                    updated.add(((Number) method.invoke(visual)).intValue());
                }
            } catch (ReflectiveOperationException | ClassCastException ignored) {
                // Skip only the entity that doesn't fit.
            }
        }
        visualEntityIds = Set.copyOf(updated);
        indexedVisualCount = visuals.size();
    }

    private void removeVisual(Object visual, Player viewer) {
        Method method = removeMethods.get(visual.getClass().getSimpleName());
        if (method == null) {
            return;
        }
        try {
            method.invoke(null, List.of(viewer), visual, false, true);
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("InteractionVisualizer remove falhou: "
                    + exception.getMessage());
        }
    }

    private void spawnVisual(Object visual, Player viewer) {
        Method method = spawnMethods.get(visual.getClass().getSimpleName());
        if (method == null) {
            return;
        }
        try {
            method.invoke(null, List.of(viewer), visual);
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("InteractionVisualizer spawn falhou: "
                    + exception.getMessage());
        }
    }

    @Override
    public void disable() {
        if (enabled && active != null) {
            for (Map.Entry<Object, Collection<Player>> entry : baseAudiences.entrySet()) {
                if (active.containsKey(entry.getKey())) {
                    active.put(entry.getKey(), entry.getValue());
                }
            }
            for (Map.Entry<Object, Set<UUID>> entry : new ArrayList<>(removedByUs.entrySet())) {
                Collection<Player> baseAudience = baseAudiences.get(entry.getKey());
                if (baseAudience == null) {
                    continue;
                }
                for (UUID viewerId : entry.getValue()) {
                    Player viewer = Bukkit.getPlayer(viewerId);
                    if (viewer != null && baseAudience.contains(viewer)) {
                        spawnVisual(entry.getKey(), viewer);
                    }
                }
            }
        }
        enabled = false;
        if (reconcileTask != null) {
            reconcileTask.cancel();
        }
        ownerByVisual.clear();
        removedByUs.clear();
        baseAudiences.clear();
        effectiveAudiences.clear();
        entityIdMethods.clear();
        visualEntityIds = Set.of();
        indexedVisualCount = -1;
    }
}
