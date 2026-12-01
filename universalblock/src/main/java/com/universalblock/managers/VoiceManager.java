package com.universalblock.managers;

import com.universalblock.api.BlockFlag;

import java.util.UUID;

/**
 * Voice rule shared by the Simple Voice Chat hook.
 *
 * Kept apart from the SVC code so the same rule works for proximity and for groups.
 */
public final class VoiceManager {

    private final BlockManager blockManager;

    public VoiceManager(BlockManager blockManager) {
        this.blockManager = blockManager;
    }

    /**
     * {@code true} if {@code listener} shouldn't hear {@code speaker}.
     *
     * @param inGroup whether this is inside a voice group.
     */
    public boolean shouldMute(UUID listener, UUID speaker, boolean inGroup) {
        if (blockManager.isBlocked(listener, speaker, BlockFlag.VOICE)) {
            return true;
        }
        return inGroup && blockManager.isBlocked(listener, speaker, BlockFlag.VOICE_GROUPS);
    }
}
