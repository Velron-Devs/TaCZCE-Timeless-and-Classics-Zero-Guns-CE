package velrondevs.tacz.guns.compat.wthit;

import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import mcp.mobius.waila.api.data.ItemData;
import velrondevs.tacz.guns.block.entity.AmmoStorageBlockEntity;
import velrondevs.tacz.guns.compat.network.NetworkTableBlockEntity;
import velrondevs.tacz.guns.compat.tooltip.OverlayIds;
import velrondevs.tacz.guns.compat.tooltip.OverlayServerData;
import velrondevs.tacz.guns.entity.EntityKineticBullet;

import java.util.List;

/** Optional WTHIT support, listed in wthit_plugins.json so it is never loaded without WTHIT. */
public class TaczWthitCommonPlugin implements IWailaCommonPlugin {
    @Override
    public void register(ICommonRegistrar registrar) {
        List.of(OverlayIds.GUN_SMITH_TABLE, OverlayIds.NETWORK_STATUS, OverlayIds.AMMO_STORAGE, OverlayIds.GUN_PEGBOARD,
                        OverlayIds.GUN_DISPLAY_CASE, OverlayIds.STATUE, OverlayIds.TARGET, OverlayIds.TARGET_MINECART)
                .forEach(id -> registrar.featureConfig(id, true));

        registrar.<NetworkTableBlockEntity, NetworkTableBlockEntity>blockData((data, accessor, config) -> {
            if (config.getBoolean(OverlayIds.NETWORK_STATUS)) {
                NetworkTableBlockEntity table = accessor.getTarget();
                OverlayServerData.networkStatus(data.raw(), accessor.getLevel(), table.getBlockPos(), table.getBlockState(),
                        accessor.getPlayer());
            }
        }, NetworkTableBlockEntity.class);

        // Priority 0: the generic item list has to be blocked before it is collected
        registrar.<AmmoStorageBlockEntity, AmmoStorageBlockEntity>blockData((data, accessor, config) -> {
            if (config.getBoolean(OverlayIds.AMMO_STORAGE)) {
                data.blockAll(ItemData.TYPE);
                OverlayServerData.ammoStorage(data.raw(), accessor.getTarget(), accessor.getLevel().registryAccess());
            }
        }, AmmoStorageBlockEntity.class, 0);

        registrar.blacklist(EntityKineticBullet.TYPE);
    }
}
