package velrondevs.tacz.guns.compat.sophisticated;

import velrondevs.tacz.guns.ammo.external.ExternalAmmoSources;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The only door to the Sophisticated classes. Its signatures must not mention them, so that the
 * game loads without those mods.
 */
public final class SophisticatedSetup {
    private static final boolean CORE = ModList.get().isLoaded("sophisticatedcore");
    private static final boolean BACKPACKS = CORE && ModList.get().isLoaded("sophisticatedbackpacks");
    private static final boolean STORAGE = CORE && ModList.get().isLoaded("sophisticatedstorage");

    private SophisticatedSetup() {
    }

    public static void register(DeferredRegister.Items items) {
        if (!BACKPACKS && !STORAGE) {
            return;
        }
        GunLinkUpgradeItem.register(items);
        if (BACKPACKS) {
            ExternalAmmoSources.register(new BackpackAmmoSource());
        }
        if (STORAGE) {
            ExternalAmmoSources.register(new LinkedStorageAmmoSource());
        }
    }

    public static InteractionResult tryLinkStorage(ItemStack pouch, UseOnContext context) {
        return STORAGE ? LinkedStorageAmmoSource.tryLink(pouch, context) : InteractionResult.PASS;
    }
}
