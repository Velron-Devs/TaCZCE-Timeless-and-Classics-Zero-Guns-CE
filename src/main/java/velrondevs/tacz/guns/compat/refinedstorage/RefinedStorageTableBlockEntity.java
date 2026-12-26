package velrondevs.tacz.guns.compat.refinedstorage;

import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.security.SecurityHelper;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.security.BuiltinPermission;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import velrondevs.tacz.guns.compat.network.NetworkConfig;
import velrondevs.tacz.guns.compat.network.NetworkTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class RefinedStorageTableBlockEntity extends NetworkTableBlockEntity {
    private final SimpleNetworkNode node = new SimpleNetworkNode(0);
    private final NetworkNodeContainerProvider provider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();

    public RefinedStorageTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        provider.addContainer(RefinedStorageApi.INSTANCE.createNetworkNodeContainer(this, node).build());
    }

    NetworkNodeContainerProvider containerProvider() {
        return provider;
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        if (level != null && !level.isClientSide) {
            provider.initialize(level, () -> {
            });
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            provider.remove(level);
        }
    }

    @Override
    public void serverTick() {
        // Only the root part pays for the connection.
        node.setEnergyUsage(isRootPart() ? NetworkConfig.RS_TABLE_ENERGY_USAGE.get() : 0);
        Network network = node.getNetwork();
        boolean active = network != null && (!RefinedStorageApi.INSTANCE.isEnergyRequired()
                || network.getComponent(EnergyNetworkComponent.class).getStored() >= node.getEnergyUsage());
        if (node.isActive() != active) {
            node.setActive(active);
        }
        node.doWork();
    }

    @Override
    public boolean hasAccess(ServerPlayer player) {
        Network network = node.getNetwork();
        return network == null || SecurityHelper.isAllowed(player, BuiltinPermission.OPEN, network);
    }

    @Override
    public Status status(ServerPlayer player) {
        if (node.getNetwork() == null) {
            return Status.OFFLINE;
        }
        if (!hasAccess(player)) {
            return Status.NO_ACCESS;
        }
        return node.isActive() ? Status.ONLINE : Status.NO_POWER;
    }

    @Nullable
    @Override
    public MaterialNetwork openNetwork(ServerPlayer player) {
        Network network = node.getNetwork();
        return network == null || !node.isActive() || !hasAccess(player) ? null
                : new RefinedStorageNetwork(network, player, 0);
    }
}
