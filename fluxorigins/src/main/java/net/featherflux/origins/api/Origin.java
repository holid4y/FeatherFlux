package net.featherflux.origins.api;

import java.util.List;

/**
 * An origin and everything it gives.
 *
 * @param id           lowercase id, e.g. {@code "otter"}
 * @param displayName  name shown in game, e.g. {@code "Lontra"}
 * @param skullTexture texture URL for the GUI head, or {@code null} to use {@code fallbackIcon}
 * @param fallbackIcon GUI icon when there's no skull texture
 * @param powers       powers applied to the player
 * @param infos        name and lore shown in the GUI, kept apart from the powers
 */
public record Origin(
        String id,
        String displayName,
        String skullTexture,
        org.bukkit.Material fallbackIcon,
        List<PowerType> powers,
        List<PowerInfo> infos) {

    public record PowerInfo(String name, List<String> lore) {
        public PowerInfo(String name, String... lore) {
            this(name, List.of(lore));
        }
    }
}
