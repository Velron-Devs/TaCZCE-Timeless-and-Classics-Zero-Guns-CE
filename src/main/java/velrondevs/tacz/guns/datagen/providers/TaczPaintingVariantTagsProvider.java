package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.PaintingVariantTagsProvider;
import net.minecraft.tags.PaintingVariantTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TaczPaintingVariantTagsProvider extends PaintingVariantTagsProvider {
    public TaczPaintingVariantTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                           ExistingFileHelper existingFileHelper) {
        super(output, registries, GunMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(PaintingVariantTags.PLACEABLE).add(TaczDatapackProvider.BLOOD_STRIKE_1);
    }
}
