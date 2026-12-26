package velrondevs.tacz.guns.compat.ae2;

import appeng.api.ids.AEComponents;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.blockentity.networking.WirelessAccessPointBlockEntity;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import velrondevs.tacz.guns.compat.network.WirelessAmmoBoxItem;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Linked in a wireless access point; works within range of any access point of that network. */
public class Ae2WirelessAmmoBoxItem extends WirelessAmmoBoxItem {
    @Override
    protected boolean isLinked(ItemStack box) {
        return box.has(AEComponents.WIRELESS_LINK_TARGET);
    }

    @Nullable
    @Override
    protected MaterialNetwork connect(ServerPlayer player, ItemStack box) {
        GlobalPos link = box.get(AEComponents.WIRELESS_LINK_TARGET);
        if (link == null) {
            return null;
        }
        ServerLevel level = player.server.getLevel(link.dimension());
        if (level == null || !level.isLoaded(link.pos())
                || !(level.getBlockEntity(link.pos()) instanceof IWirelessAccessPoint linked)) {
            return null;
        }
        IGrid grid = linked.getGrid();
        if (grid == null || !grid.getEnergyService().isNetworkPowered()) {
            return null;
        }
        Vec3 position = player.position();
        for (WirelessAccessPointBlockEntity accessPoint : grid.getMachines(WirelessAccessPointBlockEntity.class)) {
            var location = accessPoint.getLocation();
            double range = accessPoint.getRange();
            if (accessPoint.isActive() && location.getLevel() == player.level()
                    && Vec3.atCenterOf(location.getPos()).distanceToSqr(position) <= range * range) {
                return new Ae2Network(grid, IActionSource.ofPlayer(player, accessPoint));
            }
        }
        return null;
    }
}
