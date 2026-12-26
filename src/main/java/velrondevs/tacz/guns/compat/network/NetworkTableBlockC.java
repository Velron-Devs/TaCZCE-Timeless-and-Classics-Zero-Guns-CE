package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.block.GunSmithTableBlockC;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

public class NetworkTableBlockC extends GunSmithTableBlockC implements NetworkTableBlock {
    private final ResourceLocation tableId;
    private final BiFunction<BlockPos, BlockState, BlockEntity> factory;

    public NetworkTableBlockC(ResourceLocation tableId, BiFunction<BlockPos, BlockState, BlockEntity> factory) {
        this.tableId = tableId;
        this.factory = factory;
    }

    @Override
    public ResourceLocation tableId() {
        return tableId;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return NetworkTableBlock.open(this, state, level, pos, player);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        NetworkTableBlock.placedBy(level, pos, placer);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return NetworkTableBlock.ticker(level);
    }
}
