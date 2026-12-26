package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.block.AbstractGunSmithTableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Behaviour shared by the three network table shapes. */
public interface NetworkTableBlock {
    /** The gun pack workbench this table acts as. */
    ResourceLocation tableId();

    static InteractionResult open(AbstractGunSmithTableBlock block, BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(block.getRootPos(pos, state)) instanceof NetworkTableBlockEntity table
                && player instanceof ServerPlayer serverPlayer) {
            if (!table.hasAccess(serverPlayer)) {
                serverPlayer.displayClientMessage(Component.translatable("message.tacz.network.no_permission"), true);
            } else {
                serverPlayer.openMenu(table, buf -> {
                    buf.writeResourceLocation(table.getId());
                    buf.writeBoolean(true);
                });
            }
        }
        return InteractionResult.CONSUME;
    }

    static void placedBy(Level level, BlockPos pos, LivingEntity placer) {
        if (!level.isClientSide && placer instanceof Player player) {
            // Multi block tables: the second part is above or beside the placed one.
            for (BlockPos part : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 1, 1))) {
                if (level.getBlockState(part).is(level.getBlockState(pos).getBlock())
                        && level.getBlockEntity(part) instanceof NetworkTableBlockEntity table) {
                    table.setOwner(player);
                }
            }
        }
    }

    static <T extends BlockEntity> BlockEntityTicker<T> ticker(Level level) {
        if (level.isClientSide) {
            return null;
        }
        return (tickLevel, pos, state, blockEntity) -> {
            if (blockEntity instanceof NetworkTableBlockEntity table) {
                table.serverTick();
            }
        };
    }
}
