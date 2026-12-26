package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models of the base mod. The ammo box geometry stays as files in the main resources. */
public class TaczItemModelProvider extends ItemModelProvider {
    private static final String[] AMMO_BOXES = {
            "iron_ammo_box_open", "iron_ammo_box_close", "gold_ammo_box_open", "gold_ammo_box_close",
            "diamond_ammo_box_open", "diamond_ammo_box_close", "creative_ammo_box_open", "creative_ammo_box_close",
            "all_type_creative_ammo_box"
    };

    public TaczItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, GunMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Drawn by their own renderers
        ammo();
        attachment();
        renderedFront("m67");
        renderedFront("modern_kinetic_gun");
        rendered("gun_smith_table");
        rendered("workbench_a");
        rendered("workbench_b");
        rendered("workbench_c");

        ammoBox();

        child("ammo_storage", "block/ammo_storage");
        child("ammo_storage_gold", "block/ammo_storage_gold");
        child("ammo_storage_diamond", "block/ammo_storage_diamond");
        child("gun_display_case", "block/display_case_item");
        dyeable("gun_pegboard");
        dyeable("glow_gun_pegboard");

        flat("statue");
        flat("target");
        flat("target_minecart");
    }

    private ModelFile file(String path) {
        return new ModelFile.UncheckedModelFile(modLoc(path));
    }

    private ItemModelBuilder rendered(String name) {
        return getBuilder(name).parent(new ModelFile.UncheckedModelFile("builtin/entity"));
    }

    private ItemModelBuilder renderedFront(String name) {
        return rendered(name).guiLight(BlockModel.GuiLight.FRONT);
    }

    private void child(String name, String parent) {
        getBuilder(name).parent(file(parent));
    }

    private void flat(String name) {
        withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name));
    }

    private void dyeable(String name) {
        getBuilder(name).parent(file("block/" + name))
                .override()
                .predicate(modLoc("dyed"), 1)
                .model(file("block/" + name + "_dyed"))
                .end();
    }

    private void ammoBox() {
        ItemModelBuilder builder = getBuilder("ammo_box");
        for (int i = 0; i < AMMO_BOXES.length; i++) {
            builder.override()
                    // The predicate name is registered with this spelling
                    .predicate(modLoc("ammo_statue"), i)
                    .model(file("item/ammo_box/" + AMMO_BOXES[i]))
                    .end();
        }
    }

    private void ammo() {
        renderedFront("ammo").transforms()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).scale(0.5F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).scale(0.5F).end()
                .end();
    }

    private void attachment() {
        renderedFront("attachment").transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .translation(0, 1, 1).scale(0.55F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, -90, 25).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end()
                .transform(ItemDisplayContext.GROUND)
                .translation(0, 2, 0).scale(0.5F).end()
                .transform(ItemDisplayContext.HEAD)
                .rotation(0, 180, 0).translation(0, 13, 7).end()
                .transform(ItemDisplayContext.FIXED)
                .rotation(0, 180, 0).end()
                .end();
    }

    @Override
    public String getName() {
        return "TACZ item models";
    }
}
