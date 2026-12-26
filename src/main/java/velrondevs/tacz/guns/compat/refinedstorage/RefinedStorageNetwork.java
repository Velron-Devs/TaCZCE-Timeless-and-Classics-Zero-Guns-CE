package velrondevs.tacz.guns.compat.refinedstorage;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.security.SecurityHelper;
import com.refinedmods.refinedstorage.common.api.storage.PlayerActor;
import com.refinedmods.refinedstorage.common.security.BuiltinPermission;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.ObjLongConsumer;
import java.util.function.Predicate;

/** A Refined Storage network seen by one player, respecting its security permissions. */
record RefinedStorageNetwork(Network network, ServerPlayer player, long energyPerItem) implements MaterialNetwork {
    @Override
    public void forEachStored(Predicate<Item> filter, ObjLongConsumer<ItemStack> consumer) {
        if (!SecurityHelper.isAllowed(player, BuiltinPermission.EXTRACT, network)) {
            return;
        }
        for (ResourceAmount stored : network.getComponent(StorageNetworkComponent.class).getAll()) {
            if (stored.resource() instanceof ItemResource item && filter.test(item.item())) {
                consumer.accept(item.toItemStack(), stored.amount());
            }
        }
    }

    @Override
    public long extract(ItemStack variant, long amount) {
        if (amount <= 0 || !SecurityHelper.isAllowed(player, BuiltinPermission.EXTRACT, network)) {
            return 0;
        }
        long extracted = network.getComponent(StorageNetworkComponent.class).extract(
                ItemResource.ofItemStack(variant), amount, Action.EXECUTE, new PlayerActor(player));
        if (extracted > 0 && energyPerItem > 0) {
            network.getComponent(EnergyNetworkComponent.class).extract(extracted * energyPerItem);
        }
        return extracted;
    }

    @Override
    public long insert(ItemStack variant, long amount) {
        if (amount <= 0 || !SecurityHelper.isAllowed(player, BuiltinPermission.INSERT, network)) {
            return 0;
        }
        return network.getComponent(StorageNetworkComponent.class).insert(
                ItemResource.ofItemStack(variant), amount, Action.EXECUTE, new PlayerActor(player));
    }
}
