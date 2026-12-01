package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Hides each grave entity and hologram per viewer through the AxGraves/AxAPI API. */
public final class AxGravesHook extends DetectHook {

    private final Listener eventListener = new Listener() {
    };
    private final Map<Object, Set<UUID>> hiddenByUs = new HashMap<>();
    private Method getGraves;
    private BukkitTask reconcileTask;

    public AxGravesHook(UniversalBlock plugin) {
        super(plugin, "AxGraves", Set.of(BlockFlag.AXGRAVES));
    }

    @Override
    public void enable() {
        try {
            Plugin axGraves = Bukkit.getPluginManager().getPlugin("AxGraves");
            if (axGraves == null) {
                return;
            }
            ClassLoader loader = axGraves.getClass().getClassLoader();
            Class<?> spawnedGraves = Class.forName(
                    "com.artillexstudios.axgraves.grave.SpawnedGraves", true, loader);
            this.getGraves = spawnedGraves.getMethod("getGraves");
            register(loader, "com.artillexstudios.axgraves.api.events.GraveSpawnEvent",
                    this::onSpawn, false);
            register(loader, "com.artillexstudios.axgraves.api.events.GraveInteractEvent",
                    this::onInteraction, true);
            register(loader, "com.artillexstudios.axgraves.api.events.GraveOpenEvent",
                    this::onInteraction, true);
            this.reconcileTask = Bukkit.getScheduler().runTaskTimer(
                    plugin, this::reconcileAll, 1L, 20L);
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            HandlerList.unregisterAll(eventListener);
            plugin.getLogger().warning("Não foi possível habilitar AxGraves: "
                    + throwable.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void register(ClassLoader loader, String className, EventExecutor executor,
                          boolean ignoreCancelled) throws ReflectiveOperationException {
        Class<?> raw = Class.forName(className, true, loader);
        if (!Event.class.isAssignableFrom(raw)) {
            throw new IllegalStateException(className + " não é um evento Bukkit");
        }
        Bukkit.getPluginManager().registerEvent((Class<? extends Event>) raw, eventListener,
                EventPriority.HIGHEST, executor, plugin, ignoreCancelled);
    }

    private void onSpawn(Listener ignored, Event event) {
        Runnable apply = () -> {
            try {
                applyGrave(event.getClass().getMethod("getGrave").invoke(event), null);
            } catch (ReflectiveOperationException exception) {
                plugin.getLogger().fine("Falha ao aplicar grave recém-criado: "
                        + exception.getMessage());
            }
        };
        if (Bukkit.isPrimaryThread()) {
            apply.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, apply);
        }
    }

    private void onInteraction(Listener ignored, Event event) {
        try {
            Player opener = (Player) event.getClass().getMethod("getOpener").invoke(event);
            Object grave = event.getClass().getMethod("getGrave").invoke(event);
            UUID owner = ownerOf(grave);
            if (owner != null && plugin.getBlockManager().isBlocked(
                    opener.getUniqueId(), owner, BlockFlag.AXGRAVES)
                    && event instanceof Cancellable cancellable) {
                cancellable.setCancelled(true);
            }
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("Falha ao validar interação com grave: "
                    + exception.getMessage());
        }
    }

    @Override
    public void onFlagChanged(Player viewer, Player target, BlockFlag flag, boolean enabled) {
        if (viewer != null) {
            reconcileViewer(viewer);
        }
    }

    @Override
    public void onPlayerReady(Player player) {
        reconcileViewer(player);
    }

    private void reconcileAll() {
        Collection<?> graves = graves();
        Set<Object> active = new HashSet<>(graves);
        hiddenByUs.keySet().removeIf(grave -> !active.contains(grave));
        for (Object grave : graves) {
            applyGrave(grave, null);
        }
    }

    private void reconcileViewer(Player viewer) {
        for (Object grave : graves()) {
            applyGrave(grave, viewer);
        }
    }

    private void applyGrave(Object grave, Player onlyViewer) {
        UUID owner = ownerOf(grave);
        if (owner == null) {
            return;
        }
        Collection<? extends Player> viewers = onlyViewer == null
                ? Bukkit.getOnlinePlayers() : Set.of(onlyViewer);
        Set<UUID> hidden = hiddenByUs.computeIfAbsent(grave, ignored -> new HashSet<>());
        for (Player viewer : viewers) {
            if (viewer.getUniqueId().equals(owner)) {
                continue;
            }
            boolean shouldHide = plugin.getBlockManager().isBlocked(
                    viewer.getUniqueId(), owner, BlockFlag.AXGRAVES);
            boolean wasHidden = hidden.contains(viewer.getUniqueId());
            if (shouldHide && !wasHidden) {
                setVisible(grave, viewer, false);
                hidden.add(viewer.getUniqueId());
            } else if (!shouldHide && wasHidden) {
                setVisible(grave, viewer, true);
                hidden.remove(viewer.getUniqueId());
            }
        }
        if (hidden.isEmpty()) {
            hiddenByUs.remove(grave);
        }
    }

    private UUID ownerOf(Object grave) {
        try {
            OfflinePlayer owner = (OfflinePlayer) grave.getClass().getMethod("getPlayer").invoke(grave);
            return owner == null ? null : owner.getUniqueId();
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private void setVisible(Object grave, Player viewer, boolean visible) {
        invokeVisibility(access(grave, "getEntity"), viewer, visible);
        invokeVisibility(access(grave, "getHologram"), viewer, visible);
    }

    private Object access(Object grave, String method) {
        try {
            return grave.getClass().getMethod(method).invoke(grave);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private void invokeVisibility(Object visual, Player viewer, boolean visible) {
        if (visual == null) {
            return;
        }
        try {
            visual.getClass().getMethod(visible ? "show" : "hide", Player.class)
                    .invoke(visual, viewer);
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("AxGraves não expôs show/hide compatível: "
                    + exception.getMessage());
        }
    }

    private Collection<?> graves() {
        if (!enabled && getGraves == null) {
            return Set.of();
        }
        try {
            Object value = getGraves.invoke(null);
            return value instanceof Collection<?> collection
                    ? new ArrayList<>(collection) : Set.of();
        } catch (ReflectiveOperationException exception) {
            return Set.of();
        }
    }

    @Override
    public void disable() {
        if (reconcileTask != null) {
            reconcileTask.cancel();
        }
        HandlerList.unregisterAll(eventListener);
        for (Map.Entry<Object, Set<UUID>> entry : new ArrayList<>(hiddenByUs.entrySet())) {
            for (UUID viewerId : entry.getValue()) {
                Player viewer = Bukkit.getPlayer(viewerId);
                if (viewer != null) {
                    setVisible(entry.getKey(), viewer, true);
                }
            }
        }
        enabled = false;
        hiddenByUs.clear();
    }

    @Override
    public void onPlayerQuit(UUID player) {
        hiddenByUs.values().forEach(viewers -> viewers.remove(player));
        hiddenByUs.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }
}
