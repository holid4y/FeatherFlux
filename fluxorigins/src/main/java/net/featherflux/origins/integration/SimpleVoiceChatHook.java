package net.featherflux.origins.integration;

import net.featherflux.origins.FluxOrigins;

/**
 * Detects Simple Voice Chat (registered as "voicechat") and holds the config values for voice
 * powers I haven't made yet. Safe to call without SVC installed, just check {@link #isActive()}
 * first.
 */
public class SimpleVoiceChatHook extends AbstractIntegrationHook {

    private int wolfHowlRadius = 32;
    private int batEcholocationRadius = 24;
    private int skunkSprayMuffleSeconds = 5;
    private boolean stealthReducesVoiceRange = true;

    SimpleVoiceChatHook(FluxOrigins plugin) {
        super(plugin, "Simple Voice Chat", "voicechat", "simple-voice-chat");
    }

    @Override
    protected void onEnable() {
        var cfg = plugin.getConfig();
        String base = "integrations.simple-voice-chat.";
        wolfHowlRadius = cfg.getInt(base + "wolf-howl-radius", 32);
        batEcholocationRadius = cfg.getInt(base + "bat-echolocation-radius", 24);
        skunkSprayMuffleSeconds = cfg.getInt(base + "skunk-spray-muffle-seconds", 5);
        stealthReducesVoiceRange = cfg.getBoolean(base + "stealth-reduces-voice-range", true);
        plugin.log().info("Simple Voice Chat detected: voice hooks ready (no powers use them yet).");
    }

    /** Radius (blocks) the wolf's howl should be audible through voice chat. */
    public int wolfHowlRadius() {
        return wolfHowlRadius;
    }

    /** Radius (blocks) for future bat/skunk echolocation-style voice pings. */
    public int batEcholocationRadius() {
        return batEcholocationRadius;
    }

    /** How long (seconds) a future skunk spray muffles the victim's voice. */
    public int skunkSprayMuffleSeconds() {
        return skunkSprayMuffleSeconds;
    }

    /** Whether stealth powers should shrink the player's voice range. */
    public boolean stealthReducesVoiceRange() {
        return stealthReducesVoiceRange;
    }
}
