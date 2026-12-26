package velrondevs.tacz.guns.datagen.providers.network;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

import java.util.concurrent.CompletableFuture;

/**
 * Recipes of one storage mod's tables and wireless ammo box, all behind a mod loaded condition.
 * Not a {@link RecipeProvider} itself because that class has a fixed name, and names must be unique.
 */
public abstract class NetworkRecipeProvider implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private final String modId;
    private final String prefix;

    protected NetworkRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                    String modId, String prefix) {
        this.output = output;
        this.registries = registries;
        this.modId = modId;
        this.prefix = prefix;
    }

    /** Ingredients added to a normal table to turn it into a network one. */
    protected abstract String[] tableParts();

    protected abstract Ingredient[] wirelessAmmoBoxIngredients();

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return new RecipeProvider(output, registries) {
            @Override
            protected void buildRecipes(RecipeOutput recipeOutput) {
                build(recipeOutput.withConditions(new ModLoadedCondition(modId)));
            }
        }.run(cache);
    }

    private void build(RecipeOutput recipeOutput) {
        table(recipeOutput, "gun_smith_table", Ingredient.of(item("tacz:gun_smith_table")));
        table(recipeOutput, "ammo_workbench", workbench("workbench_a", "ammo_workbench"));
        table(recipeOutput, "attachment_workbench", workbench("workbench_c", "attachment_workbench"));
        shapeless(recipeOutput, prefix + "_wireless_ammo_box", wirelessAmmoBoxIngredients());
    }

    private void table(RecipeOutput recipeOutput, String name, Ingredient base) {
        String[] parts = tableParts();
        Ingredient[] ingredients = new Ingredient[parts.length + 1];
        ingredients[0] = base;
        for (int i = 0; i < parts.length; i++) {
            ingredients[i + 1] = Ingredient.of(item(parts[i]));
        }
        shapeless(recipeOutput, prefix + "_" + name, ingredients);
    }

    private static void shapeless(RecipeOutput recipeOutput, String name, Ingredient... ingredients) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, name);
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient ingredient : ingredients) {
            list.add(ingredient);
        }
        recipeOutput.accept(id, new ShapelessRecipe("", CraftingBookCategory.MISC,
                new ItemStack(item(id.toString())), list), null);
    }

    /** A gun pack workbench: a shared item told apart by the BlockId in its custom data. */
    private static Ingredient workbench(String item, String blockId) {
        CompoundTag tag = new CompoundTag();
        tag.putString("BlockId", GunMod.MOD_ID + ":" + blockId);
        return DataComponentIngredient.of(false, DataComponents.CUSTOM_DATA, CustomData.of(tag),
                item(GunMod.MOD_ID + ":" + item));
    }

    protected static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id))
                .orElseThrow(() -> new IllegalStateException("Unknown item " + id));
    }

    @Override
    public String getName() {
        return "Network Recipes: " + modId;
    }
}
