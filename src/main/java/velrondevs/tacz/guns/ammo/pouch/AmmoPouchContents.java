package velrondevs.tacz.guns.ammo.pouch;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/** The ammo of a pouch, stored in the vanilla container component of its stack. */
public final class AmmoPouchContents {
    public static final int SIZE = 18;

    private AmmoPouchContents() {
    }

    public static NonNullList<ItemStack> read(ItemStack pouch) {
        NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        pouch.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items;
    }

    public static void write(ItemStack pouch, List<ItemStack> items) {
        pouch.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    /** A detached copy of the contents; call {@link #save} after changing it. */
    public static ItemStackHandler handler(ItemStack pouch) {
        return new ItemStackHandler(read(pouch));
    }

    public static void save(ItemStack pouch, ItemStackHandler handler) {
        NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) {
            items.set(i, handler.getStackInSlot(i));
        }
        write(pouch, items);
    }
}
