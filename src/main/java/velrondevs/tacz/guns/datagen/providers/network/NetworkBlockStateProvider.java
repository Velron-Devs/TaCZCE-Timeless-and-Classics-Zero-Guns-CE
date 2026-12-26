package velrondevs.tacz.guns.datagen.providers.network;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Block states and item models of one storage mod's content, reusing the existing tacz models. */
public abstract class NetworkBlockStateProvider extends BlockStateProvider {
    private final String modId;
    private final String prefix;

    protected NetworkBlockStateProvider(PackOutput output, ExistingFileHelper files,
                                        String modId, String prefix) {
        super(output, GunMod.MOD_ID, files);
        this.modId = modId;
        this.prefix = prefix;
    }

    @Override
    protected void registerStatesAndModels() {
        // The tables are drawn by their block entity and item renderers.
        ModelFile particleOnly = new ModelFile.UncheckedModelFile(modLoc("block/gun_smith_table"));
        ModelFile entityItem = new ModelFile.UncheckedModelFile("builtin/entity");
        for (String table : new String[]{"gun_smith_table", "ammo_workbench", "attachment_workbench"}) {
            String name = prefix + "_" + table;
            simpleBlock(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, name)), particleOnly);
            itemModels().getBuilder(name).parent(entityItem);
        }
        itemModels().withExistingParent(prefix + "_wireless_ammo_box", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/" + prefix + "_wireless_ammo_box"));
    }

    @Override
    public String getName() {
        return "Network Block States and Models: " + modId;
    }
}
