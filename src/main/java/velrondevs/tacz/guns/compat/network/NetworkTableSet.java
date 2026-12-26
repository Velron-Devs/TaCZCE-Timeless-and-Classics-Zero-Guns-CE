package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/** The gun smith table, ammo workbench and attachment workbench of one storage mod. */
public final class NetworkTableSet<T extends NetworkTableBlockEntity> {
    @FunctionalInterface
    public interface Factory<T> {
        T create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    private final List<DeferredBlock<Block>> blocks = new ArrayList<>();
    private final List<DeferredItem<Item>> items = new ArrayList<>();
    private DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> blockEntity;

    public NetworkTableSet(DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister,
                           DeferredRegister<BlockEntityType<?>> typeRegister, String prefix, Factory<T> factory) {
        BiFunction<BlockPos, BlockState, BlockEntity> create = (pos, state) -> factory.create(blockEntity.get(), pos, state);
        add(blockRegister, itemRegister, prefix + "_gun_smith_table", "gun_smith_table",
                id -> new NetworkTableBlockB(id, create));
        add(blockRegister, itemRegister, prefix + "_ammo_workbench", "ammo_workbench",
                id -> new NetworkTableBlockA(id, create));
        add(blockRegister, itemRegister, prefix + "_attachment_workbench", "attachment_workbench",
                id -> new NetworkTableBlockC(id, create));
        this.blockEntity = typeRegister.register(prefix + "_gun_smith_table",
                () -> BlockEntityType.Builder.<T>of((pos, state) -> factory.create(blockEntity.get(), pos, state),
                        blocks.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    }

    private void add(DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister, String name, String table,
                     java.util.function.Function<ResourceLocation, Block> constructor) {
        ResourceLocation tableId = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, table);
        DeferredBlock<Block> block = blockRegister.register(name, () -> constructor.apply(tableId));
        blocks.add(block);
        items.add(itemRegister.register(name, () -> new NetworkTableItem(block.get(), tableId)));
    }

    public BlockEntityType<T> blockEntityType() {
        return blockEntity.get();
    }

    public List<DeferredItem<Item>> items() {
        return items;
    }
}
