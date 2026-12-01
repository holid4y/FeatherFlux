package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.hooks.voice.UBVoicechatPlugin;

import java.util.Set;

/**
 * Simple Voice Chat hook (plugin id "voicechat").
 *
 * Registers a {@code VoicechatPlugin} that mutes blocked players per listener
 * ({@link BlockFlag#VOICE} and {@link BlockFlag#VOICE_GROUPS}). The actual rule lives in
 * {@code VoiceManager}.
 *
 * Everything that touches SVC classes is in {@link UBVoicechatPlugin}, which only gets loaded
 * from here when SVC is installed.
 */
public final class VoiceChatHook extends DetectHook {

    private UBVoicechatPlugin integration;

    public VoiceChatHook(UniversalBlock plugin) {
        super(plugin, "voicechat", Set.of(BlockFlag.VOICE, BlockFlag.VOICE_GROUPS));
    }

    @Override
    public void enable() {
        try {
            this.integration = UBVoicechatPlugin.register(plugin);
            this.enabled = integration != null;
            if (!enabled) {
                plugin.getLogger().warning("Simple Voice Chat detectado: mas o serviço de registro não está disponível.");
            }
        } catch (Throwable t) {
            this.enabled = false;
            plugin.getLogger().warning("Falha ao registrar a integração com o Simple Voice Chat: " + t.getMessage());
        }
    }

    @Override
    public void disable() {
        enabled = false;
        if (integration != null) {
            integration.deactivate();
            integration = null;
        }
    }
}
