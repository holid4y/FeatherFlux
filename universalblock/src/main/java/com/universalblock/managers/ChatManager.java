package com.universalblock.managers;

import com.universalblock.api.BlockFlag;

import java.util.UUID;

/**
 * Chat filtering rule used by {@code ChatListener}.
 */
public final class ChatManager {

    private final BlockManager blockManager;

    public ChatManager(BlockManager blockManager) {
        this.blockManager = blockManager;
    }

    /** {@code true} if {@code viewer} shouldn't see public messages from {@code sender}. */
    public boolean shouldHideChat(UUID viewer, UUID sender) {
        return blockManager.isBlocked(viewer, sender, BlockFlag.CHAT);
    }
}
