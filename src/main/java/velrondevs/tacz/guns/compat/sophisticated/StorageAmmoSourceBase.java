package velrondevs.tacz.guns.compat.sophisticated;

import velrondevs.tacz.guns.ammo.external.AmmoHandlers;
import velrondevs.tacz.guns.ammo.external.ExternalAmmoSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;

import java.util.Collection;

/** Common part of the backpack and the placed storage sources. */
abstract class StorageAmmoSourceBase implements ExternalAmmoSource {
    /** Distinct storages with the gun link upgrade that this player can use now. */
    protected abstract Collection<IStorageWrapper> linkedStorages(ServerPlayer player);

    @Override
    public int count(ServerPlayer player, ItemStack gun) {
        long total = 0;
        for (IStorageWrapper storage : linkedStorages(player)) {
            total += AmmoHandlers.count(storage.getInventoryHandler(), gun);
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    @Override
    public int extract(ServerPlayer player, ItemStack gun, int amount) {
        int extracted = 0;
        for (IStorageWrapper storage : linkedStorages(player)) {
            if (extracted >= amount) {
                break;
            }
            extracted += AmmoHandlers.extract(storage.getInventoryHandler(), gun, amount - extracted);
        }
        return extracted;
    }
}
