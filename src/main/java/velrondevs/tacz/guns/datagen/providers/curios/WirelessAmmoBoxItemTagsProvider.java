package velrondevs.tacz.guns.datagen.providers.curios;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/** Allows the wireless ammo boxes in their Curios slot. Optional entries: each one needs its mod. */
public class WirelessAmmoBoxItemTagsProvider extends ItemTagsProvider {
    public WirelessAmmoBoxItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                           ExistingFileHelper existingFileHelper) {
        super(output, registries, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()),
                "curios", existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "wireless_ammo_box")))
                .addOptional(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "ae_wireless_ammo_box"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "rs_wireless_ammo_box"));
    }

    @Override
    public String getName() {
        return "TACZ wireless ammo box Curios tags";
    }
}
