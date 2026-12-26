package velrondevs.tacz.guns.datagen.providers.curios;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item model of the ammo pouch. */
public class AmmoPouchModelProvider extends ItemModelProvider {
    public AmmoPouchModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, GunMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        withExistingParent("ammo_pouch", mcLoc("item/generated")).texture("layer0", modLoc("item/ammo_pouch"));
    }

    @Override
    public String getName() {
        return "TACZ ammo pouch item models";
    }
}
