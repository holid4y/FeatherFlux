package net.featherflux.origins.power.shared;

import net.featherflux.origins.util.EffectPrefs;

/** A power the player can switch off from "Minha Origem" (see {@link EffectPrefs}). */
public interface ToggleablePower {

    EffectPrefs.Toggle toggle();
}
