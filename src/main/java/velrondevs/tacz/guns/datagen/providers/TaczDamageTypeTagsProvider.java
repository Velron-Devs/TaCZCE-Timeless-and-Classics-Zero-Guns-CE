package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.init.ModDamageTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TaczDamageTypeTagsProvider extends DamageTypeTagsProvider {
    public TaczDamageTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                      ExistingFileHelper existingFileHelper) {
        super(output, registries, GunMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(DamageTypeTags.BYPASSES_ARMOR)
                .add(ModDamageTypes.BULLET_IGNORE_ARMOR, ModDamageTypes.BULLET_VOID_IGNORE_ARMOR);
        tag(DamageTypeTags.BYPASSES_INVULNERABILITY)
                .add(ModDamageTypes.BULLET_VOID, ModDamageTypes.BULLET_VOID_IGNORE_ARMOR);
        tag(ModDamageTypes.BULLETS_TAG).add(ModDamageTypes.BULLET, ModDamageTypes.BULLET_IGNORE_ARMOR,
                ModDamageTypes.BULLET_VOID, ModDamageTypes.BULLET_VOID_IGNORE_ARMOR);
    }
}
