package velrondevs.tacz.guns.compat.refinedstorage;

import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.security.SecurityHelper;
import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReferenceFactory;
import com.refinedmods.refinedstorage.common.security.BuiltinPermission;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import velrondevs.tacz.guns.compat.network.NetworkConfig;
import velrondevs.tacz.guns.compat.network.WirelessAmmoBoxItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Bound by using it on a network block, like a wireless grid; works within range of the
 * network's wireless transmitters.
 */
public class RefinedStorageWirelessAmmoBoxItem extends WirelessAmmoBoxItem {
    @Override
    public InteractionResult useOn(UseOnContext context) {
        return RefinedStorageApi.INSTANCE.getNetworkItemHelper().bind(context);
    }

    @Override
    protected boolean isLinked(ItemStack box) {
        return RefinedStorageApi.INSTANCE.getNetworkItemHelper().isBound(box);
    }

    @Nullable
    @Override
    protected MaterialNetwork connect(ServerPlayer player, ItemStack box) {
        if (!isLinked(box)) {
            return null;
        }
        Network network = RefinedStorageApi.INSTANCE.getNetworkItemHelper()
                .createContext(box, player, new CarriedSlot(box))
                .resolveNetwork()
                .orElse(null);
        if (network == null || !SecurityHelper.isAllowed(player, BuiltinPermission.EXTRACT, network)
                || RefinedStorageApi.INSTANCE.isEnergyRequired()
                && network.getComponent(EnergyNetworkComponent.class).getStored() <= 0) {
            return null;
        }
        return new RefinedStorageNetwork(network, player, NetworkConfig.RS_WIRELESS_ENERGY_PER_ROUND.get());
    }

    /** The box itself, wherever it is carried. Only used server side, never sent to a client. */
    private record CarriedSlot(ItemStack box) implements SlotReference {
        @Override
        public boolean isDisabledSlot(int slot) {
            return false;
        }

        @Override
        public Optional<ItemStack> resolve(Player player) {
            return Optional.of(box);
        }

        @Override
        public SlotReferenceFactory getFactory() {
            throw new UnsupportedOperationException("The wireless ammo box opens no menu");
        }
    }
}
