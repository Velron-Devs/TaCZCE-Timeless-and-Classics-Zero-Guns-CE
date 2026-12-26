package velrondevs.tacz.guns.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Recipes of the base mod, without unlock advancements. It writes the files itself because the
 * result components are stored as SNBT strings, which keep their number types (the codecs would
 * write them as JSON objects, and {@code Level} would be read back as a byte).
 */
public class TaczRecipeProvider implements DataProvider {
    private final PackOutput.PathProvider paths;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public TaczRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return registries.thenCompose(provider -> {
            Writer out = new Writer(cache, provider);
            build(out);
            return CompletableFuture.allOf(out.files.toArray(CompletableFuture[]::new));
        });
    }

    private void build(Writer out) {
        out.shaped("ammo_storage", tacz("ammo_storage"), 1,
                Map.of('I', of(Items.IRON_BLOCK)), "III", "I I", "III");

        out.shaped("ammo_workbench", tacz("workbench_a"), 1, blockId("ammo_workbench"),
                Map.of('C', of(Tags.Items.INGOTS_COPPER), 'I', of(Tags.Items.INGOTS_IRON), 'B', of(tacz("ammo_box"))),
                "CC", "IB");
        out.shaped("attachment_workbench", tacz("workbench_c"), 1, blockId("attachment_workbench"),
                Map.of('G', of(Tags.Items.GLASS_BLOCKS), 'I', of(Tags.Items.INGOTS_IRON),
                        'C', of(Items.REDSTONE_TORCH), 'B', of(Items.CHEST)),
                "GCG", "G G", "IBI");

        ammoBox(out, "iron_ammo_box", 0, Tags.Items.INGOTS_IRON);
        ammoBox(out, "gold_ammo_box", 1, Tags.Items.INGOTS_GOLD);
        ammoBox(out, "diamond_ammo_box", 2, Tags.Items.GEMS_DIAMOND);

        out.shaped("glow_gun_pegboard", tacz("glow_gun_pegboard"), 9,
                Map.of('I', of(Items.IRON_INGOT), 'G', of(Items.GLOWSTONE_DUST), 'B', of(Items.IRON_BARS),
                        'T', of(Items.IRON_TRAPDOOR)),
                "IGI", "BTB", "IGI");
        out.shaped("gun_pegboard", tacz("gun_pegboard"), 9,
                Map.of('I', of(Items.IRON_INGOT), 'B', of(Items.IRON_BARS), 'T', of(Items.IRON_TRAPDOOR)),
                "IBI", "BTB", "IBI");
        out.shaped("gun_display_case", tacz("gun_display_case"), 4,
                Map.of('I', of(Tags.Items.INGOTS_IRON), 'G', of(Tags.Items.GLASS_BLOCKS)),
                "III", "IGI", "III");
        out.shaped("gun_smith_table", tacz("gun_smith_table"), 1,
                Map.of('L', of(ItemTags.LOGS), 'I', of(Tags.Items.INGOTS_IRON), 'B', of(Items.IRON_BLOCK)),
                "LLL", "IBI", "I I");
        out.shaped("statue", tacz("statue"), 1,
                Map.of('_', of(Items.QUARTZ_SLAB), 'Q', of(Items.QUARTZ_STAIRS), 'C', of(Items.CHISELED_QUARTZ_BLOCK)),
                " _ ", "QCQ", " C ");
        out.shaped("target", tacz("target"), 1,
                Map.of('I', of(Tags.Items.INGOTS_IRON), 'R', of(Items.REDSTONE), 'P', of(ItemTags.PLANKS)),
                "III", "IRI", " P ");
        out.shaped("target_minecart", tacz("target_minecart"), 1,
                Map.of('A', of(tacz("target")), 'B', of(Items.MINECART)),
                "A", "B");

        out.shapeless("gunpowder", Items.GUNPOWDER, 3,
                of(Items.FLINT), of(Items.SUGAR), of(Items.SUGAR),
                of(Items.CHARCOAL), of(Items.CHARCOAL), of(Items.CHARCOAL));

        // Special recipes of the mod
        out.save("ammo_storage_gold", type("tacz:ammo_storage_upgrade"));
        JsonObject diamond = type("tacz:ammo_storage_upgrade");
        diamond.addProperty("diamond", true);
        out.save("ammo_storage_diamond", diamond);
        JsonObject dye = type("tacz:gun_pegboard_dye");
        dye.addProperty("category", "misc");
        out.save("gun_pegboard_dye", dye);

        painting(out, "blood_strike_1");
    }

    private static void ammoBox(Writer out, String name, int level, TagKey<Item> core) {
        CompoundTag data = new CompoundTag();
        data.putInt("Level", level);
        out.shaped(name, tacz("ammo_box"), 1, data,
                Map.of('I', of(core), 'P', of(ItemTags.PLANKS)), "PIP", "P P", "PPP");
    }

    /** A painting made at the gun smith table. */
    private static void painting(Writer out, String variant) {
        CompoundTag entity = new CompoundTag();
        entity.putString("id", "minecraft:painting");
        entity.putString("variant", GunMod.MOD_ID + ":" + variant);

        JsonObject components = new JsonObject();
        components.addProperty("minecraft:entity_data", entity.toString());
        components.addProperty("minecraft:custom_name", Component.Serializer.toJson(
                Component.translatable("item.tacz.painting." + variant), out.provider));

        JsonObject stack = new JsonObject();
        stack.addProperty("id", "minecraft:painting");
        stack.addProperty("count", 1);
        stack.add("components", components);

        JsonObject result = new JsonObject();
        result.addProperty("type", "custom");
        result.addProperty("group", GunMod.MOD_ID + ":misc");
        result.add("item", stack);

        JsonArray materials = new JsonArray();
        materials.add(material(Tags.Items.RODS_WOODEN, 8));
        materials.add(material(ItemTags.WOOL, 1));

        JsonObject json = type("tacz:gun_smith_table_crafting");
        json.add("materials", materials);
        json.add("result", result);
        out.save("misc/" + variant, json);
    }

    private static JsonObject material(TagKey<Item> tag, int count) {
        JsonObject item = new JsonObject();
        item.addProperty("tag", tag.location().toString());
        JsonObject material = new JsonObject();
        material.add("item", item);
        material.addProperty("count", count);
        return material;
    }

    private static JsonObject type(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        return json;
    }

    private static CompoundTag blockId(String blockId) {
        CompoundTag data = new CompoundTag();
        data.putString("BlockId", GunMod.MOD_ID + ":" + blockId);
        return data;
    }

    private static Item tacz(String name) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, name))
                .orElseThrow(() -> new IllegalStateException("Unknown item " + name));
    }

    private static Ingredient of(Item item) {
        return Ingredient.of(item);
    }

    private static Ingredient of(TagKey<Item> tag) {
        return Ingredient.of(tag);
    }

    private final class Writer {
        private final CachedOutput cache;
        private final HolderLookup.Provider provider;
        private final List<CompletableFuture<?>> files = new ArrayList<>();

        private Writer(CachedOutput cache, HolderLookup.Provider provider) {
            this.cache = cache;
            this.provider = provider;
        }

        void shaped(String name, Item result, int count, Map<Character, Ingredient> key, String... pattern) {
            shaped(name, result, count, null, key, pattern);
        }

        void shaped(String name, Item result, int count, CompoundTag customData,
                    Map<Character, Ingredient> key, String... pattern) {
            JsonObject json = encode(new ShapedRecipe("", CraftingBookCategory.MISC,
                    ShapedRecipePattern.of(key, pattern), new ItemStack(result, count)));
            if (customData != null) {
                JsonObject components = new JsonObject();
                components.addProperty("minecraft:custom_data", customData.toString());
                json.getAsJsonObject("result").add("components", components);
            }
            save(name, json);
        }

        void shapeless(String name, Item result, int count, Ingredient... ingredients) {
            NonNullList<Ingredient> list = NonNullList.create();
            list.addAll(List.of(ingredients));
            save(name, encode(new ShapelessRecipe("", CraftingBookCategory.MISC, new ItemStack(result, count), list)));
        }

        private JsonObject encode(Recipe<?> recipe) {
            return Recipe.CODEC.encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), recipe)
                    .getOrThrow().getAsJsonObject();
        }

        void save(String name, JsonObject json) {
            files.add(DataProvider.saveStable(cache, json,
                    paths.json(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, name))));
        }
    }

    @Override
    public String getName() {
        return "TACZ recipes";
    }
}
