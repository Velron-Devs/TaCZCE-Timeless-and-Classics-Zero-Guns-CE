package velrondevs.tacz.guns.datagen.providers.create;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import velrondevs.tacz.guns.GunMod;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * Create recipes, all loaded only with Create. The ammo ones are derived from the gun smith table recipes
 * of the default gun pack, so they never cost less than those.
 */
public class CreateRecipeProvider implements DataProvider {
    private static final String FOLDER = "create/";
    /** Mechanical crafters an ammo recipe may use. */
    private static final int MAX_CRAFTERS = 36;
    private static final int MAX_GRID = 9;

    private final PackOutput.PathProvider paths;
    private final List<CompletableFuture<?>> files = new ArrayList<>();
    private final Set<List<String>> usedGrids = new HashSet<>();

    public CreateRecipeProvider(PackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        files.clear();
        usedGrids.clear();
        parts(cache);
        ammo(cache);
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    private void parts(CachedOutput cache) {
        // gunpowder, mixed: one more than by hand
        JsonObject mixing = recipe("create:mixing");
        JsonArray ingredients = new JsonArray();
        ingredients.add(item("minecraft:flint"));
        for (int i = 0; i < 2; i++) ingredients.add(item("minecraft:sugar"));
        for (int i = 0; i < 3; i++) ingredients.add(item("minecraft:charcoal"));
        mixing.add("ingredients", ingredients);
        mixing.add("results", list(result("minecraft:gunpowder", 4)));
        save(cache, "mixing/gunpowder", mixing);

        JsonObject deploying = recipe("create:deploying");
        deploying.add("ingredients", list(item("minecraft:minecart"), item("tacz:target")));
        deploying.add("results", list(result("tacz:target_minecart", 1)));
        save(cache, "deploying/target_minecart", deploying);

        JsonObject iron = tag("c:plates/iron");
        JsonObject copper = tag("c:plates/copper");
        JsonObject planks = tag("minecraft:planks");
        JsonObject glass = tag("c:glass_blocks");

        crafting(cache, "gun_smith_table", result("tacz:gun_smith_table", 1),
                Map.of('L', tag("minecraft:logs"), 'P', iron, 'B', tag("c:storage_blocks/iron"),
                        'A', item("create:andesite_alloy")),
                "LLL", "PBP", "A A");
        crafting(cache, "ammo_workbench", data(result("tacz:workbench_a", 1), "{BlockId:\"tacz:ammo_workbench\"}"),
                Map.of('C', copper, 'I', iron, 'B', item("tacz:ammo_box")),
                "CC", "IB");
        crafting(cache, "attachment_workbench",
                data(result("tacz:workbench_c", 1), "{BlockId:\"tacz:attachment_workbench\"}"),
                Map.of('G', glass, 'P', iron, 'C', item("minecraft:redstone_torch"), 'B', item("minecraft:chest")),
                "GCG", "G G", "PBP");

        ammoBox(cache, "iron_ammo_box", 0, iron, planks);
        ammoBox(cache, "gold_ammo_box", 1, tag("c:plates/gold"), planks);
        ammoBox(cache, "diamond_ammo_box", 2, tag("c:gems/diamond"), planks);

        // sheet metal parts give a third more than by hand
        crafting(cache, "gun_pegboard", result("tacz:gun_pegboard", 12),
                Map.of('I', iron, 'B', item("minecraft:iron_bars"), 'T', item("minecraft:iron_trapdoor")),
                "IBI", "BTB", "IBI");
        crafting(cache, "glow_gun_pegboard", result("tacz:glow_gun_pegboard", 12),
                Map.of('I', iron, 'G', item("minecraft:glowstone_dust"), 'B', item("minecraft:iron_bars"),
                        'T', item("minecraft:iron_trapdoor")),
                "IGI", "BTB", "IGI");
        crafting(cache, "gun_display_case", result("tacz:gun_display_case", 6),
                Map.of('I', iron, 'G', glass), "III", "IGI", "III");
        crafting(cache, "target", result("tacz:target", 1),
                Map.of('I', iron, 'R', item("minecraft:redstone"), 'P', planks), "III", "IRI", " P ");
    }

    private void ammoBox(CachedOutput cache, String name, int level, JsonObject core, JsonObject planks) {
        crafting(cache, name, data(result("tacz:ammo_box", 1), "{Level:" + level + "}"),
                Map.of('I', core, 'P', planks), "PIP", "P P", "PPP");
    }

    // ------------------------------------------------------------------ ammo

    private void ammo(CachedOutput cache) {
        Path recipes = packFile("compat_1_21_1", "data", "tacz", "recipe", "ammo");
        List<Path> sources;
        try (Stream<Path> stream = Files.list(recipes)) {
            sources = stream.sorted((a, b) -> a.getFileName().toString().compareTo(b.getFileName().toString())).toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list " + recipes, e);
        }
        for (Path source : sources) {
            String file = source.getFileName().toString();
            String name = file.substring(0, file.length() - ".json".length());
            JsonObject table = read(source);
            JsonObject output = table.getAsJsonObject("result");
            ResourceLocation id = ResourceLocation.parse(output.get("id").getAsString());
            int stack = read(packFile("data", "tacz", "index", "ammo", id.getPath() + ".json"))
                    .get("stack_size").getAsInt();
            ammoRecipe(cache, name, id, table.getAsJsonArray("materials"),
                    output.has("count") ? output.get("count").getAsInt() : 1, stack);
        }
    }

    /**
     * A round is the table batch divided by a whole number that fits the crafters and the stack, picking the
     * one that wastes the least. Materials are rounded up and rounds down, so it is never cheaper.
     */
    private void ammoRecipe(CachedOutput cache, String name, ResourceLocation id, JsonArray materials,
                            int yield, int stack) {
        Map<Character, JsonObject> key = new LinkedHashMap<>();
        List<Character> best = null;
        int bestCount = 0;
        for (int divisor = 1; divisor <= yield; divisor++) {
            int count = yield / divisor;
            List<Character> cells = new ArrayList<>();
            char symbol = 'A';
            for (JsonElement element : materials) {
                JsonObject material = element.getAsJsonObject();
                int amount = material.has("count") ? material.get("count").getAsInt() : 1;
                key.put(symbol, sheet(material.getAsJsonObject("item")));
                cells.addAll(Collections.nCopies((amount + divisor - 1) / divisor, symbol));
                symbol++;
            }
            // fewer materials per round than the best so far
            if (count <= stack && cells.size() <= MAX_CRAFTERS
                    && (best == null || cells.size() * bestCount < best.size() * count)) {
                best = cells;
                bestCount = count;
            }
        }
        if (best == null) {
            throw new IllegalStateException("No mechanical crafting recipe fits ammo " + id);
        }
        String[] pattern = uniqueGrid(best, key);
        JsonObject output = data(result("tacz:ammo", bestCount), "{AmmoId:\"" + id + "\"}");
        output.getAsJsonObject("components").addProperty("minecraft:max_stack_size", stack);
        crafting(cache, "ammo/" + name, output, key, pattern);
    }

    /** Ammo with the same materials is told apart by the shape of the crafter wall. */
    private String[] uniqueGrid(List<Character> cells, Map<Character, JsonObject> key) {
        List<Character> order = new ArrayList<>(cells);
        int square = (int) Math.ceil(Math.sqrt(cells.size()));
        for (int reversed = 0; reversed < 2; reversed++) {
            for (int offset = 0; offset < MAX_GRID; offset++) {
                for (int width : new int[]{square + offset, square - offset}) {
                    if (width < 1 || width > MAX_GRID || (cells.size() + width - 1) / width > MAX_GRID) {
                        continue;
                    }
                    String[] rows = new String[(cells.size() + width - 1) / width];
                    List<String> grid = new ArrayList<>();
                    for (int row = 0; row < rows.length; row++) {
                        StringBuilder line = new StringBuilder();
                        for (int column = 0; column < width; column++) {
                            int index = row * width + column;
                            char cell = index < order.size() ? order.get(index) : ' ';
                            line.append(cell);
                            grid.add(cell == ' ' ? "" : key.get(cell).toString());
                        }
                        rows[row] = line.toString();
                    }
                    grid.add("width " + width);
                    if (usedGrids.add(grid)) {
                        return rows;
                    }
                }
            }
            Collections.reverse(order);
        }
        throw new IllegalStateException("No free crafter shape for " + cells);
    }

    /** Ingots are replaced by sheets: one press each, same cost. */
    private static JsonObject sheet(JsonObject ingredient) {
        if (ingredient.has("tag")) {
            String tag = ingredient.get("tag").getAsString();
            if (tag.equals("c:ingots/copper") || tag.equals("c:ingots/iron") || tag.equals("c:ingots/gold")) {
                return tag(tag.replace("c:ingots/", "c:plates/"));
            }
        }
        return ingredient.deepCopy();
    }

    private static Path packFile(String... parts) {
        List<String> path = new ArrayList<>(List.of("assets", GunMod.MOD_ID, "custom", GunMod.DEFAULT_GUN_PACK_NAME));
        path.addAll(List.of(parts));
        return ModList.get().getModFileById(GunMod.MOD_ID).getFile().findResource(path.toArray(String[]::new));
    }

    private static JsonObject read(Path path) {
        try (Reader reader = Files.newBufferedReader(path)) {
            // gun pack files may contain comments, which the lenient parser accepts
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }

    // ------------------------------------------------------------------ json

    private void crafting(CachedOutput cache, String name, JsonObject output, Map<Character, JsonObject> key,
                          String... pattern) {
        JsonObject json = recipe("create:mechanical_crafting");
        json.addProperty("accept_mirrored", false);
        json.addProperty("category", "misc");
        JsonObject keys = new JsonObject();
        key.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> keys.add(String.valueOf(entry.getKey()), entry.getValue()));
        json.add("key", keys);
        JsonArray rows = new JsonArray();
        for (String row : pattern) rows.add(row);
        json.add("pattern", rows);
        json.add("result", output);
        json.addProperty("show_notification", false);
        save(cache, "mechanical_crafting/" + name, json);
    }

    private void save(CachedOutput cache, String name, JsonObject json) {
        files.add(DataProvider.saveStable(cache, json,
                paths.json(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, FOLDER + name))));
    }

    private static JsonObject recipe(String type) {
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "neoforge:mod_loaded");
        condition.addProperty("modid", "create");
        JsonObject json = new JsonObject();
        json.add("neoforge:conditions", list(condition));
        json.addProperty("type", type);
        return json;
    }

    private static JsonObject item(String id) {
        JsonObject json = new JsonObject();
        json.addProperty("item", id);
        return json;
    }

    private static JsonObject tag(String id) {
        JsonObject json = new JsonObject();
        json.addProperty("tag", id);
        return json;
    }

    private static JsonObject result(String id, int count) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("count", count);
        return json;
    }

    /** Custom data is written as SNBT, which keeps the number types. */
    private static JsonObject data(JsonObject result, String snbt) {
        JsonObject components = new JsonObject();
        components.addProperty("minecraft:custom_data", snbt);
        result.add("components", components);
        return result;
    }

    private static JsonArray list(JsonElement... elements) {
        JsonArray array = new JsonArray();
        for (JsonElement element : elements) array.add(element);
        return array;
    }

    @Override
    public String getName() {
        return "TACZ Create recipes";
    }
}
