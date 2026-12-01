package com.universalblock.managers;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.model.PlayerBlockSettings;
import com.universalblock.storage.CacheManager;
import com.universalblock.storage.SQLiteStorage;
import org.bukkit.Bukkit;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

/**
 * Holds the block state. Reads from events are in-memory only; every SQLite write goes
 * through a single-thread executor so writes stay in order.
 */
public final class BlockManager {

    private record PreparedPlayer(Map<UUID, Long> outgoing, Map<UUID, Long> incoming) {
    }

    private final UniversalBlock plugin;
    private final SQLiteStorage storage;
    private final CacheManager cache;
    private final ExecutorService databaseExecutor;
    private final Map<UUID, PreparedPlayer> preparedPlayers = new ConcurrentHashMap<>();
    private final Map<UUID, Long> sessions = new ConcurrentHashMap<>();
    private final AtomicBoolean acceptingWork = new AtomicBoolean(true);
    private final Object lifecycleLock = new Object();

    public BlockManager(UniversalBlock plugin, SQLiteStorage storage, CacheManager cache) {
        this.plugin = plugin;
        this.storage = storage;
        this.cache = cache;
        this.databaseExecutor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "UniversalBlock-Database");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Preloads both directions during AsyncPlayerPreLoginEvent. The wait only happens on the async
     * login thread, and it means the cache is never empty right after join.
     */
    public boolean preparePlayer(UUID player, long timeout, TimeUnit unit) {
        if (!acceptingWork.get()) {
            return false;
        }
        Future<PreparedPlayer> future = null;
        try {
            future = databaseExecutor.submit(() -> readPlayer(player));
            PreparedPlayer prepared = future.get(timeout, unit);
            preparedPlayers.put(player, prepared);
            Bukkit.getScheduler().runTaskLater(plugin,
                    () -> preparedPlayers.remove(player, prepared), 20L * 60L);
            return true;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            if (future != null) {
                future.cancel(true);
            }
            return false;
        } catch (TimeoutException timeoutException) {
            if (future != null) {
                future.cancel(true);
            }
            plugin.getLogger().warning("Timeout ao pré-carregar bloqueios de " + player);
            return false;
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE,
                    "Falha ao pré-carregar bloqueios de " + player, exception);
            return false;
        }
    }

    /** Moves the preload into the cache; falls back to an async load for /reload. */
    public void loadPlayer(UUID player, Runnable afterLoad) {
        long session = sessions.merge(player, 1L, Long::sum);
        PreparedPlayer prepared = preparedPlayers.remove(player);
        if (prepared != null) {
            install(player, prepared);
            runAfterLoad(afterLoad);
            return;
        }
        if (!acceptingWork.get()) {
            return;
        }
        databaseExecutor.execute(() -> {
            try {
                PreparedPlayer loaded = readPlayer(player);
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (sessions.getOrDefault(player, -1L) != session
                            || Bukkit.getPlayer(player) == null) {
                        return;
                    }
                    install(player, loaded);
                    runAfterLoad(afterLoad);
                });
            } catch (SQLException exception) {
                plugin.getLogger().log(Level.SEVERE,
                        "Falha ao carregar bloqueios de " + player, exception);
            }
        });
    }

    private PreparedPlayer readPlayer(UUID player) throws SQLException {
        return new PreparedPlayer(storage.loadViewer(player), storage.loadTarget(player));
    }

    private void install(UUID player, PreparedPlayer prepared) {
        Map<UUID, PlayerBlockSettings> outgoing = new HashMap<>();
        prepared.outgoing().forEach((target, mask) ->
                outgoing.put(target, new PlayerBlockSettings(target, mask)));
        Map<UUID, Long> incoming = new HashMap<>(prepared.incoming());
        incoming.replaceAll((viewer, mask) -> BlockFlag.normalizeMask(mask));
        // A setting can change between pre-login and join. Viewers who are already online have
        // the newest data, so they win over the preloaded reverse snapshot.
        for (org.bukkit.entity.Player online : Bukkit.getOnlinePlayers()) {
            PlayerBlockSettings settings = cache.get(online.getUniqueId(), player);
            if (settings != null && settings.anyEnabled()) {
                incoming.put(online.getUniqueId(), settings.mask());
            } else {
                incoming.remove(online.getUniqueId());
            }
        }
        cache.load(player, outgoing, incoming);
    }

    private void runAfterLoad(Runnable afterLoad) {
        if (afterLoad != null) {
            afterLoad.run();
        }
    }

    public void unloadPlayer(UUID player) {
        sessions.merge(player, 1L, Long::sum);
        preparedPlayers.remove(player);
        cache.unload(player);
    }

    public void discardPreparedPlayer(UUID player) {
        preparedPlayers.remove(player);
    }

    public boolean isLoaded(UUID viewer) {
        return cache.isLoaded(viewer);
    }

    /** One-way check viewer -> target, memory only. */
    public boolean isBlocked(UUID viewer, UUID target, BlockFlag flag) {
        if (viewer == null || target == null || flag == null || viewer.equals(target)) {
            return false;
        }
        PlayerBlockSettings settings = cache.get(viewer, target);
        return settings != null && settings.has(flag);
    }

    /** Mutual rule: true if either side blocked the other on this flag. */
    public boolean isEitherBlocked(UUID first, UUID second, BlockFlag flag) {
        return isBlocked(first, second, flag) || isBlocked(second, first, flag);
    }

    /**
     * Checks a viewer that may be offline without touching SQLite. When target is online its
     * reverse index already has every offline viewer that blocked it.
     */
    public boolean isBlockedConsideringOffline(UUID viewer, UUID target, BlockFlag flag) {
        if (viewer == null || target == null || flag == null || viewer.equals(target)) {
            return false;
        }
        if (cache.isLoaded(viewer)) {
            return isBlocked(viewer, target, flag);
        }
        return (BlockFlag.normalizeMask(cache.getIncomingMask(target, viewer))
                & flag.mask()) != 0L;
    }

    /** Independent copy; changing it doesn't affect the cache or the database. */
    public PlayerBlockSettings getSettings(UUID viewer, UUID target) {
        if (viewer == null || target == null) {
            return new PlayerBlockSettings(target);
        }
        PlayerBlockSettings settings = cache.get(viewer, target);
        return settings == null ? new PlayerBlockSettings(target) : settings.snapshot();
    }

    public List<UUID> getBlockedTargets(UUID viewer) {
        List<UUID> targets = new ArrayList<>();
        cache.getViewerMap(viewer).forEach((target, settings) -> {
            if (settings.anyEnabled()) {
                targets.add(target);
            }
        });
        return targets;
    }

    public List<UUID> getViewersBlocking(UUID target, BlockFlag flag) {
        List<UUID> viewers = new ArrayList<>();
        for (org.bukkit.entity.Player online : Bukkit.getOnlinePlayers()) {
            if (isBlocked(online.getUniqueId(), target, flag)) {
                viewers.add(online.getUniqueId());
            }
        }
        return viewers;
    }

    public boolean setBlocked(UUID viewer, UUID target, BlockFlag flag, boolean enabled) {
        synchronized (lifecycleLock) {
            if (!validMutation(viewer, target, flag)) {
                return false;
            }
            PlayerBlockSettings settings = cache.getOrCreate(viewer, target);
            long beforeMask = settings.mask();
            if (!settings.set(flag, enabled)) {
                return false;
            }
            long mask = settings.mask();
            cache.updateIncoming(target, viewer, mask);
            persist(viewer, target, mask);
            // Scheduling happens under the same lock as the change so the order holds even when
            // other plugins call the API from different threads.
            applyEffect(() -> plugin.getEffectManager().onMaskChanged(
                    viewer, target, beforeMask, mask));
        }
        return true;
    }

    public boolean setAll(UUID viewer, UUID target, boolean enabled) {
        synchronized (lifecycleLock) {
            if (!validMutation(viewer, target, BlockFlag.CHAT)) {
                return false;
            }
            PlayerBlockSettings settings = cache.getOrCreate(viewer, target);
            boolean changed = enabled ? settings.enableAll() : settings.disableAll();
            if (!changed) {
                return false;
            }
            long mask = settings.mask();
            cache.updateIncoming(target, viewer, mask);
            persist(viewer, target, mask);
            applyEffect(() -> plugin.getEffectManager().onBulkChanged(viewer, target));
        }
        return true;
    }

    public boolean unblockAll(UUID viewer, UUID target) {
        synchronized (lifecycleLock) {
            if (viewer == null || target == null || viewer.equals(target) || !cache.isLoaded(viewer)) {
                return false;
            }
            PlayerBlockSettings settings = cache.get(viewer, target);
            if (settings == null || !settings.anyEnabled()) {
                return false;
            }
            cache.remove(viewer, target);
            persist(viewer, target, 0L);
            applyEffect(() -> plugin.getEffectManager().onBulkChanged(viewer, target));
        }
        return true;
    }

    private boolean validMutation(UUID viewer, UUID target, BlockFlag flag) {
        return acceptingWork.get() && viewer != null && target != null && flag != null
                && !viewer.equals(target) && cache.isLoaded(viewer);
    }

    private void applyEffect(Runnable effect) {
        if (Bukkit.isPrimaryThread()) {
            effect.run();
        } else if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTask(plugin, effect);
        }
    }

    private void persist(UUID viewer, UUID target, long mask) {
        if (!acceptingWork.get()) {
            return;
        }
        databaseExecutor.execute(() -> {
            for (int attempt = 1; attempt <= 3; attempt++) {
                try {
                    storage.upsert(viewer, target, mask);
                    return;
                } catch (SQLException exception) {
                    if (attempt == 3) {
                        plugin.getLogger().log(Level.SEVERE,
                                "Falha definitiva ao salvar " + viewer + " -> " + target, exception);
                        return;
                    }
                    try {
                        Thread.sleep(50L * attempt);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        });
    }

    /** Flushes pending writes in order and stops before SQLiteStorage.close(). */
    public void shutdown() {
        synchronized (lifecycleLock) {
            if (!acceptingWork.compareAndSet(true, false)) {
                return;
            }
            databaseExecutor.shutdown();
        }
        try {
            if (!databaseExecutor.awaitTermination(15, TimeUnit.SECONDS)) {
                plugin.getLogger().severe("Timeout ao drenar gravações do banco; interrompendo executor.");
                databaseExecutor.shutdownNow();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            databaseExecutor.shutdownNow();
        }
        preparedPlayers.clear();
        sessions.clear();
    }
}
