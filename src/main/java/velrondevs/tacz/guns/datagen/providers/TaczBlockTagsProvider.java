package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.init.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TaczBlockTagsProvider extends BlockTagsProvider {
    public TaczBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                 ExistingFileHelper existingFileHelper) {
        super(output, registries, GunMod.MOD_ID, existingFileHelper);
    }

    private static TagKey<Block> tacz(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, path));
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                ModBlocks.AMMO_STORAGE.get(), ModBlocks.AMMO_STORAGE_GOLD.get(), ModBlocks.AMMO_STORAGE_DIAMOND.get(),
                ModBlocks.GUN_DISPLAY_CASE.get(), ModBlocks.GUN_PEGBOARD.get(), ModBlocks.GLOW_GUN_PEGBOARD.get());

        tag(tacz("bullet_ignore"))
                .add(Blocks.IRON_BARS)
                .addTag(BlockTags.FENCES)
                .addTag(BlockTags.FENCE_GATES)
                .addTag(BlockTags.LEAVES);

        tag(tacz("interact_key/blacklist"));
        tag(tacz("interact_key/whitelist"))
                .addTag(BlockTags.ALL_HANGING_SIGNS)
                .addTag(BlockTags.ANVIL)
                .addTag(BlockTags.BEDS)
                .addTag(BlockTags.BUTTONS)
                .addTag(BlockTags.WOODEN_DOORS)
                .addTag(BlockTags.FENCE_GATES)
                .addTag(BlockTags.SIGNS)
                .addTag(BlockTags.WOODEN_TRAPDOORS)
                .addTag(BlockTags.SHULKER_BOXES)
                .add(Blocks.BARREL, Blocks.BEACON, Blocks.BELL, Blocks.BLAST_FURNACE, Blocks.BREWING_STAND,
                        Blocks.CARTOGRAPHY_TABLE, Blocks.CHEST, Blocks.CRAFTING_TABLE, Blocks.ENCHANTING_TABLE,
                        Blocks.ENDER_CHEST, Blocks.FURNACE, Blocks.GRINDSTONE, Blocks.HOPPER, Blocks.LOOM,
                        Blocks.SMITHING_TABLE, Blocks.SMOKER, Blocks.STONECUTTER, Blocks.LEVER, Blocks.TRAPPED_CHEST)
                .add(ModBlocks.GUN_SMITH_TABLE.get(), ModBlocks.WORKBENCH_111.get(), ModBlocks.WORKBENCH_211.get(),
                        ModBlocks.WORKBENCH_121.get(), ModBlocks.STATUE.get(), ModBlocks.GUN_PEGBOARD.get(),
                        ModBlocks.GLOW_GUN_PEGBOARD.get(), ModBlocks.GUN_DISPLAY_CASE.get(),
                        ModBlocks.GLOW_GUN_PEGBOARD.get(), ModBlocks.AMMO_STORAGE.get(),
                        ModBlocks.AMMO_STORAGE_GOLD.get(), ModBlocks.AMMO_STORAGE_DIAMOND.get());
    }
}
