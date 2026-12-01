package com.universalblock.util;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Puts a player's skin on GUI heads ({@link SkullMeta}).
 *
 * Online players and profiles already in Paper's cache get their skin right away. Offline
 * profiles that aren't cached are loaded with {@link #loadAsync(OfflinePlayer)}, with
 * duplicate requests shared and the total capped so opening the GUI doesn't fire a burst.
 *
 * Don't fall back to {@link SkullMeta#setOwningPlayer(OfflinePlayer)}: on Paper 26 it quietly
 * schedules {@link PlayerProfile#update()} when the texture is missing, and then we get no
 * say over concurrency, retries or updating the slot.
 */
public final class PlayerHeads {

    private static final int LOAD_LANES = 2;
    private static final long FAILURE_RETRY_NANOS = TimeUnit.MINUTES.toNanos(5);

    private static final Map<UUID, PlayerProfile> PROFILE_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, CompletableFuture<Boolean>> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RETRY_AFTER = new ConcurrentHashMap<>();

    private static final Object LOAD_QUEUE_LOCK = new Object();
    private static final List<CompletableFuture<Void>> LOAD_TAILS = new ArrayList<>(
            Collections.nCopies(LOAD_LANES, CompletableFuture.<Void>completedFuture(null)));

    private PlayerHeads() {
    }

    /**
     * Applies a texture that's already available, never starts a lookup.
     *
     * Main thread, for every player online or offline.
     */
    public static void apply(SkullMeta skull, OfflinePlayer owner) {
        if (skull == null || owner == null) {
            return;
        }

        PlayerProfile profile = findAvailableProfile(owner);
        if (profile != null) {
            skull.setPlayerProfile(profile);
        }
    }

    /**
     * Loads an offline player's texture without blocking the main thread.
     *
     * Completes with {@code true} only when a new texture showed up and the GUI should refresh
     * the slot. Requests for the same UUID share one future.
     */
    public static CompletableFuture<Boolean> loadAsync(OfflinePlayer owner) {
        if (owner == null || findAvailableProfile(owner) != null) {
            return CompletableFuture.completedFuture(false);
        }

        UUID ownerId = owner.getUniqueId();
        long now = System.nanoTime();
        Long retryAfter = RETRY_AFTER.get(ownerId);
        if (retryAfter != null) {
            if (now < retryAfter) {
                return CompletableFuture.completedFuture(false);
            }
            RETRY_AFTER.remove(ownerId, retryAfter);
        }

        CompletableFuture<Boolean> result = new CompletableFuture<>();
        CompletableFuture<Boolean> existing = IN_FLIGHT.putIfAbsent(ownerId, result);
        if (existing != null) {
            return existing;
        }

        PlayerProfile requestProfile = owner.getPlayerProfile();
        enqueue(ownerId, requestProfile, result);
        return result;
    }

    private static PlayerProfile findAvailableProfile(OfflinePlayer owner) {
        UUID ownerId = owner.getUniqueId();
        Player online = owner.getPlayer();
        if (online != null) {
            PlayerProfile profile = online.getPlayerProfile();
            if (hasTexture(profile)) {
                PROFILE_CACHE.put(ownerId, profile);
                return profile;
            }
        }

        PlayerProfile cached = PROFILE_CACHE.get(ownerId);
        if (cached != null) {
            return cached;
        }

        PlayerProfile paperCached = owner.getPlayerProfile();
        paperCached.completeFromCache();
        if (hasTexture(paperCached)) {
            PROFILE_CACHE.put(ownerId, paperCached);
            return paperCached;
        }
        return null;
    }

    private static void enqueue(
            UUID ownerId,
            PlayerProfile requestProfile,
            CompletableFuture<Boolean> result
    ) {
        int lane = Math.floorMod(ownerId.hashCode(), LOAD_LANES);
        synchronized (LOAD_QUEUE_LOCK) {
            CompletableFuture<Void> next = LOAD_TAILS.get(lane)
                    .handle((ignored, failure) -> null)
                    .thenCompose(ignored -> requestProfile.update())
                    .handle((updated, failure) -> {
                        boolean loaded = failure == null && hasTexture(updated);
                        if (loaded) {
                            PROFILE_CACHE.put(ownerId, updated);
                            RETRY_AFTER.remove(ownerId);
                        } else {
                            RETRY_AFTER.put(ownerId, System.nanoTime() + FAILURE_RETRY_NANOS);
                        }
                        IN_FLIGHT.remove(ownerId, result);
                        result.complete(loaded);
                        return null;
                    });
            LOAD_TAILS.set(lane, next);
        }
    }

    private static boolean hasTexture(PlayerProfile profile) {
        return profile != null && !profile.getTextures().isEmpty();
    }
}
