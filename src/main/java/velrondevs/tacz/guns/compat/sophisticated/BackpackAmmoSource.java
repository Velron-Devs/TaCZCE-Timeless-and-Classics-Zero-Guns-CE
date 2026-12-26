package velrondevs.tacz.guns.compat.sophisticated;

import net.minecraft.server.level.ServerPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Backpacks carried or worn by the player that have the gun link upgrade. */
final class BackpackAmmoSource extends StorageAmmoSourceBase {
    @Override
    protected Collection<IStorageWrapper> linkedStorages(ServerPlayer player) {
        Map<UUID, IStorageWrapper> storages = new LinkedHashMap<>();
        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, handlerName, identifier, slot) -> {
            // A backpack that was never opened has no id yet and holds nothing.
            UUID id = backpack.get(ModCoreDataComponents.STORAGE_UUID.get());
            if (id != null && !storages.containsKey(id)) {
                IStorageWrapper wrapper = BackpackWrapper.fromStack(backpack);
                if (GunLinkUpgradeItem.isLinked(wrapper)) {
                    storages.put(id, wrapper);
                }
            }
            return false;
        });
        return storages.values();
    }
}
