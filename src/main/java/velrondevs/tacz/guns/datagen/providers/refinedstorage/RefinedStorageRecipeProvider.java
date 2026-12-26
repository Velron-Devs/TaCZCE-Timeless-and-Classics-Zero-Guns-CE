package velrondevs.tacz.guns.datagen.providers.refinedstorage;

import velrondevs.tacz.guns.datagen.providers.network.NetworkRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import java.util.concurrent.CompletableFuture;

public class RefinedStorageRecipeProvider extends NetworkRecipeProvider {
    public RefinedStorageRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "refinedstorage", "rs");
    }

    @Override
    protected String[] tableParts() {
        return new String[]{"refinedstorage:interface", "refinedstorage:improved_processor", "refinedstorage:cable"};
    }

    @Override
    protected Ingredient[] wirelessAmmoBoxIngredients() {
        return new Ingredient[]{
                Ingredient.of(item("tacz:ammo_box")),
                Ingredient.of(item("refinedstorage:advanced_processor")),
                Ingredient.of(item("refinedstorage:quartz_enriched_iron")),
                Ingredient.of(Tags.Items.ENDER_PEARLS)
        };
    }
}
