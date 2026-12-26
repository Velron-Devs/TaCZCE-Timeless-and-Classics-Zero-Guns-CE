package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TaczEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public TaczEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                      ExistingFileHelper existingFileHelper) {
        super(output, registries, GunMod.MOD_ID, existingFileHelper);
    }

    private static TagKey<EntityType<?>> tacz(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, path));
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(tacz("interact_key/blacklist"));
        tag(tacz("interact_key/whitelist")).add(EntityType.CAMEL, EntityType.MINECART, EntityType.CHEST_MINECART,
                EntityType.ITEM_FRAME, EntityType.GLOW_ITEM_FRAME, EntityType.INTERACTION, EntityType.BOAT,
                EntityType.CHEST_BOAT, EntityType.MULE, EntityType.VILLAGER, EntityType.WANDERING_TRADER,
                EntityType.HORSE);
        tag(tacz("pretend_melee_damage_on"));
        tag(tacz("thermal_imaging/blacklist")).add(EntityType.ARMOR_STAND);
        tag(tacz("thermal_imaging/whitelist"));
        tag(tacz("use_magic_damage_on")).add(EntityType.ENDERMAN);
        tag(tacz("use_void_damage_on"));
    }
}
