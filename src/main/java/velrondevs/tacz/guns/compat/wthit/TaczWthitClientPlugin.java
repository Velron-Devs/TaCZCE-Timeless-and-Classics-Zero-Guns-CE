package velrondevs.tacz.guns.compat.wthit;

import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IWailaClientPlugin;
import velrondevs.tacz.guns.block.AbstractGunSmithTableBlock;
import velrondevs.tacz.guns.block.AmmoStorageBlock;
import velrondevs.tacz.guns.block.GunDisplayCaseBlock;
import velrondevs.tacz.guns.block.GunPegboardBlock;
import velrondevs.tacz.guns.block.StatueBlock;
import velrondevs.tacz.guns.block.TargetBlock;
import velrondevs.tacz.guns.entity.TargetMinecart;

public class TaczWthitClientPlugin implements IWailaClientPlugin {
    @Override
    public void register(IClientRegistrar registrar) {
        registrar.head(WthitTableName.INSTANCE, AbstractGunSmithTableBlock.class);
        registrar.body(WthitBlockProvider.GUN_SMITH_TABLE, AbstractGunSmithTableBlock.class);
        registrar.body(WthitBlockProvider.NETWORK_STATUS, AbstractGunSmithTableBlock.class);
        registrar.body(WthitBlockProvider.AMMO_STORAGE, AmmoStorageBlock.class);
        registrar.body(WthitBlockProvider.GUN_PEGBOARD, GunPegboardBlock.class);
        registrar.body(WthitBlockProvider.GUN_DISPLAY_CASE, GunDisplayCaseBlock.class);
        registrar.body(WthitBlockProvider.STATUE, StatueBlock.class);
        registrar.body(WthitBlockProvider.TARGET, TargetBlock.class);
        registrar.body(WthitMinecartProvider.INSTANCE, TargetMinecart.class);
    }
}
