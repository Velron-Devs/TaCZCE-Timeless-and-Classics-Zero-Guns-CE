package velrondevs.tacz.guns.datagen.providers.sophisticatedbackpacks;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item model of the gun link upgrade, shared by backpacks and storages. */
public class GunLinkModelProvider extends ItemModelProvider {
    public GunLinkModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, GunMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        withExistingParent("gun_link_upgrade", mcLoc("item/generated")).texture("layer0", modLoc("item/gun_link_upgrade"));
    }

    @Override
    public String getName() {
        return "TACZ gun link upgrade item models";
    }
}
