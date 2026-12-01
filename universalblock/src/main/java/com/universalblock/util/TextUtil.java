package com.universalblock.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/**
 * Adventure text helpers.
 */
public final class TextUtil {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private TextUtil() {
    }

    /** Turns a string with '&' codes into a {@link Component}. */
    public static Component color(String legacy) {
        return LEGACY.deserialize(legacy == null ? "" : legacy);
    }

    /**
     * Same as {@link #color(String)} but drops the default italics on item names and lore.
     */
    public static Component item(String legacy) {
        return color(legacy).decoration(TextDecoration.ITALIC, false);
    }
}
