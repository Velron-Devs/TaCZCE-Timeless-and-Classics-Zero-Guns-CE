package velrondevs.tacz.guns.datagen.providers.curios;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.OrCondition;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import top.theillusivec4.curios.api.CuriosDataProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The Curios slots of the ammo pouch and of the wireless ammo box, with the entities that have them.
 * The wireless slot only exists when a storage network mod is installed.
 */
public class AmmoPouchSlotProvider extends CuriosDataProvider {
    private static final String SLOT = "ammo_pouch";
    private static final String WIRELESS_SLOT = "wireless_ammo_box";

    public AmmoPouchSlotProvider(PackOutput output, ExistingFileHelper existingFileHelper,
                                 CompletableFuture<HolderLookup.Provider> registries) {
        super(GunMod.MOD_ID, output, existingFileHelper, registries);
    }

    @Override
    public void generate(HolderLookup.Provider registries, ExistingFileHelper existingFileHelper) {
        createSlot(SLOT)
                .size(1)
                .order(190)
                .icon(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "slot/empty_ammo_pouch_slot"))
                .addValidator(ResourceLocation.fromNamespaceAndPath("curios", "tag"));
        createEntities(SLOT).addPlayer().addSlots(SLOT);

        ICondition anyNetwork = new OrCondition(List.of(
                new ModLoadedCondition("ae2"), new ModLoadedCondition("refinedstorage")));
        createSlot(WIRELESS_SLOT)
                .size(1)
                .order(191)
                .icon(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "slot/empty_wireless_ammo_box_slot"))
                .addValidator(ResourceLocation.fromNamespaceAndPath("curios", "tag"))
                .addCondition(anyNetwork);
        createEntities(WIRELESS_SLOT).addPlayer().addSlots(WIRELESS_SLOT).addCondition(anyNetwork);
    }
}
