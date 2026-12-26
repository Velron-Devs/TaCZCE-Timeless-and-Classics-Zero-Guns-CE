package velrondevs.tacz.guns.compat.ae2;

import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.storage.StorageHelper;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.ObjLongConsumer;
import java.util.function.Predicate;

/** An ME grid seen by one player. Transfers cost network power like a terminal. */
record Ae2Network(IGrid grid, IActionSource source) implements MaterialNetwork {
    @Override
    public void forEachStored(Predicate<Item> filter, ObjLongConsumer<ItemStack> consumer) {
        for (Object2LongMap.Entry<AEKey> entry : grid.getStorageService().getCachedInventory()) {
            if (entry.getKey() instanceof AEItemKey key && filter.test(key.getItem())) {
                consumer.accept(key.getReadOnlyStack(), entry.getLongValue());
            }
        }
    }

    @Override
    public long extract(ItemStack variant, long amount) {
        AEItemKey key = AEItemKey.of(variant);
        return key == null || amount <= 0 ? 0 : StorageHelper.poweredExtraction(
                grid.getEnergyService(), grid.getStorageService().getInventory(), key, amount, source);
    }

    @Override
    public long insert(ItemStack variant, long amount) {
        AEItemKey key = AEItemKey.of(variant);
        return key == null || amount <= 0 ? 0 : StorageHelper.poweredInsert(
                grid.getEnergyService(), grid.getStorageService().getInventory(), key, amount, source);
    }
}
