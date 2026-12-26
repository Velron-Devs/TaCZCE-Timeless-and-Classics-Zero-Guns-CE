package velrondevs.tacz.guns.compat.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;
import velrondevs.tacz.guns.compat.tooltip.OverlayLines;

import java.util.List;

record JadeLines(ITooltip tooltip) implements OverlayLines {
    @Override
    public void text(Component line) {
        tooltip.add(line);
    }

    @Override
    public void item(ItemStack stack, Component text) {
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.smallItem(stack));
        tooltip.append(helper.text(text));
    }

    @Override
    public void icons(List<ItemStack> stacks) {
        List<IElement> elements = stacks.stream().map(IElementHelper.get()::smallItem).toList();
        tooltip.add(elements);
    }
}
