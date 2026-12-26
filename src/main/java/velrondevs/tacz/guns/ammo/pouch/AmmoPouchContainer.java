package velrondevs.tacz.guns.ammo.pouch;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.function.BooleanSupplier;

/**
 * Server view of an open pouch. It reads the stack again whenever something else (a reload)
 * replaced the contents, so the screen never writes old ammo back.
 */
public final class AmmoPouchContainer implements Container {
    private final ItemStack pouch;
    private final BooleanSupplier stillThere;
    private NonNullList<ItemStack> items;
    private ItemContainerContents loaded;

    public AmmoPouchContainer(ItemStack pouch, BooleanSupplier stillThere) {
        this.pouch = pouch;
        this.stillThere = stillThere;
        reload();
    }

    private void reload() {
        loaded = pouch.get(DataComponents.CONTAINER);
        items = AmmoPouchContents.read(pouch);
    }

    private NonNullList<ItemStack> items() {
        if (loaded != pouch.get(DataComponents.CONTAINER)) {
            reload();
        }
        return items;
    }

    @Override
    public int getContainerSize() {
        return AmmoPouchContents.SIZE;
    }

    @Override
    public boolean isEmpty() {
        return items().stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items().get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items(), slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = ContainerHelper.takeItem(items(), slot);
        setChanged();
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items().set(slot, stack);
        setChanged();
    }

    @Override
    public void setChanged() {
        AmmoPouchContents.write(pouch, items);
        loaded = pouch.get(DataComponents.CONTAINER);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillThere.getAsBoolean();
    }

    @Override
    public void clearContent() {
        items().clear();
        setChanged();
    }
}
