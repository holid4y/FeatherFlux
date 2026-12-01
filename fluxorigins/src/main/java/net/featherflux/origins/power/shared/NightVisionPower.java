package net.featherflux.origins.power.shared;

import net.featherflux.origins.util.EffectPrefs;
import net.featherflux.origins.util.EffectUtil;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

/** Permanent night vision, unless the player switched it off. */
public class NightVisionPower extends PermanentEffectPower implements ToggleablePower {

    public NightVisionPower(String id) {
        super(id, PotionEffectType.NIGHT_VISION, 0);
    }

    @Override
    public EffectPrefs.Toggle toggle() {
        return EffectPrefs.Toggle.NIGHT_VISION;
    }

    @Override
    public void onApply(Player player) {
        onTick(player);
    }

    @Override
    public void onTick(Player player) {
        if (EffectPrefs.enabled(player, toggle())) {
            super.onTick(player);
        } else {
            EffectUtil.clear(player, PotionEffectType.NIGHT_VISION);
        }
    }
}
