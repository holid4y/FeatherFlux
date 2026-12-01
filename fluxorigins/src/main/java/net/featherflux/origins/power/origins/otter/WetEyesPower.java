package net.featherflux.origins.power.origins.otter;

import net.featherflux.origins.power.shared.AbstractPower;
import net.featherflux.origins.power.shared.ToggleablePower;
import net.featherflux.origins.util.EffectPrefs;
import net.featherflux.origins.util.EffectUtil;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

/** Clear sight and dolphin's grace while fully submerged. */
public class WetEyesPower extends AbstractPower implements ToggleablePower {

    public WetEyesPower(String id) {
        super(id);
    }

    @Override
    public EffectPrefs.Toggle toggle() {
        return EffectPrefs.Toggle.NIGHT_VISION;
    }

    @Override
    public void onTick(Player player) {
        if (player.isUnderWater()) {
            if (EffectPrefs.enabled(player, toggle())) {
                EffectUtil.ensure(player, PotionEffectType.NIGHT_VISION, 0);
            } else {
                EffectUtil.clear(player, PotionEffectType.NIGHT_VISION);
            }
            EffectUtil.ensure(player, PotionEffectType.DOLPHINS_GRACE, 0);
        } else {
            EffectUtil.clear(player, PotionEffectType.NIGHT_VISION);
            EffectUtil.clear(player, PotionEffectType.DOLPHINS_GRACE);
        }
    }

    @Override
    public void onRemove(Player player) {
        EffectUtil.clear(player, PotionEffectType.NIGHT_VISION);
        EffectUtil.clear(player, PotionEffectType.DOLPHINS_GRACE);
    }
}
