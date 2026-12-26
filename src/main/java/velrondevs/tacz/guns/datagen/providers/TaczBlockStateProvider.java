package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.block.AmmoStorageBlock;
import velrondevs.tacz.guns.block.GunDisplayCaseBlock;
import velrondevs.tacz.guns.block.GunPegboardBlock;
import velrondevs.tacz.guns.block.PegboardShape;
import velrondevs.tacz.guns.init.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;

/**
 * Block states of the base mod and the block models that are simple enough to be described here.
 * The modelled geometry stays as files in the main resources.
 */
public class TaczBlockStateProvider extends BlockStateProvider {
    private static final Direction[] FACINGS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public TaczBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, GunMod.MOD_ID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        particleModel("gun_smith_table", "block/oak_planks");
        particleModel("statue", "block/stone");
        particleModel("target", "block/oak_planks");
        ammoStorageModel("ammo_storage_gold");
        ammoStorageModel("ammo_storage_diamond");
        displayCaseModels();

        ammoStorage(ModBlocks.AMMO_STORAGE.get(), "ammo_storage");
        ammoStorage(ModBlocks.AMMO_STORAGE_GOLD.get(), "ammo_storage_gold");
        ammoStorage(ModBlocks.AMMO_STORAGE_DIAMOND.get(), "ammo_storage_diamond");

        simpleBlock(ModBlocks.GUN_SMITH_TABLE.get(), model("gun_smith_table"));
        simpleBlock(ModBlocks.WORKBENCH_111.get(), model("gun_smith_table"));
        simpleBlock(ModBlocks.WORKBENCH_211.get(), model("gun_smith_table"));
        simpleBlock(ModBlocks.WORKBENCH_121.get(), model("gun_smith_table"));
        simpleBlock(ModBlocks.STATUE.get(), model("statue"));
        simpleBlock(ModBlocks.TARGET.get(), model("target"));

        pegboard(ModBlocks.GUN_PEGBOARD.get(), "gun_pegboard");
        pegboard(ModBlocks.GLOW_GUN_PEGBOARD.get(), "glow_gun_pegboard");

