package com.universalblock.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Every player who has ever joined (online and offline), sorted by name, with an optional
 * name filter.
 */
public final class PlayerDirectory {

    private PlayerDirectory() {
    }

    /**
     * Known players sorted by name (case-insensitive).
     *
     * @param exclude UUID to leave out (usually the viewer)
     * @param filter  partial name match; empty or {@code null} for everyone
     */
    public static List<OfflinePlayer> list(UUID exclude, String filter) {
        String needle = filter == null ? "" : filter.trim().toLowerCase(Locale.ROOT);
        List<OfflinePlayer> result = new ArrayList<>();

        for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
            if (op.getUniqueId().equals(exclude)) {
                continue;
            }
            String name = op.getName();
            if (name == null) {
                continue;
            }
            if (!needle.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(needle)) {
                continue;
            }
            result.add(op);
        }

        result.sort(Comparator.comparing(op -> op.getName().toLowerCase(Locale.ROOT)));
        return result;
    }
}
