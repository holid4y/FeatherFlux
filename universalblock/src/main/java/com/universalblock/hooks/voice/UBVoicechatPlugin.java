package com.universalblock.hooks.voice;

import com.universalblock.UniversalBlock;
import de.maxhenkel.voicechat.api.BukkitVoicechatService;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EntitySoundPacketEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.LocationalSoundPacketEvent;
import de.maxhenkel.voicechat.api.events.Event;
import de.maxhenkel.voicechat.api.events.SoundPacketEvent;
import de.maxhenkel.voicechat.api.events.StaticSoundPacketEvent;
import de.maxhenkel.voicechat.api.packets.SoundPacket;
import org.bukkit.Bukkit;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Simple Voice Chat plugin that mutes blocked players per listener.
 *
 * SVC fires its sound packet events once per listener
 * ({@link LocationalSoundPacketEvent}, {@link StaticSoundPacketEvent}, {@link EntitySoundPacketEvent})
 * with both sender and receiver, so we can cancel just the copy going to whoever blocked the
 * speaker and everyone else still hears normal 3D audio.
 *
 * Only loaded when SVC is present (see {@code com.universalblock.hooks.VoiceChatHook}).
 */
public final class UBVoicechatPlugin implements VoicechatPlugin {

    private final UniversalBlock plugin;
    private volatile boolean active = true;

    public UBVoicechatPlugin(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    /**
     * Registers with SVC's service.
     *
     * @return the registration, or {@code null} if the service isn't there.
     */
    public static UBVoicechatPlugin register(UniversalBlock plugin) {
        BukkitVoicechatService service = Bukkit.getServicesManager().load(BukkitVoicechatService.class);
        if (service == null) {
            return null;
        }
        UBVoicechatPlugin integration = new UBVoicechatPlugin(plugin);
        service.registerPlugin(integration);
        return integration;
    }

    public void deactivate() {
        active = false;
    }

    @Override
    public String getPluginId() {
        return "universalblock";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        // Register each event separately so an SVC version missing one of them doesn't take the
        // others down with it.
        int registered = 0;
        registered += tryRegister(registration, LocationalSoundPacketEvent.class, this::onSound); // proximity
        registered += tryRegister(registration, StaticSoundPacketEvent.class, this::onSound);     // groups
        registered += tryRegister(registration, EntitySoundPacketEvent.class, this::onSound);     // entities
        if (registered == 0) {
            plugin.getLogger().warning("Simple Voice Chat: nenhum evento de som pôde ser registrado "
                    + "(versão incompatível?). O bloqueio de voz ficará inativo.");
        }
    }

    private <T extends Event> int tryRegister(EventRegistration registration, Class<T> type, Consumer<T> handler) {
        try {
            registration.registerEvent(type, handler);
            return 1;
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * Drops this sound packet if the listener blocked the speaker.
     *
     * Runs on SVC's audio thread, so it only reads the concurrent cache and UUIDs and catches
     * everything: an error here must never cut audio for other players.
     */
    private void onSound(SoundPacketEvent<?> event) {
        try {
            if (!active) {
                return;
            }
            if (!event.isCancellable()) {
                return;
            }
            VoicechatConnection receiver = event.getReceiverConnection();
            if (receiver == null) {
                return;
            }
            UUID listener = uuidOf(receiver);
            UUID speaker = event.getPacket() instanceof SoundPacket packet ? packet.getSender() : null;
            if (speaker == null && event.getSenderConnection() != null) {
                speaker = uuidOf(event.getSenderConnection());
            }
            if (listener == null || speaker == null || listener.equals(speaker)) {
                return;
            }
            boolean inGroup = SoundPacketEvent.SOURCE_GROUP.equals(event.getSource());
            if (plugin.getVoiceManager().shouldMute(listener, speaker, inGroup)) {
                event.cancel();
            }
        } catch (Throwable ignored) {
            // Never let an exception reach SVC's audio thread.
        }
    }

    private UUID uuidOf(VoicechatConnection connection) {
        return connection.getPlayer() == null ? null : connection.getPlayer().getUuid();
    }
}
