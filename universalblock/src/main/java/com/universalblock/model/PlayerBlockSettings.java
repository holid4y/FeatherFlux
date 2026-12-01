package com.universalblock.model;

import com.universalblock.api.BlockFlag;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * What a {@code viewer} has blocked on one {@code target}.
 *
 * The mask is atomic because it's read and written from the main thread, SVC's audio thread
 * and ProtocolLib's packet listeners.
 */
public final class PlayerBlockSettings {

    private final UUID target;
    private final AtomicLong mask;

    public PlayerBlockSettings(UUID target) {
        this(target, 0L);
    }

    public PlayerBlockSettings(UUID target, long mask) {
        this.target = target;
        this.mask = new AtomicLong(BlockFlag.normalizeMask(mask));
    }

    public UUID target() {
        return target;
    }

    public long mask() {
        return mask.get();
    }

    public boolean has(BlockFlag flag) {
        return (mask.get() & flag.mask()) != 0L;
    }

    public boolean set(BlockFlag flag, boolean enabled) {
        long before;
        long after;
        do {
            before = mask.get();
            after = enabled ? before | flag.mask() : before & ~flag.mask();
            after = BlockFlag.normalizeMask(after);
            if (after == before) {
                return false;
            }
        } while (!mask.compareAndSet(before, after));
        return true;
    }

    public boolean toggle(BlockFlag flag) {
        long before;
        long after;
        do {
            before = mask.get();
            after = BlockFlag.normalizeMask(before ^ flag.mask());
            if (after == before) {
                return (after & flag.mask()) != 0L;
            }
        } while (!mask.compareAndSet(before, after));
        return (after & flag.mask()) != 0L;
    }

    public boolean enableAll() {
        return mask.getAndSet(BlockFlag.fullMask()) != BlockFlag.fullMask();
    }

    public boolean disableAll() {
        return mask.getAndSet(0L) != 0L;
    }

    public boolean anyEnabled() {
        return mask.get() != 0L;
    }

    public boolean allEnabled() {
        return (mask.get() & BlockFlag.fullMask()) == BlockFlag.fullMask();
    }

    public int enabledCount() {
        return Long.bitCount(mask.get() & BlockFlag.fullMask());
    }

    /** Independent copy, safe to hand out through the API. */
    public PlayerBlockSettings snapshot() {
        return new PlayerBlockSettings(target, mask.get());
    }
}
