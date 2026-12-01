package com.universalblock.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

/**
 * Name lookups that never block (no Mojang calls on the main thread).
 */
public final class Players {

    private Players() {
    }

    /**
     * Finds a player (online, or offline and cached) by name.
     *
     * @return the player, or {@code null} if the server never saw them.
     */
    public static OfflinePlayer resolve(String name) {
        OfflinePlayer online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        return Bukkit.getOfflinePlayerIfCached(name);
    }
}
