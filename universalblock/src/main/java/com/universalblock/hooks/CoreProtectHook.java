package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * CoreProtect's API says blockLookup must run off the main thread, so lookups happen async
 * and the resolved owner comes back on the main thread.
 */
public final class CoreProtectHook implements Hook, Listener {

    private final UniversalBlock plugin;
    private boolean enabled;
    private Object api;
    private int lookbackSeconds;
    private Method blockLookup;
    private Method queueLookup;
    private Method parseResult;
    private final ConcurrentHashMap<String, CachedOwner> ownerCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CompletableFuture<UUID>> pending = new ConcurrentHashMap<>();

    public CoreProtectHook(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @Override
    public String pluginName() {
        return "CoreProtect";
    }

    @Override
    public Set<BlockFlag> handledFlags() {
        return Set.of(BlockFlag.CONTAINERS);
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void enable() {
        try {
            Plugin coreProtect = Bukkit.getPluginManager().getPlugin("CoreProtect");
            if (coreProtect == null) {
                return;
            }
            Object resolvedApi = coreProtect.getClass().getMethod("getAPI").invoke(coreProtect);
            boolean apiEnabled = (boolean) resolvedApi.getClass().getMethod("isEnabled").invoke(resolvedApi);
            int version = (int) resolvedApi.getClass().getMethod("APIVersion").invoke(resolvedApi);
            if (!apiEnabled || version < 6) {
                plugin.getLogger().warning("CoreProtect encontrado, mas a API é incompatível (v"
                        + version + ").");
                return;
            }
            this.api = resolvedApi;
            this.blockLookup = resolvedApi.getClass().getMethod("blockLookup", Block.class, int.class);
            try {
                this.queueLookup = resolvedApi.getClass().getMethod("queueLookup", Block.class);
            } catch (NoSuchMethodException ignored) {
                this.queueLookup = null;
            }
            this.parseResult = resolvedApi.getClass().getMethod("parseResult", String[].class);
            this.lookbackSeconds = Math.max(1,
                    plugin.getConfig().getInt("coreprotect.lookback-seconds", 157_680_000));
            Bukkit.getPluginManager().registerEvents(this, plugin);
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            plugin.getLogger().warning("Não foi possível habilitar CoreProtect: "
                    + throwable.getMessage());
        }
    }

    public boolean hasCachedContainerOwner(Block block) {
        CachedOwner cached = ownerCache.get(key(block));
        return cached != null && cached.expiresAt() > System.currentTimeMillis();
    }

    public Optional<UUID> getCachedContainerOwner(Block block) {
        CachedOwner cached = ownerCache.get(key(block));
        if (cached == null || cached.expiresAt() <= System.currentTimeMillis()) {
            return Optional.empty();
        }
        return Optional.ofNullable(cached.owner());
    }

    /**
     * Finds the owners of these blocks. Identical lookups already in flight are shared, and the
     * callback always runs on the main thread.
     */
    public void resolveContainerOwners(List<Block> blocks, Consumer<List<UUID>> callback) {
        List<CompletableFuture<UUID>> futures = new ArrayList<>(blocks.size());
        for (Block block : blocks) {
            futures.add(resolve(block));
        }
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).whenComplete((ignored, error) -> {
            Runnable deliver = () -> {
                List<UUID> owners = new ArrayList<>(futures.size());
                for (CompletableFuture<UUID> future : futures) {
                    owners.add(future.getNow(null));
                }
                callback.accept(owners);
            };
            if (Bukkit.isPrimaryThread()) {
                deliver.run();
            } else if (plugin.isEnabled()) {
                Bukkit.getScheduler().runTask(plugin, deliver);
            }
        });
    }

    private CompletableFuture<UUID> resolve(Block block) {
        String key = key(block);
        CachedOwner cached = ownerCache.get(key);
        if (cached != null && cached.expiresAt() > System.currentTimeMillis()) {
            return CompletableFuture.completedFuture(cached.owner());
        }
        CompletableFuture<UUID> resolved = pending.computeIfAbsent(key, ignored -> {
            CompletableFuture<UUID> future = new CompletableFuture<>();
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                String ownerName = queryOwnerName(block);
                if (!plugin.isEnabled()) {
                    future.complete(null);
                    return;
                }
                Bukkit.getScheduler().runTask(plugin, () -> {
                    UUID owner = resolveUuid(ownerName);
                    ownerCache.put(key, new CachedOwner(owner, System.currentTimeMillis() + 60_000L));
                    future.complete(owner);
                });
            });
            return future;
        });
        resolved.whenComplete((owner, error) -> pending.remove(key, resolved));
        return resolved;
    }

    @SuppressWarnings("unchecked")
    private String queryOwnerName(Block block) {
        try {
            List<String[]> rows = new ArrayList<>();
            if (queueLookup != null) {
                List<String[]> queued = (List<String[]>) queueLookup.invoke(api, block);
                if (queued != null) {
                    rows.addAll(queued);
                }
            }
            List<String[]> persisted = (List<String[]>) blockLookup.invoke(api, block, lookbackSeconds);
            if (persisted != null) {
                rows.addAll(persisted);
            }
            String ownerName = null;
            long bestTimestamp = -1L;
            for (String[] row : rows) {
                Object result = parseResult.invoke(api, (Object) row);
                if (result == null) {
                    continue;
                }
                Method getActionId = result.getClass().getMethod("getActionId");
                if (((Number) getActionId.invoke(result)).intValue() != 1) {
                    continue;
                }
                long timestamp = ((Number) result.getClass().getMethod("getTimestamp")
                        .invoke(result)).longValue();
                if (timestamp > bestTimestamp) {
                    bestTimestamp = timestamp;
                    ownerName = (String) result.getClass().getMethod("getPlayer").invoke(result);
                }
            }
            return ownerName;
        } catch (Throwable throwable) {
            plugin.getLogger().fine("CoreProtect lookup falhou em " + key(block) + ": "
                    + throwable.getMessage());
            return null;
        }
    }

    private UUID resolveUuid(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online.getUniqueId();
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayerIfCached(name);
        return offline == null ? null : offline.getUniqueId();
    }

    private String key(Block block) {
        return block.getWorld().getUID() + ":" + block.getX() + ":" + block.getY()
                + ":" + block.getZ();
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ownerCache.remove(key(event.getBlockPlaced()));
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        ownerCache.remove(key(event.getBlock()));
    }

    @Override
    public void disable() {
        enabled = false;
        HandlerList.unregisterAll(this);
        ownerCache.clear();
        pending.values().forEach(future -> future.complete(null));
        pending.clear();
    }

    @Override
    public void reload() {
        this.lookbackSeconds = Math.max(1,
                plugin.getConfig().getInt("coreprotect.lookback-seconds", 157_680_000));
        ownerCache.clear();
    }

    private record CachedOwner(UUID owner, long expiresAt) {
    }
}
