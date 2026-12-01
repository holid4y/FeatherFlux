package net.featherflux.origins.integration;

import com.artillexstudios.axgraves.api.events.GraveSpawnEvent;
import com.artillexstudios.axgraves.grave.Grave;
import net.featherflux.origins.power.shared.ElytraFlightPower;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Origin wings come back by themselves on respawn, so they can never end up in a grave: that would
 * duplicate them and let people loot them. ElytraGuardListener already takes them out of the
 * vanilla drops, but AxGraves grabs the inventory its own way, so we pull them out of the grave as
 * soon as it spawns.
 *
 * Uses AxGraves classes directly, so only {@link AxGravesHook} creates it, and only when AxGraves
 * is installed.
 */
class AxGravesGraveListener implements Listener {

    @EventHandler
    public void onGraveSpawn(GraveSpawnEvent e) {
        Grave grave = e.getGrave();
        Inventory storage = grave.getGui();
        if (storage == null) {
            return;
        }
        boolean removed = false;
        ItemStack[] contents = storage.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (ElytraFlightPower.isProtectedWings(contents[i])) {
                storage.setItem(i, null);
                removed = true;
            }
        }
        if (removed) {
            grave.updateHologram(); // refresh the displayed item count after pulling the wings
        }
    }
}
