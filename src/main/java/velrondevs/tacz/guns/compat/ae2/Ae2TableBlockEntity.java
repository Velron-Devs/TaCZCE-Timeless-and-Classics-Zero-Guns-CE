package velrondevs.tacz.guns.compat.ae2;

import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.util.AECableType;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import velrondevs.tacz.guns.compat.network.NetworkConfig;
import velrondevs.tacz.guns.compat.network.NetworkTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class Ae2TableBlockEntity extends NetworkTableBlockEntity implements IInWorldGridNodeHost, IActionHost {
    private static final IGridNodeListener<Ae2TableBlockEntity> LISTENER = (owner, node) -> owner.setChanged();

    private final IManagedGridNode node = GridHelper.createManagedNode(this, LISTENER)
            .setInWorldNode(true)
            .setTagName("ae_node");

    public Ae2TableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        node.setVisualRepresentation(state.getBlock());
        // Only the root part takes a channel and power; the other part just lets cables reach it.
        if (isRootPart()) {
            node.setFlags(GridFlags.REQUIRE_CHANNEL);
        }
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, Ae2TableBlockEntity::createNode);
    }

    private void createNode() {
        if (!node.isReady()) {
            node.setIdlePowerUsage(isRootPart() ? NetworkConfig.AE2_TABLE_IDLE_POWER.get() : 0);
            node.create(level, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        node.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        node.destroy();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        node.loadFromNBT(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        node.saveToNBT(tag);
    }

    @Override
    public void setOwner(Player player) {
        node.setOwningPlayer(player);
        setChanged();
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction direction) {
        return node.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction direction) {
        return AECableType.SMART;
    }

    @Nullable
    @Override
    public IGridNode getActionableNode() {
        return node.getNode();
    }

    @Override
    public Status status(ServerPlayer player) {
        IGridNode gridNode = node.getNode();
        if (gridNode == null) {
            return Status.OFFLINE;
        }
        if (!gridNode.isPowered()) {
            return Status.NO_POWER;
        }
        if (!gridNode.meetsChannelRequirements()) {
            return Status.NO_CHANNEL;
        }
        return gridNode.isActive() ? Status.ONLINE : Status.OFFLINE;
    }

    @Nullable
    @Override
    public MaterialNetwork openNetwork(ServerPlayer player) {
        IGrid grid = node.isActive() ? node.getGrid() : null;
        return grid == null ? null : new Ae2Network(grid, IActionSource.ofPlayer(player, this));
    }
}
