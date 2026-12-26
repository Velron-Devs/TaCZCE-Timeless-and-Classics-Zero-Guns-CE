package velrondevs.tacz.guns.datagen.providers.sophisticatedstorage;

import velrondevs.tacz.guns.datagen.providers.GunLinkRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;

import java.util.concurrent.CompletableFuture;

/** Upgrade recipe for packs that have Sophisticated Storage but not Sophisticated Backpacks. */
public class GunLinkStorageRecipeProvider extends GunLinkRecipes {
    public GunLinkStorageRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "sophisticatedstorage",
                "gun_link_upgrade_from_storage",
                new ModLoadedCondition("sophisticatedstorage"),
                new NotCondition(new ModLoadedCondition("sophisticatedbackpacks")));
    }
}
