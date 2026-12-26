package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.concurrent.CompletableFuture;

/** The gun link upgrade recipe, made from the upgrade base of one of the Sophisticated mods. */
public abstract class GunLinkRecipes implements DataProvider {
    private final RecipeProvider recipes;
    private final String name;

    protected GunLinkRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                             String baseMod, String recipeName, ICondition... conditions) {
        this.name = "TACZ " + recipeName + " recipe";
        this.recipes = new RecipeProvider(output, registries) {
            @Override
            protected void buildRecipes(RecipeOutput recipeOutput) {
                Item base = item(ResourceLocation.fromNamespaceAndPath(baseMod, "upgrade_base"));
                Item upgrade = item(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "gun_link_upgrade"));
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, upgrade)
                        .pattern(" G ")
                        .pattern("IBI")
                        .pattern(" R ")
                        .define('G', Tags.Items.GUNPOWDERS)
                        .define('I', Tags.Items.INGOTS_IRON)
                        .define('B', base)
                        .define('R', Tags.Items.DUSTS_REDSTONE)
                        .unlockedBy("has_upgrade_base", has(base))
                        .save(recipeOutput.withConditions(conditions),
                                ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, recipeName));
            }
        };
    }

    /** Datagen must run with the Sophisticated mods on the classpath. */
    private static Item item(ResourceLocation id) {
        return BuiltInRegistries.ITEM.getOptional(id)
                .orElseThrow(() -> new IllegalStateException("Missing item for datagen: " + id));
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return recipes.run(output);
    }

    @Override
    public String getName() {
        return name;
    }
}
