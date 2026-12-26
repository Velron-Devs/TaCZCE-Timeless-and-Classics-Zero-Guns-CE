package velrondevs.tacz.guns.datagen.providers.sophisticatedbackpacks;

import velrondevs.tacz.guns.datagen.providers.GunLinkRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

import java.util.concurrent.CompletableFuture;

/** Upgrade recipe made from the Sophisticated Backpacks upgrade base. */
public class GunLinkBackpackRecipeProvider extends GunLinkRecipes {
    public GunLinkBackpackRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "sophisticatedbackpacks",
                "gun_link_upgrade",
                new ModLoadedCondition("sophisticatedbackpacks"));
    }
}