        displayCase();
    }

    private ModelFile model(String name) {
        return new ModelFile.UncheckedModelFile(modLoc("block/" + name));
    }

    private void particleModel(String name, String particle) {
        models().getBuilder(name).texture("particle", mcLoc(particle));
    }

    private void ammoStorageModel(String name) {
        models().getBuilder(name)
                .parent(model("ammo_storage"))
                .texture("0", modLoc("block/" + name))
                .texture("particle", mcLoc("block/iron_block"));
    }

    private void ammoStorage(Block block, String name) {
        for (Direction facing : FACINGS) {
            getVariantBuilder(block).partialState().with(AmmoStorageBlock.FACING, facing)
                    .setModels(new ConfiguredModel(model(name), 0, rotation(facing), false));
        }
    }

    private static int rotation(Direction facing) {
        return ((int) facing.toYRot() + 180) % 360;
    }

    private void pegboard(Block block, String name) {
        for (Direction facing : FACINGS) {
            for (PegboardShape shape : PegboardShape.values()) {
                for (boolean dyed : new boolean[]{false, true}) {
                    String modelName = name + (shape == PegboardShape.STRAIGHT ? "" : "_corner") + (dyed ? "_dyed" : "");
                    int y = (rotation(facing) + (shape == PegboardShape.CORNER_RIGHT ? 90 : 0)) % 360;
                    getVariantBuilder(block).partialState()
                            .with(GunPegboardBlock.FACING, facing)
                            .with(GunPegboardBlock.DYED, dyed)
                            .with(GunPegboardBlock.SHAPE, shape)
                            .setModels(new ConfiguredModel(model(modelName), 0, y, false));
                }
            }
        }
    }

    private void displayCaseModels() {
        displayCaseBase("display_case_core");

        glass("center", 0, 0, 16, 16, 2.125F, 0, 4.125F, 2);
        glass("door", 0, 0, 16, 16, 2.125F, 0, 4.125F, 2);
        glass("corner_left_down", 0, 0, 16, 16, 11.375F, 9.625F, 13.375F, 11.625F);
        glass("corner_left_up", 0, 0, 16, 16, 7.5F, 9.625F, 9.5F, 11.625F);
        glass("corner_right_down", 0, 0, 16, 16, 13.375F, 9.625F, 15.375F, 11.625F);
        glass("corner_right_up", 0, 0, 16, 16, 9.5F, 9.625F, 11.5F, 11.625F);
        glass("edge_down", 0, 0, 16, 16, 5.5F, 9.75F, 7.5F, 11.75F);
        glass("edge_left", 0, 0, 16, 16, 0, 9.625F, 2, 11.625F);
        glass("edge_right", 0, 0, 16, 16, 1.625F, 9.625F, 3.625F, 11.625F);
        glass("edge_up", 0, 0, 16, 16, 3.5F, 9.625F, 5.5F, 11.625F);
        glass("single", 1, 1, 15, 15, 7.125F, 0.125F, 8.875F, 1.875F);
        glass("single_center_horizontal", 0, 1, 16, 15, 2, 11.75F, 4, 13.5F);
        glass("single_center_vertical", 1, 0, 15, 16, 0, 11.625F, 1.75F, 13.625F);
        glass("single_down", 1, 0, 15, 15, 0.5F, 6.875F, 2.25F, 8.75F);
        glass("single_left", 1, 1, 16, 15, 0, 1.75F, 1.875F, 3.5F);
        glass("single_right", 0, 1, 15, 15, 0, 0, 1.875F, 1.75F);
        glass("single_up", 1, 1, 15, 16, 2.25F, 6.875F, 4, 8.75F);
    }

    private BlockModelBuilder displayCaseBase(String name) {
        return models().withExistingParent(name, mcLoc("block/block"))
                .texture("1", modLoc("block/display_case_all"))
                .texture("particle", mcLoc("block/iron_block"));
    }

    /** A flat pane of the display case door. */
    private void glass(String name, float fromX, float fromY, float toX, float toY,
                       float u1, float v1, float u2, float v2) {
        displayCaseBase("display_case_glass_" + name).element()
                .from(fromX, fromY, 5)
                .to(toX, toY, 5)
                .rotation().angle(0).axis(Direction.Axis.Y).origin(8, 7.5F, 9).end()
                .face(Direction.NORTH).uvs(u1, v1, u2, v2).texture("#1").end()
                .end();
    }

    private void displayCase() {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(ModBlocks.GUN_DISPLAY_CASE.get());
        for (Direction facing : FACINGS) {
            for (String name : List.of("core", "back_panel")) {
                builder.part().modelFile(model("display_case_" + name)).rotationY(rotation(facing)).addModel()
                        .condition(GunDisplayCaseBlock.FACING, facing)
                        .end();
            }
        }

        // The frame depends on which neighbours are connected
        for (Direction facing : FACINGS) {
            for (boolean down : new boolean[]{false, true}) {
                for (boolean up : new boolean[]{false, true}) {
                    for (boolean right : new boolean[]{false, true}) {
                        for (boolean left : new boolean[]{false, true}) {
                            for (String name : frameParts(left, right, up, down)) {
                                connected(builder, facing, left, right, up, down, "display_case_" + name).end();
                            }
                        }
                    }
                }
            }
        }

        // The door glass is only there while locked
        for (Direction facing : FACINGS) {
            for (boolean left : new boolean[]{false, true}) {
                for (boolean right : new boolean[]{false, true}) {
                    for (boolean up : new boolean[]{false, true}) {
                        for (boolean down : new boolean[]{false, true}) {
                            connected(builder, facing, left, right, up, down,
                                    "display_case_glass_" + glassPart(left, right, up, down))
                                    .condition(GunDisplayCaseBlock.LOCKED, true)
                                    .end();
                        }
                    }
                }
            }
        }
    }

    private MultiPartBlockStateBuilder.PartBuilder connected(MultiPartBlockStateBuilder builder, Direction facing,
                                                             boolean left, boolean right, boolean up, boolean down,
                                                             String name) {
        BooleanProperty[] properties = {GunDisplayCaseBlock.LEFT, GunDisplayCaseBlock.RIGHT,
                GunDisplayCaseBlock.UP, GunDisplayCaseBlock.DOWN};
        boolean[] values = {left, right, up, down};
        MultiPartBlockStateBuilder.PartBuilder part = builder.part()
                .modelFile(model(name)).rotationY(rotation(facing)).addModel()
                .condition(GunDisplayCaseBlock.FACING, facing);
        for (int i = 0; i < properties.length; i++) {
            part.condition(properties[i], values[i]);
        }
        return part;
    }

    private static List<String> frameParts(boolean left, boolean right, boolean up, boolean down) {
        boolean horizontal = left && right;
        boolean vertical = up && down;
        if (horizontal && vertical) {
            return List.of();
        }
        if (vertical) {
            if (left) return List.of("edge_left");
            if (right) return List.of("edge_right");
            return List.of("edge_right", "edge_left");
        }
        if (horizontal) {
            if (up) return List.of("edge_down");
            if (down) return List.of("edge_up");
            return List.of("edge_up", "edge_down");
        }
        if (up) {
            if (left) return List.of("corner_left_down");
            if (right) return List.of("corner_right_down");
            return List.of("corner_right_down", "corner_left_down");
        }
        if (down) {
            if (left) return List.of("corner_left_up");
            if (right) return List.of("corner_right_up");
            return List.of("corner_right_up", "corner_left_up");
        }
        if (left) return List.of("corner_left_up", "corner_left_down");
        if (right) return List.of("corner_right_up", "corner_right_down");
        return List.of("corner_right_up", "corner_left_up", "corner_right_down", "corner_left_down");
    }

    private static String glassPart(boolean left, boolean right, boolean up, boolean down) {
        int mask = (left ? 8 : 0) | (right ? 4 : 0) | (up ? 2 : 0) | (down ? 1 : 0);
        return new String[]{
                "single", "single_down", "single_up", "single_center_vertical",
                "single_left", "corner_right_up", "corner_right_down", "edge_right",
                "single_right", "corner_left_up", "corner_left_down", "edge_left",
                "single_center_horizontal", "edge_up", "edge_down", "center"
        }[mask];
    }

    @Override
    public String getName() {
        return "TACZ block states and block models";
    }
}
