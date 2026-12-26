package velrondevs.tacz.guns.compat.rei;

import velrondevs.tacz.guns.api.item.IAmmo;
import velrondevs.tacz.guns.api.item.IAmmoBox;
import velrondevs.tacz.guns.api.item.IAttachment;
import velrondevs.tacz.guns.api.item.IBlock;
import velrondevs.tacz.guns.api.item.IGun;
import velrondevs.tacz.guns.api.item.gun.GunItemManager;
import velrondevs.tacz.guns.init.ModItems;
import me.shedaniel.rei.api.common.entry.comparison.EntryComparator;
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry;
import me.shedaniel.rei.api.common.plugins.REIServerPlugin;
import me.shedaniel.rei.forge.REIPluginCommon;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

/**
 * Item variants, matching the JEI subtype interpreters.
 */
@REIPluginCommon
public class GunModReiCommonPlugin implements REIServerPlugin {
    @Override
    public void registerItemComparators(ItemComparatorRegistry registry) {
        registry.register(by(stack -> stack.getItem() instanceof IAmmo ammo
                ? ammo.getAmmoId(stack).toString() : ""), ModItems.AMMO.get());
        registry.register(by(stack -> stack.getItem() instanceof IAttachment attachment
                ? attachment.getAttachmentId(stack).toString() : ""), ModItems.ATTACHMENT.get());
        registry.register(by(GunModReiCommonPlugin::ammoBoxVariant), ModItems.AMMO_BOX.get());

        EntryComparator<ItemStack> table = by(stack -> stack.getItem() instanceof IBlock block
                ? block.getBlockId(stack).toString() : "");
        registry.register(table, ModItems.WORKBENCH_111.get());
        registry.register(table, ModItems.WORKBENCH_121.get());
        registry.register(table, ModItems.WORKBENCH_211.get());

        EntryComparator<ItemStack> gun = by(stack -> stack.getItem() instanceof IGun iGun
                ? iGun.getGunId(stack).toString() : "");
        GunItemManager.getAllGunItems().forEach(item -> registry.register(gun, item.get()));
    }

    private static EntryComparator<ItemStack> by(Function<ItemStack, String> identifier) {
        return (context, stack) -> identifier.apply(stack).hashCode();
    }

    private static String ammoBoxVariant(ItemStack stack) {
        if (stack.getItem() instanceof IAmmoBox ammoBox) {
            if (ammoBox.isAllTypeCreative(stack)) {
                return "all_type_creative";
            }
            if (ammoBox.isCreative(stack)) {
                return "creative";
            }
            return "level_" + ammoBox.getAmmoLevel(stack);
        }
        return "";
    }
}
