package net.featherflux.origins.power.origins.raccoon;

import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.power.shared.NightTimeEffectPower;
import net.featherflux.origins.power.shared.ToggleablePower;
import net.featherflux.origins.util.EffectPrefs;
import net.featherflux.origins.util.EffectUtil;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

/**
 * Scavenger eyes: night vision whenever it is actually dim, at night or in low light (caves,
 * dense forests, interiors). Bright daylight stays normal, so it reads as a nocturnal animal
 * rather than permanent night vision.
 */
public class NightScavengerPower extends AbstractPower implements ToggleablePower {

    private static final int LOW_LIGHT = 8;

    public NightScavengerPower(String id) {
        super(id);
    }

    @Override
    public EffectPrefs.Toggle toggle() {
        return EffectPrefs.Toggle.NIGHT_VISION;
    }

    @Override
    public void onTick(Player player) {
        boolean dim = NightTimeEffectPower.isNight(player)
                || player.getLocation().getBlock().getLightLevel() < LOW_LIGHT;
        if (dim && EffectPrefs.enabled(player, toggle())) {
            EffectUtil.ensure(player, PotionEffectType.NIGHT_VISION, 0);
        } else {
            EffectUtil.clear(player, PotionEffectType.NIGHT_VISION);
        }
    }

    @Override
    public void onRemove(Player player) {
        EffectUtil.clear(player, PotionEffectType.NIGHT_VISION);
    }
}
