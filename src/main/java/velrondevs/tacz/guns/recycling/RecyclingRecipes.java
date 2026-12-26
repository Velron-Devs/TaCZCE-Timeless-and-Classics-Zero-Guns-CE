package velrondevs.tacz.guns.recycling;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.api.item.IAmmo;
import velrondevs.tacz.guns.api.item.IAttachment;
import velrondevs.tacz.guns.api.item.IGun;
import velrondevs.tacz.guns.config.common.RecyclingConfig;
import velrondevs.tacz.guns.crafting.GunSmithTableIngredient;
import velrondevs.tacz.guns.crafting.GunSmithTableRecipe;
import velrondevs.tacz.guns.resource.CommonAssetsManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Builds the recycling recipes of the crushers from the recipes that are loaded, so that guns and ammo of
 * any gun pack are covered. Each recipe is written in the JSON format of the machine's mod and read back
 * with the game codec, which keeps those mods optional.
 * <p>
 * Balance: the cost of a gun or ammo is, material by material, the cheapest of all the recipes that make
 * it. Recycling returns at most {@code ReturnPercent} of that.
 */
@EventBusSubscriber(modid = GunMod.MOD_ID)
public final class RecyclingRecipes {
    private static final int PROCESSING_TIME = 100;
    /** Crushing wheels accept 7 outputs, the pulverizer has 2 output slots. */
    private static final int CREATE_OUTPUTS = 7;
    private static final int ORITECH_OUTPUTS = 2;
    private static final int ORITECH_MAX_BATCH = 16;

    private static final Set<String> MATERIAL_TAGS = Set.of(
            "ingots", "nuggets", "gems", "dusts", "rods", "storage_blocks");
    private static final Set<String> SIMPLE_TAGS = Set.of(
            "c:gunpowder", "c:gunpowders", "c:leathers", "c:glass_blocks", "c:strings",
            "minecraft:logs", "minecraft:planks", "minecraft:wool");
    private static final List<String> PREFERRED_ITEMS = List.of(
            "oak_log", "oak_planks", "white_wool", "glass", "leather", "string", "gunpowder", "stick");

    private RecyclingRecipes() {
    }

