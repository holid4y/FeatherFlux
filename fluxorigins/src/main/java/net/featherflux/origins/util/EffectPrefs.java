package net.featherflux.origins.util;

import net.featherflux.origins.FluxOrigins;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

/**
 * Player-chosen switches for origin effects that change how the world looks (night vision, glowing
 * creatures). Stored in the player's own data, so they survive relogs, deaths and origin changes.
 * Absent means on: every origin keeps its default behaviour until the player turns it off.
 */
public final class EffectPrefs {

    public enum Toggle {
        NIGHT_VISION("visao_noturna", "Visão noturna", Material.GOLDEN_CARROT,
                "Enxergar no escuro com os olhos da sua origem."),
        REVEAL("revelar_criaturas", "Revelar criaturas", Material.GLOW_INK_SAC,
                "Criaturas próximas brilham através das paredes.");

        private final String key;
        private final String label;
        private final Material icon;
        private final String description;

        Toggle(String key, String label, Material icon, String description) {
            this.key = key;
            this.label = label;
            this.icon = icon;
            this.description = description;
        }

        public String key() {
            return key;
        }

        public String label() {
            return label;
        }

        public Material icon() {
            return icon;
        }

        public String description() {
            return description;
        }

        /** Lookup by {@link #key()}; null for anything else (e.g. a stale GUI item). */
        public static Toggle byKey(String key) {
            for (Toggle t : values()) {
                if (t.key.equals(key)) {
                    return t;
                }
            }
            return null;
        }
    }

    private EffectPrefs() {}

    private static NamespacedKey storageKey(Toggle toggle) {
        return new NamespacedKey(FluxOrigins.instance(), "efeito_" + toggle.key());
    }

    public static boolean enabled(Player player, Toggle toggle) {
        Byte value = player.getPersistentDataContainer().get(storageKey(toggle), PersistentDataType.BYTE);
        return value == null || value != 0;
    }

    /** Flips the switch and returns the new state. */
    public static boolean toggle(Player player, Toggle toggle) {
        boolean now = !enabled(player, toggle);
        if (now) {
            player.getPersistentDataContainer().remove(storageKey(toggle));
        } else {
            player.getPersistentDataContainer().set(storageKey(toggle), PersistentDataType.BYTE, (byte) 0);
        }
        return now;
    }
}
