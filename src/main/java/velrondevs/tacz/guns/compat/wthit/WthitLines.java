package velrondevs.tacz.guns.compat.wthit;

import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.ITooltipLine;
import mcp.mobius.waila.api.component.ItemComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import velrondevs.tacz.guns.compat.tooltip.OverlayLines;

import java.util.List;

record WthitLines(ITooltip tooltip) implements OverlayLines {
    @Override
    public void text(Component line) {
        tooltip.addLine(line);
    }

    @Override
    public void item(ItemStack stack, Component text) {
        tooltip.addLine().with(new ItemComponent(stack)).with(text);
    }

    @Override
    public void icons(List<ItemStack> stacks) {
        ITooltipLine line = tooltip.addLine();
        stacks.forEach(stack -> line.with(new ItemComponent(stack)));
    }
}
