package com.universalblock.storage;

import com.universalblock.model.PlayerBlockSettings;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory index of blocks sent and received by online players.
 *
 * The reverse index answers "did this offline owner block this online player?" without
 * running SQL inside movement, claim or container listeners.
 */
public final class CacheManager {

    private final Map<UUID, Map<UUID, PlayerBlockSettings>> outgoing = new ConcurrentHashMap<>();
    private final Map<UUID, Map<UUID, Long>> incoming = new ConcurrentHashMap<>();

    public void load(UUID player, Map<UUID, PlayerBlockSettings> sent, Map<UUID, Long> received) {
        outgoing.put(player, new ConcurrentHashMap<>(sent));
        incoming.put(player, new ConcurrentHashMap<>(received));
    }

    public void unload(UUID player) {
        outgoing.remove(player);
        incoming.remove(player);
    }

    public boolean isLoaded(UUID player) {
        return outgoing.containsKey(player);
    }

    public PlayerBlockSettings get(UUID viewer, UUID target) {
        Map<UUID, PlayerBlockSettings> map = outgoing.get(viewer);
        return map == null ? null : map.get(target);
    }

    public PlayerBlockSettings getOrCreate(UUID viewer, UUID target) {
        Map<UUID, PlayerBlockSettings> map = outgoing.get(viewer);
        if (map == null) {
            throw new IllegalStateException("Viewer não carregado: " + viewer);
        }
        return map.computeIfAbsent(target, PlayerBlockSettings::new);
    }

    public Map<UUID, PlayerBlockSettings> getViewerMap(UUID viewer) {
        Map<UUID, PlayerBlockSettings> map = outgoing.get(viewer);
        return map == null ? Collections.emptyMap() : Collections.unmodifiableMap(map);
    }

    public long getIncomingMask(UUID target, UUID viewer) {
        Map<UUID, Long> map = incoming.get(target);
        return map == null ? 0L : map.getOrDefault(viewer, 0L);
    }

    public void updateIncoming(UUID target, UUID viewer, long mask) {
        Map<UUID, Long> map = incoming.get(target);
        if (map == null) {
            return;
        }
        if (mask == 0L) {
            map.remove(viewer);
        } else {
            map.put(viewer, mask);
        }
    }

    public void remove(UUID viewer, UUID target) {
        Map<UUID, PlayerBlockSettings> map = outgoing.get(viewer);
        if (map != null) {
            map.remove(target);
        }
        updateIncoming(target, viewer, 0L);
    }

    public void clear() {
        outgoing.clear();
        incoming.clear();
    }
}
