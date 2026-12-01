package com.universalblock.model;

import java.util.UUID;

/**
 * One row of the blocks table, passed between storage and the cache.
 *
 * @param viewer who set the blocks
 * @param target who is blocked
 * @param mask   active flags
 */
public record PlayerBlockEntry(UUID viewer, UUID target, long mask) {
}
