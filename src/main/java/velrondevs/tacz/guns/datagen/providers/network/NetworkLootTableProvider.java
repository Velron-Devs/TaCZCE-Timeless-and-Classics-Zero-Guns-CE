package velrondevs.tacz.guns.datagen.providers.network;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import velrondevs.tacz.guns.GunMod;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Block drops of one storage mod's tables, behind a mod loaded condition. */
public abstract class NetworkLootTableProvider implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private final String modId;
    private final String prefix;

    protected NetworkLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                       String modId, String prefix) {
        this.output = output;
        this.registries = registries;
        this.modId = modId;
        this.prefix = prefix;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return registries.thenCompose(provider -> {
            List<CompletableFuture<?>> files = new ArrayList<>();
            files.add(save(cache, provider, "gun_smith_table", BlockStateProperties.BED_PART, BedPart.FOOT));
            files.add(save(cache, provider, "ammo_workbench", null, null));
            files.add(save(cache, provider, "attachment_workbench",
                    BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
            return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
        });
    }

    /** Multi block tables only drop from the part given by the property. */
    private <T extends Comparable<T> & StringRepresentable> CompletableFuture<?> save(
            CachedOutput cache, HolderLookup.Provider provider, String name, Property<T> property, T value) {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, prefix + "_" + name));
        LootPoolSingletonContainer.Builder<?> drop = LootItem.lootTableItem(block);
        if (property != null) {
            drop.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                    .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(property, value)));
        }
        LootTable table = LootTable.lootTable()
                .withPool(LootPool.lootPool().add(drop).when(ExplosionCondition.survivesExplosion()))
                .setParamSet(LootContextParamSets.BLOCK)
                .build();
        JsonObject json = LootTable.DIRECT_CODEC
                .encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), table)
                .getOrThrow().getAsJsonObject();
        ICondition.writeConditions(provider, json, new ModLoadedCondition(modId));
        return DataProvider.saveStable(cache, json, output.createRegistryElementsPathProvider(Registries.LOOT_TABLE)
                .json(block.getLootTable().location()));
    }

    @Override
    public String getName() {
        return "Network Loot Tables: " + modId;
    }
}
