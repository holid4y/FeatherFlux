package com.universalblock.util;

import com.universalblock.UniversalBlock;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;

/**
 * GUI sounds, set in config.yml (namespaced keys).
 */
public final class Sounds {

    private Sounds() {
    }

    /**
     * Plays the sound at {@code sons.<key>} for the player, if it's enabled.
     *
     * @param key "ligar", "desligar" or "clique"
     */
    public static void play(UniversalBlock plugin, Player player, String key) {
        if (!plugin.getConfig().getBoolean("sons.ativado", true)) {
            return;
        }
        String raw = plugin.getConfig().getString("sons." + key, "");
        if (raw == null || raw.isBlank()) {
            return;
        }
        try {
            Key soundKey = Key.key(raw);
            player.playSound(Sound.sound(soundKey, Sound.Source.MASTER, 1.0f, 1.0f));
        } catch (Exception ignored) {
            // Bad sound key in the config, just skip it.
        }
    }
}
