package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.block.AbstractGunSmithTableBlock;
import velrondevs.tacz.guns.block.entity.GunSmithTableBlockEntity;
import velrondevs.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A gun smith table that is also a device of a storage network. */
public abstract class NetworkTableBlockEntity extends GunSmithTableBlockEntity {
    protected NetworkTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The part of a multi block table that owns the menu and pays for the connection. */
    protected boolean isRootPart() {
        return getBlockState().getBlock() instanceof AbstractGunSmithTableBlock block && block.isRoot(getBlockState());
    }

    @Nullable
    @Override
    public ResourceLocation getId() {
        return getBlockState().getBlock() instanceof NetworkTableBlock table ? table.tableId() : super.getId();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        GunSmithTableMenu menu = new GunSmithTableMenu(id, inventory, getId());
        menu.setNetworkSession(NetworkTableSession.server(this));
        return menu;
    }

    public boolean isUsableBy(ServerPlayer player) {
        return !isRemoved() && level == player.level() && level.getBlockEntity(worldPosition) == this
                && player.canInteractWithBlock(worldPosition, 4.0) && hasAccess(player);
    }

    /** Network security check. */
    public boolean hasAccess(ServerPlayer player) {
        return true;
    }

    /** The network as usable by this player, or null when the table is offline or access is denied. */
    @Nullable
    public abstract MaterialNetwork openNetwork(ServerPlayer player);

    /** Connection state shown by overlays. */
    public enum Status {
        ONLINE, OFFLINE, NO_POWER, NO_CHANNEL, NO_ACCESS
    }

    public Status status(ServerPlayer player) {
        if (!hasAccess(player)) {
            return Status.NO_ACCESS;
        }
        return openNetwork(player) != null ? Status.ONLINE : Status.OFFLINE;
    }

    public void setOwner(Player player) {
    }

    public void serverTick() {
    }
}
