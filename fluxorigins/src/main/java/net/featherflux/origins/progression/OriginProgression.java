package net.featherflux.origins.progression;

import java.util.List;

/**
 * One origin's progression: the challenges that give XP and what unlocks at each level. This is
 * what the GUI shows, the actual effects are wired in each origin.
 */
public record OriginProgression(List<Objective> objectives, List<Unlock> unlocks) {

    /** A thematic challenge that awards {@code xp} when performed. */
    public record Objective(String description, int xp) {}

    /** A milestone that becomes active once the player's origin reaches {@code level}. */
    public record Unlock(int level, String name, String description) {}
}
