package velrondevs.tacz.guns.compat.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Where the lines go; implemented once for Jade and once for WTHIT. */
public interface OverlayLines {
    void text(Component line);

    /** A small item icon followed by a text. */
    void item(ItemStack stack, Component text);

    /** A row of item icons. */
    void icons(List<ItemStack> stacks);
}
