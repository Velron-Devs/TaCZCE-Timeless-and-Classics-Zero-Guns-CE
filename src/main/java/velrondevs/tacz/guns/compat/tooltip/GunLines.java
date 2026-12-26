package velrondevs.tacz.guns.compat.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.api.item.IGun;
import velrondevs.tacz.guns.api.item.attachment.AttachmentType;
import velrondevs.tacz.guns.config.GunToggleConfig;
import velrondevs.tacz.guns.util.AttachmentDataUtils;

import java.util.ArrayList;
import java.util.List;

/** Shared lines for the blocks that show an item. */
final class GunLines {
    private GunLines() {
    }

    /** The item with its name, marked when the gun is turned off in gun-toggle.toml. */
    static void item(OverlayLines lines, ItemStack stack) {
        Component name = stack.getHoverName();
        if (GunToggleConfig.isDisabled(stack)) {
            name = Component.empty().append(name).append(" ")
                    .append(Component.translatable("tacz.overlay.gun_disabled").withStyle(ChatFormatting.RED));
        }
        lines.item(stack, name);
    }

    /** Loaded ammo, and the installed attachments when details are requested. */
    static void details(OverlayLines lines, ItemStack stack, HolderLookup.Provider registries, boolean details) {
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) {
            return;
        }
        if (gun.useDummyAmmo(stack)) {
            lines.text(Component.translatable("tacz.overlay.virtual_ammo", gun.getDummyAmmoAmount(stack)));
        } else if (!gun.useInventoryAmmo(stack)) {
            TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).ifPresent(index -> {
                int loaded = gun.getCurrentAmmoCount(stack) + (gun.hasBulletInBarrel(stack) ? 1 : 0);
                int capacity = AttachmentDataUtils.getAmmoCountWithAttachment(stack, index.getGunData());
                lines.text(Component.translatable("tacz.overlay.ammo", loaded, capacity));
            });
        }
        if (!details) {
            return;
        }
        List<ItemStack> attachments = new ArrayList<>();
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE) {
                continue;
            }
            ItemStack attachment = gun.getAttachment(registries, stack, type);
            if (!attachment.isEmpty()) {
                attachments.add(attachment);
            }
        }
        if (!attachments.isEmpty()) {
            lines.icons(attachments);
        }
    }
}
