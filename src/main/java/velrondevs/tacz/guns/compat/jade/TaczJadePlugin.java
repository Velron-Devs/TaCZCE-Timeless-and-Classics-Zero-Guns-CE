package velrondevs.tacz.guns.compat.jade;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import velrondevs.tacz.guns.block.AbstractGunSmithTableBlock;
import velrondevs.tacz.guns.block.AmmoStorageBlock;
import velrondevs.tacz.guns.block.GunDisplayCaseBlock;
import velrondevs.tacz.guns.block.GunPegboardBlock;
import velrondevs.tacz.guns.block.StatueBlock;
import velrondevs.tacz.guns.block.TargetBlock;
import velrondevs.tacz.guns.block.entity.AmmoStorageBlockEntity;
import velrondevs.tacz.guns.compat.network.NetworkTableBlockEntity;
import velrondevs.tacz.guns.entity.EntityKineticBullet;
import velrondevs.tacz.guns.entity.TargetMinecart;
import velrondevs.tacz.guns.init.ModBlocks;

/** Optional Jade support. Jade finds this class by its annotation, so it is never loaded without Jade. */
@WailaPlugin
public class TaczJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(JadeServerData.NETWORK_STATUS, NetworkTableBlockEntity.class);
        registration.registerBlockDataProvider(JadeServerData.AMMO_STORAGE, AmmoStorageBlockEntity.class);
        registration.registerItemStorage(JadeServerData.HiddenItemStorage.INSTANCE, AmmoStorageBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // The network tables keep their own block name, the others are named after their content pack entry
        registration.usePickedResult(ModBlocks.GUN_SMITH_TABLE.get());
        registration.usePickedResult(ModBlocks.WORKBENCH_111.get());
        registration.usePickedResult(ModBlocks.WORKBENCH_121.get());
        registration.usePickedResult(ModBlocks.WORKBENCH_211.get());
        registration.registerBlockComponent(JadeBlockProvider.GUN_SMITH_TABLE, AbstractGunSmithTableBlock.class);
        registration.registerBlockComponent(JadeBlockProvider.NETWORK_STATUS, AbstractGunSmithTableBlock.class);
        registration.registerBlockComponent(JadeBlockProvider.AMMO_STORAGE, AmmoStorageBlock.class);
        registration.registerBlockComponent(JadeBlockProvider.GUN_PEGBOARD, GunPegboardBlock.class);
        registration.registerBlockComponent(JadeBlockProvider.GUN_DISPLAY_CASE, GunDisplayCaseBlock.class);
        registration.registerBlockComponent(JadeBlockProvider.STATUE, StatueBlock.class);
        registration.registerBlockComponent(JadeBlockProvider.TARGET, TargetBlock.class);
        registration.registerEntityComponent(JadeMinecartProvider.INSTANCE, TargetMinecart.class);
        registration.hideTarget(EntityKineticBullet.TYPE);
    }
}
