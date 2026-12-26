package velrondevs.tacz.guns.ammo.external;

import velrondevs.tacz.guns.api.DefaultAssets;
import velrondevs.tacz.guns.api.item.IAmmo;
import velrondevs.tacz.guns.api.item.IAmmoBox;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** Counts and removes the loose ammo and the ammo boxes stored in an item handler. */
public final class AmmoHandlers {
    private AmmoHandlers() {
    }

    public static int count(IItemHandlerModifiable handler, ItemStack gun) {
        long total = 0;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.getItem() instanceof IAmmo ammo && ammo.isAmmoOfGun(gun, stack)) {
                total += stack.getCount();
            } else if (stack.getItem() instanceof IAmmoBox box && box.isAmmoBoxOfGun(gun, stack)) {
                total += Math.max(box.getAmmoCount(stack), 0);
            }
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    public static int extract(IItemHandlerModifiable handler, ItemStack gun, int amount) {
        int remaining = amount;
        for (int i = 0; i < handler.getSlots() && remaining > 0; i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.getItem() instanceof IAmmo ammo && ammo.isAmmoOfGun(gun, stack)) {
                // Upgraded storages hold more than one stack per slot.
                int taken;
                do {
                    taken = handler.extractItem(i, remaining, false).getCount();
                    remaining -= taken;
                } while (taken > 0 && remaining > 0);
            } else if (stack.getItem() instanceof IAmmoBox box && box.isAmmoBoxOfGun(gun, stack)) {
                // Work on a copy so the handler notices the change and saves it.
                ItemStack copy = stack.copy();
                int stored = box.getAmmoCount(copy);
                int taken = Math.max(Math.min(stored, remaining), 0);
                if (taken == 0) {
                    continue;
                }
                if (!box.isAllTypeCreative(copy) && !box.isCreative(copy)) {
                    box.setAmmoCount(copy, stored - taken);
                    if (stored - taken <= 0) {
                        box.setAmmoId(copy, DefaultAssets.EMPTY_AMMO_ID);
                    }
                    handler.setStackInSlot(i, copy);
                }
                remaining -= taken;
            }
        }
        return amount - remaining;
    }
}
