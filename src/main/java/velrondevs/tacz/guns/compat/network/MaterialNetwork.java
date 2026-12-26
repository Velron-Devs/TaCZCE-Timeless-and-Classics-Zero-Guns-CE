package velrondevs.tacz.guns.compat.network;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.ObjLongConsumer;
import java.util.function.Predicate;

/**
 * The item storage of a connected network (ME network, Refined Storage network, ...),
 * already bound to the player that is using it. Server side only.
 */
public interface MaterialNetwork {
    /** Visits the stored item variants. The stack given to the consumer must not be modified. */
    void forEachStored(Predicate<Item> filter, ObjLongConsumer<ItemStack> consumer);

    /** Takes items out of the network and returns how many were really taken. */
    long extract(ItemStack variant, long amount);

    /** Puts items back into the network and returns how many were accepted. */
    long insert(ItemStack variant, long amount);
}
