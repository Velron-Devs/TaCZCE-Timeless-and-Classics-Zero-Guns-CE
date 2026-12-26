package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TaczItemTagsProvider extends ItemTagsProvider {
    public TaczItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                                ExistingFileHelper existingFileHelper) {
        super(output, registries, blockTags, GunMod.MOD_ID, existingFileHelper);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, path);
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getOptional(id(path))
                .orElseThrow(() -> new IllegalStateException("Unknown item " + path));
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ItemTags.DYEABLE).add(item("ammo_box"), item("gun_pegboard"), item("glow_gun_pegboard"));
        tag(TagKey.create(Registries.ITEM, id("gun_pegboard/blacklist")));
        tag(TagKey.create(Registries.ITEM, id("gun_pegboard/whitelist")));
    }
}
