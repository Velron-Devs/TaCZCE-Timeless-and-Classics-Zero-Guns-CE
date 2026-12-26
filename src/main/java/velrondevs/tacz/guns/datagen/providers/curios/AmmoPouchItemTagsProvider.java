package velrondevs.tacz.guns.datagen.providers.curios;

import velrondevs.tacz.guns.ammo.AmmoSupport;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/** Allows the ammo pouch in its Curios slot. */
public class AmmoPouchItemTagsProvider extends ItemTagsProvider {
    public AmmoPouchItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                     ExistingFileHelper existingFileHelper) {
        super(output, registries, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()),
                "curios", existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "ammo_pouch")))
                .add(AmmoSupport.AMMO_POUCH.get());
    }

    @Override
    public String getName() {
        return "TACZ Curios item tags";
    }
}