    // After the gun smith table recipes have been initialized (normal priority)
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD || !RecyclingConfig.ENABLED.get()) {
            return;
        }
        boolean create = ModList.get().isLoaded("create");
        boolean mekanism = ModList.get().isLoaded("mekanism");
        boolean oritech = ModList.get().isLoaded("oritech");
        CommonAssetsManager assets = CommonAssetsManager.getInstance();
        int percent = RecyclingConfig.RETURN_PERCENT.get();
        if (!(create || mekanism || oritech) || percent <= 0 || assets == null || assets.recipeManager == null) {
            return;
        }
        RecipeManager manager = assets.recipeManager;
        HolderLookup.Provider registries = event.getRegistryAccess();
        DynamicOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);

        List<RecipeHolder<?>> recipes = new ArrayList<>(manager.getRecipes());
        List<RecipeHolder<?>> added = new ArrayList<>();
        for (Product product : collectProducts(recipes, registries).values()) {
            List<Output> outputs = outputs(product, percent);
            if (outputs.isEmpty()) {
                continue;
            }
            if (create) {
                add(added, ops, product, "create", createRecipe(product, percent));
            }
            if (mekanism) {
                add(added, ops, product, "mekanism", mekanismRecipe(product, percent, outputs.getFirst()));
            }
            if (oritech) {
                add(added, ops, product, "oritech", oritechRecipe(product, percent, outputs));
            }
        }
        recipes.addAll(added);
        manager.replaceRecipes(recipes);
        GunMod.LOGGER.info("Added {} gun and ammo recycling recipes", added.size());
    }

    // ------------------------------------------------------------------ costs

    private static Map<String, Product> collectProducts(List<RecipeHolder<?>> recipes, HolderLookup.Provider registries) {
        List<RecipeHolder<?>> sorted = new ArrayList<>(recipes);
        sorted.sort(Comparator.comparing(holder -> holder.id().toString()));

        Map<String, Product> products = new LinkedHashMap<>();
        // gun smith table recipes decide which items can be recycled
        for (RecipeHolder<?> holder : sorted) {
            if (holder.value() instanceof GunSmithTableRecipe table) {
                ItemStack result = table.getOutput();
                Product product = product(result);
                if (product == null) {
                    continue;
                }
                Map<Item, Integer> cost = new LinkedHashMap<>();
                for (GunSmithTableIngredient input : table.getInputs()) {
                    representative(input.getIngredient()).ifPresent(item -> cost.merge(item, input.getCount(), Integer::sum));
                }
                products.computeIfAbsent(product.key(), key -> product).addCost(cost, result.getCount());
            }
        }
        // any other way of crafting them can only lower what is given back
        for (RecipeHolder<?> holder : sorted) {
            Recipe<?> recipe = holder.value();
            if (recipe instanceof GunSmithTableRecipe) {
                continue;
            }
            try {
                ItemStack result = recipe.getResultItem(registries);
                Product found = product(result);
                Product product = found == null ? null : products.get(found.key());
                if (product == null) {
                    continue;
                }
                Map<Item, Integer> cost = new LinkedHashMap<>();
                boolean hasInputs = false;
                for (Ingredient ingredient : recipe.getIngredients()) {
                    if (!ingredient.hasNoItems()) {
                        hasInputs = true;
                        representative(ingredient).ifPresent(item -> cost.merge(item, 1, Integer::sum));
                    }
                }
                if (hasInputs) {
                    product.addCost(cost, result.getCount());
                }
            } catch (RuntimeException e) {
                GunMod.LOGGER.warn("Could not read the cost of recipe {}", holder.id(), e);
            }
        }
        return products;
    }

    private static Product product(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof IGun gun) {
            return new Product("gun", stack.getItem(), gun.getGunId(stack), 1);
        }
        if (stack.getItem() instanceof IAmmo ammo) {
            return new Product("ammo", stack.getItem(), ammo.getAmmoId(stack), stack.getMaxStackSize());
        }
        return null;
    }

    /**
     * The item given back for an ingredient. Only plain items and tags whose members are the same
     * material are accepted, so that a cheap member can not be turned into an expensive one.
     * Plates count as ingots (one sheet is pressed from one ingot).
     */
    private static Optional<Item> representative(Ingredient ingredient) {
        if (ingredient.isCustom() || ingredient.getValues().length != 1) {
            return Optional.empty();
        }
        Ingredient.Value value = ingredient.getValues()[0];
        if (value instanceof Ingredient.TagValue tagValue) {
            ResourceLocation tag = tagValue.tag().location();
            String path = tag.getPath();
            if (tag.getNamespace().equals("c") && path.startsWith("plates/")) {
                tag = ResourceLocation.fromNamespaceAndPath("c", "ingots/" + path.substring("plates/".length()));
                path = tag.getPath();
            }
            int slash = path.indexOf('/');
            boolean material = tag.getNamespace().equals("c") && slash > 0 && MATERIAL_TAGS.contains(path.substring(0, slash));
            if (!material && !SIMPLE_TAGS.contains(tag.toString())) {
                return Optional.empty();
            }
            return pick(TagKey.create(Registries.ITEM, tag));
        }
        ItemStack[] stacks = ingredient.getItems();
        return stacks.length == 1 ? accept(stacks[0].getItem()) : Optional.empty();
    }

    private static Optional<Item> pick(TagKey<Item> tag) {
        List<Item> items = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(holder -> items.add(holder.value()));
        items.sort(Comparator.comparing((Item item) -> {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals("minecraft")) {
                return 2;
            }
            return PREFERRED_ITEMS.contains(id.getPath()) ? 0 : 1;
        }).thenComparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()));
        return items.isEmpty() ? Optional.empty() : accept(items.getFirst());
    }

    private static Optional<Item> accept(Item item) {
        // containers would give the bucket back twice, gun parts would lose their id
        if (item instanceof IGun || item instanceof IAmmo || item instanceof IAttachment
                || new ItemStack(item).hasCraftingRemainingItem()) {
            return Optional.empty();
        }
        return Optional.of(item);
    }

    /** Materials given back for {@code batch} units, rounded down, the largest first. */
    private static List<Output> outputs(Product product, int percent, int batch) {
        List<Output> outputs = new ArrayList<>();
        product.costs.forEach((item, cost) -> {
            int count = (int) Math.min(item.getDefaultMaxStackSize(),
                    (long) batch * percent * cost.materials() / (100L * cost.yield()));
            if (count > 0) {
                outputs.add(new Output(item, count));
            }
        });
        outputs.sort(Comparator.comparingInt(Output::count).reversed());
        return outputs;
    }

    private static List<Output> outputs(Product product, int percent) {
        return outputs(product, percent, product.batch());
    }

    // ------------------------------------------------------------------ recipes

    /** Crushing wheels take one unit at a time, so fractions of ammo are given as chances. */
    private static JsonObject createRecipe(Product product, int percent) {
        record Share(Item item, double amount) {
        }
        List<Share> shares = new ArrayList<>();
        product.costs.forEach((item, cost) ->
                shares.add(new Share(item, (double) percent * cost.materials() / (100D * cost.yield()))));
        shares.sort(Comparator.comparingDouble(Share::amount).reversed());

        JsonArray results = new JsonArray();
        for (Share share : shares) {
            int whole = (int) Math.min(share.amount(), share.item().getDefaultMaxStackSize());
            double rest = share.amount() - (int) share.amount();
            if (whole > 0 && results.size() < CREATE_OUTPUTS) {
                results.add(result(share.item(), whole));
            }
            // guns are always rounded down
            if (rest > 0 && product.kind.equals("ammo") && results.size() < CREATE_OUTPUTS) {
                JsonObject chance = result(share.item(), 1);
                chance.addProperty("chance", (float) rest);
                results.add(chance);
            }
        }
        if (results.isEmpty()) {
            return null;
        }
        JsonObject json = type("create:crushing");
        JsonArray ingredients = new JsonArray();
        ingredients.add(ingredient(product));
        json.add("ingredients", ingredients);
        json.addProperty("processing_time", PROCESSING_TIME);
        json.add("results", results);
        return json;
    }

    /** The Mekanism crusher has one output: the material given back in the largest amount. */
    private static JsonObject mekanismRecipe(Product product, int percent, Output main) {
        int batch = product.batch();
        int divisor = gcd(batch, main.count());
        JsonObject input = ingredient(product);
        input.addProperty("count", batch / divisor);
        JsonObject json = type("mekanism:crushing");
        json.add("input", input);
        json.add("output", result(main.item(), main.count() / divisor));
        return json;
    }

    /** The pulverizer takes one item per listed ingredient, so a batch repeats the ingredient. */
    private static JsonObject oritechRecipe(Product product, int percent, List<Output> all) {
        int batch = product.batch();
        List<Output> outputs = all.subList(0, Math.min(ORITECH_OUTPUTS, all.size()));
        int divisor = batch;
        for (Output output : outputs) {
            divisor = gcd(divisor, output.count());
        }
        if (batch / divisor <= ORITECH_MAX_BATCH) {
            batch /= divisor;
        } else {
            // the smallest batch that gives at least one of the main material
            Item main = outputs.getFirst().item();
            Cost cost = product.costs.get(main);
            batch = (int) Math.min(batch, (100L * cost.yield() + (long) percent * cost.materials() - 1)
                    / ((long) percent * cost.materials()));
        }
        outputs = outputs(product, percent, batch);
        if (outputs.isEmpty()) {
            return null;
        }
        JsonArray ingredients = new JsonArray();
        for (int i = 0; i < batch; i++) {
            ingredients.add(ingredient(product));
        }
        JsonArray results = new JsonArray();
        outputs.stream().limit(ORITECH_OUTPUTS).forEach(output -> results.add(result(output.item(), output.count())));
        JsonObject json = type("oritech:pulverizer");
        json.add("ingredients", ingredients);
        json.add("results", results);
        json.addProperty("time", PROCESSING_TIME);
        return json;
    }

    private static void add(List<RecipeHolder<?>> added, DynamicOps<JsonElement> ops, Product product,
                            String machine, JsonObject json) {
        if (json == null) {
            return;
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID,
                "recycling/" + machine + "/" + product.kind + "/" + product.id.getNamespace() + "/" + product.id.getPath());
        Recipe.CODEC.parse(ops, json)
                .resultOrPartial(error -> GunMod.LOGGER.error("Could not create recipe {}: {}", id, error))
                .ifPresent(recipe -> added.add(new RecipeHolder<>(id, recipe)));
    }

    private static JsonObject type(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        return json;
    }

    private static JsonObject ingredient(Product product) {
        JsonObject json = type("tacz:unused");
        json.addProperty("item", BuiltInRegistries.ITEM.getKey(product.item).toString());
        json.addProperty("id", product.id.toString());
        return json;
    }

    private static JsonObject result(Item item, int count) {
        JsonObject json = new JsonObject();
        json.addProperty("id", BuiltInRegistries.ITEM.getKey(item).toString());
        json.addProperty("count", count);
        return json;
    }

    private static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private record Output(Item item, int count) {
    }

    /** {@code materials} of an item are needed to craft {@code yield} units. */
    private record Cost(int materials, int yield) {
        Cost min(Cost other) {
            return (long) materials * other.yield <= (long) other.materials * yield ? this : other;
        }
    }

    private static final class Product {
        private final String kind;
        private final Item item;
        private final ResourceLocation id;
        private final int maxStack;
        private Map<Item, Cost> costs;
        private int firstYield;

        private Product(String kind, Item item, ResourceLocation id, int maxStack) {
            this.kind = kind;
            this.item = item;
            this.id = id;
            this.maxStack = maxStack;
        }

        String key() {
            return kind + "/" + id;
        }

        int batch() {
            return Math.max(1, Math.min(maxStack, firstYield));
        }

        /** Keeps the cheapest cost; a material that any recipe does without is not given back. */
        void addCost(Map<Item, Integer> materials, int yield) {
            int units = Math.max(1, yield);
            if (costs == null) {
                costs = new LinkedHashMap<>();
                firstYield = units;
                materials.forEach((material, count) -> costs.put(material, new Cost(count, units)));
                return;
            }
            costs.keySet().retainAll(materials.keySet());
            costs.replaceAll((material, cost) -> cost.min(new Cost(materials.get(material), units)));
        }
    }
}
