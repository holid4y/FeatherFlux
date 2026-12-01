package net.featherflux.origins.api;

/**
 * How often {@link PowerType#onTick} runs, in global tick cycles (1 cycle = 20 game ticks = 1
 * second).
 *
 * The dispatcher already filters on this, so a power marked {@link #EVERY_2_SECONDS} shouldn't also
 * check {@code tick() % 2}. If only part of the work is slow (particles every 2s, effects every
 * second), keep {@link #EVERY_SECOND} and check the slow part yourself.
 */
public enum TickCadence {

    /** Runs every global cycle (once per second). The default for powers that override onTick. */
    EVERY_SECOND(1),
    EVERY_2_SECONDS(2),
    EVERY_3_SECONDS(3),
    EVERY_5_SECONDS(5),
    EVERY_10_SECONDS(10),
    /** Never dispatched from the tick loop, the power reacts to events only. */
    EVENT_ONLY(0);

    private final int cycles;

    TickCadence(int cycles) {
        this.cycles = cycles;
    }

    /** Number of global cycles between runs; 0 means the power is never ticked. */
    public int cycles() {
        return cycles;
    }

    /** True when a power with this cadence should run on the given global tick value. */
    public boolean shouldRun(long tick) {
        return cycles > 0 && tick % cycles == 0;
    }
}
