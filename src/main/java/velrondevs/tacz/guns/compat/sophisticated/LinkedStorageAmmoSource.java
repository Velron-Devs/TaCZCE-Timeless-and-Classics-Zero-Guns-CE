package velrondevs.tacz.guns.compat.sophisticated;

import velrondevs.tacz.guns.ammo.AmmoSupport;
import velrondevs.tacz.guns.ammo.pouch.AmmoPouches;
import velrondevs.tacz.guns.config.AmmoLinkConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockEntity;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Placed Sophisticated Storage containers: the worn pouch is linked to one of them and draws from it
 * while the player stays in range and in the same dimension.
 */
final class LinkedStorageAmmoSource extends StorageAmmoSourceBase {
    @Override
    protected Collection<IStorageWrapper> linkedStorages(ServerPlayer player) {
        // A set, because two pouches may point at the same storage or double chest.
        Set<IStorageWrapper> storages = new LinkedHashSet<>();
        for (SlotResult pouch : AmmoPouches.equipped(player)) {
            GlobalPos link = pouch.stack().get(AmmoSupport.LINKED_STORAGE);
            if (link == null || !link.dimension().equals(player.level().dimension())) {
                continue;
            }
            BlockPos pos = link.pos();
            // Never load chunks for this.
            if (!inRange(player, pos) || !player.serverLevel().isLoaded(pos) || !player.serverLevel().mayInteract(player, pos)) {
                continue;
            }
            IStorageWrapper wrapper = wrapperOf(player.serverLevel().getBlockEntity(pos));
            if (wrapper != null && GunLinkUpgradeItem.isLinked(wrapper)) {
                storages.add(wrapper);
            }
        }
        return storages;
    }

    static InteractionResult tryLink(ItemStack pouch, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        IStorageWrapper wrapper = wrapperOf(context.getLevel().getBlockEntity(pos));
        if (wrapper == null) {
            return InteractionResult.PASS;
        }
        // The server decides; the client may not know the upgrades of the storage.
        if (!context.getLevel().isClientSide()) {
            if (!context.getLevel().mayInteract(player, pos) || !GunLinkUpgradeItem.isLinked(wrapper)) {
                player.displayClientMessage(Component.translatable("message.tacz.ammo_pouch.no_upgrade"), true);
            } else {
                pouch.set(AmmoSupport.LINKED_STORAGE, GlobalPos.of(context.getLevel().dimension(), pos.immutable()));
                player.displayClientMessage(Component.translatable("message.tacz.ammo_pouch.linked",
                        AmmoLinkConfig.LINKED_STORAGE_RANGE.get()), true);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }

    private static boolean inRange(ServerPlayer player, BlockPos pos) {
        double range = AmmoLinkConfig.LINKED_STORAGE_RANGE.get();
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= range * range;
    }

    private static IStorageWrapper wrapperOf(BlockEntity blockEntity) {
        if (blockEntity instanceof ChestBlockEntity chest) {
            return chest.getMainStorageWrapper();
        }
        return blockEntity instanceof StorageBlockEntity storage ? storage.getStorageWrapper() : null;
    }
}
