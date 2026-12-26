package velrondevs.tacz.guns.ammo.client;

import velrondevs.tacz.guns.ammo.pouch.AmmoPouchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class AmmoPouchScreen extends AbstractContainerScreen<AmmoPouchMenu> {
    private static final ResourceLocation CONTAINER = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    public AmmoPouchScreen(AmmoPouchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 114 + AmmoPouchMenu.ROWS * 18;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int pouchHeight = AmmoPouchMenu.ROWS * 18 + 17;
        graphics.blit(CONTAINER, leftPos, topPos, 0, 0, imageWidth, pouchHeight);
        graphics.blit(CONTAINER, leftPos, topPos + pouchHeight, 0, 126, imageWidth, 96);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
