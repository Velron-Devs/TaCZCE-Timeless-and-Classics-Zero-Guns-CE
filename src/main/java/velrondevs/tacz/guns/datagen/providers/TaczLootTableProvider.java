package velrondevs.tacz.guns.datagen.providers;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import velrondevs.tacz.guns.init.ModBlocks;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.CopyCustomDataFunction;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Block drops. It encodes the tables itself because the vanilla loot table provider also adds a
 * random sequence to each one.
 */
public class TaczLootTableProvider implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public TaczLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return registries.thenCompose(provider -> {
            List<CompletableFuture<?>> files = new ArrayList<>();
            Consumer<Entry> save = entry -> files.add(save(cache, provider, entry));

            for (Block block : List.of(ModBlocks.GUN_PEGBOARD.get(), ModBlocks.GLOW_GUN_PEGBOARD.get(),
                    ModBlocks.GUN_DISPLAY_CASE.get())) {
                save.accept(new Entry(block, pool(LootItem.lootTableItem(block))));
            }

            Block smithTable = ModBlocks.GUN_SMITH_TABLE.get();
            save.accept(new Entry(smithTable, pool(part(smithTable, BlockStateProperties.BED_PART, BedPart.FOOT))));
            Block statue = ModBlocks.STATUE.get();
            save.accept(new Entry(statue, pool(part(statue, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER))));
            Block target = ModBlocks.TARGET.get();
            save.accept(new Entry(target, pool(part(target, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                    .apply(CopyNameFunction.copyName(CopyNameFunction.NameSource.BLOCK_ENTITY)))));

            Block workbenchA = ModBlocks.WORKBENCH_111.get();
            save.accept(new Entry(workbenchA, workbenchPool(LootItem.lootTableItem(workbenchA)
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(workbenchA)))));
            Block workbenchB = ModBlocks.WORKBENCH_211.get();
            save.accept(new Entry(workbenchB, workbenchPool(part(workbenchB, BlockStateProperties.BED_PART, BedPart.FOOT))));
            Block workbenchC = ModBlocks.WORKBENCH_121.get();
            save.accept(new Entry(workbenchC, workbenchPool(part(workbenchC,
                    BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER))));

            return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
        });
    }

    private record Entry(Block block, LootPool.Builder pool) {
    }

    private static LootPool.Builder pool(LootPoolSingletonContainer.Builder<?> drop) {
        return LootPool.lootPool().add(drop).when(ExplosionCondition.survivesExplosion());
    }

    /** Gun pack workbenches keep the id that tells which one they are. */
    private static LootPool.Builder workbenchPool(LootPoolSingletonContainer.Builder<?> drop) {
        return pool(drop).apply(CopyCustomDataFunction.copyData(ContextNbtProvider.BLOCK_ENTITY)
                .copy("BlockId", "BlockId"));
    }

    /** Multi block tables only drop from the part given by the property. */
    private static <T extends Comparable<T> & StringRepresentable> LootPoolSingletonContainer.Builder<?> part(
            Block block, Property<T> property, T value) {
        return LootItem.lootTableItem(block).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(property, value)));
    }

    private CompletableFuture<?> save(CachedOutput cache, HolderLookup.Provider provider, Entry entry) {
        LootTable table = LootTable.lootTable()
                .withPool(entry.pool())
                .setParamSet(LootContextParamSets.BLOCK)
                .build();
        JsonElement json = LootTable.DIRECT_CODEC
                .encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), table)
                .getOrThrow();
        return DataProvider.saveStable(cache, json, output.createRegistryElementsPathProvider(Registries.LOOT_TABLE)
                .json(entry.block().getLootTable().location()));
    }

    @Override
    public String getName() {
        return "TACZ block loot tables";
    }
}
