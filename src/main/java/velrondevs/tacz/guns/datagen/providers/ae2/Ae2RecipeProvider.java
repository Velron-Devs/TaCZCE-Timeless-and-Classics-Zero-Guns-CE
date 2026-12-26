package velrondevs.tacz.guns.datagen.providers.ae2;

import velrondevs.tacz.guns.datagen.providers.network.NetworkRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class Ae2RecipeProvider extends NetworkRecipeProvider {
    public Ae2RecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "ae2", "ae");
    }

    @Override
    protected String[] tableParts() {
        return new String[]{"ae2:interface", "ae2:engineering_processor", "ae2:fluix_glass_cable"};
    }

    @Override
    protected Ingredient[] wirelessAmmoBoxIngredients() {
        return new Ingredient[]{
                Ingredient.of(item("tacz:ammo_box")),
                Ingredient.of(item("ae2:wireless_receiver")),
                Ingredient.of(item("ae2:logic_processor")),
                Ingredient.of(item("ae2:fluix_crystal"))
        };
    }
}
