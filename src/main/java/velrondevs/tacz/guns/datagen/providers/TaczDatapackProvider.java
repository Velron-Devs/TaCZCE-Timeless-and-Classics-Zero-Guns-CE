package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.init.ModDamageTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Damage types and painting variants. */
public class TaczDatapackProvider extends DatapackBuiltinEntriesProvider {
    public static final ResourceKey<PaintingVariant> BLOOD_STRIKE_1 = ResourceKey.create(Registries.PAINTING_VARIANT,
            ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "blood_strike_1"));

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE, context -> {
                for (ResourceKey<DamageType> key : List.of(ModDamageTypes.BULLET, ModDamageTypes.BULLET_IGNORE_ARMOR,
                        ModDamageTypes.BULLET_VOID, ModDamageTypes.BULLET_VOID_IGNORE_ARMOR)) {
                    context.register(key, new DamageType("tacz.bullet", DamageScaling.NEVER, 0.05F));
                }
            })
            .add(Registries.PAINTING_VARIANT, context -> context.register(BLOOD_STRIKE_1,
                    new PaintingVariant(2, 2, BLOOD_STRIKE_1.location())));

    public TaczDatapackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(GunMod.MOD_ID));
    }
}
