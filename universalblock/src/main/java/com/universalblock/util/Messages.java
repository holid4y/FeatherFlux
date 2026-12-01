package com.universalblock.util;

import com.universalblock.UniversalBlock;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

/**
 * Messages from config.yml, with the prefix and placeholders.
 */
public final class Messages {

    private final UniversalBlock plugin;

    public Messages(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    /** Configured prefix. */
    public String prefixRaw() {
        return plugin.getConfig().getString("prefixo", "");
    }

    /** Raw message text (no prefix, no colors applied). */
    public String raw(String path) {
        return plugin.getConfig().getString("mensagens." + path, path);
    }

    /**
     * Builds a component from a message, with prefix and placeholders replaced.
     *
     * @param placeholders key/value pairs, e.g. {@code "%jogador%", name}.
     */
    public Component get(String path, String... placeholders) {
        String text = prefixRaw() + raw(path);
        text = replace(text, placeholders);
        return TextUtil.color(text);
    }

    /** Sends a configurable message. */
    public void send(CommandSender sender, String path, String... placeholders) {
        sender.sendMessage(get(path, placeholders));
    }

    private static String replace(String text, String... placeholders) {
        if (placeholders == null) {
            return text;
        }
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace(placeholders[i], placeholders[i + 1]);
        }
        return text;
    }
}
