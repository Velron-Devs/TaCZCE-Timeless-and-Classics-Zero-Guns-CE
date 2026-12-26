package velrondevs.tacz.guns.datagen.providers.curios;

import velrondevs.tacz.guns.ammo.AmmoSupport;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

/**
 * Crafting recipe of the ammo pouch. It wraps a {@link RecipeProvider} because that class has a fixed
 * name and only one provider of each name can be added.
 */
public class AmmoPouchRecipeProvider implements DataProvider {
    private final RecipeProvider recipes;

    public AmmoPouchRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.recipes = new RecipeProvider(output, registries) {
            @Override
            protected void buildRecipes(RecipeOutput recipeOutput) {
                ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AmmoSupport.AMMO_POUCH.get())
                        .pattern("SIS")
                        .pattern("L L")
                        .pattern("LLL")
                        .define('S', Tags.Items.STRINGS)
                        .define('I', Tags.Items.INGOTS_IRON)
                        .define('L', Tags.Items.LEATHERS)
                        .unlockedBy("has_leather", has(Tags.Items.LEATHERS))
                        .save(recipeOutput);
            }
        };
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return recipes.run(output);
    }

    @Override
    public String getName() {
        return "TACZ ammo pouch recipes";
    }
}
