package velrondevs.tacz.guns.client.gui.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import velrondevs.tacz.guns.config.client.MainMenuStyle;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.fml.VersionChecker;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.loading.ClientModLoader;
import net.neoforged.neoforge.internal.BrandingControl;

import javax.annotation.Nullable;
import java.util.List;

import static velrondevs.tacz.guns.client.gui.menu.MainMenuController.Role;

/** Draws the custom title screen over the vanilla panorama. Everything is made of fills, text and gun textures. */
public final class MainMenuRenderer {
    private static final int OPAQUE = 0xFF000000;
    private static final ResourceLocation VERSION_CHECK_ICONS =
            ResourceLocation.fromNamespaceAndPath("neoforge", "textures/gui/version_check_icons.png");

    private record Skin(int fill, int hover, int border, int hoverBorder, int text, int hoverText, int accent) {
    }

    private static final Skin ARMORY = new Skin(0xE02A2118, 0xF0473622, 0xFF5E4A30, 0xFFE8A33D, 0xE8DCC4, 0xFFD27A, 0xFFE8A33D);
    private static final Skin BRIEFING = new Skin(0xC0071A14, 0xE0105038, 0xFF1F6B4C, 0xFF6DFFB0, 0xA8E8C8, 0xFFFFFF, 0xFF6DFFB0);
    private static final Skin RANGE = new Skin(0xFFF1E6CC, 0xFFFFF8E6, 0xFF8A6A45, 0xFFC0392B, 0x3A2B1C, 0xC0392B, 0xFFC0392B);

    private MainMenuRenderer() {
    }

    public static void render(TitleScreen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                              @Nullable SplashRenderer splash, @Nullable RealmsNotificationsScreen realms) {
        Font font = Minecraft.getInstance().font;
        int width = screen.width;
        int height = screen.height;
        MainMenuStyle style = MainMenuController.style();
        Skin skin = switch (style) {
            case ARMORY -> ARMORY;
            case BRIEFING -> BRIEFING;
            case RANGE -> RANGE;
        };

        int[] splashAt = switch (style) {
            case ARMORY -> armory(graphics, font, width, height);
            case BRIEFING -> briefing(graphics, font, width, height);
            case RANGE -> range(graphics, font, width, height);
        };

        for (Renderable renderable : screen.renderables) {
            // The vanilla render always runs: it updates the hover state and queues the tooltip
            renderable.render(graphics, mouseX, mouseY, partialTick);
            Role role = MainMenuController.roleOf(renderable);
            if (role != null && role.isSkinned() && renderable instanceof AbstractButton button && button.visible) {
                skin(graphics, font, button, skin, style);
                if (role == Role.MODS) {
                    updateIndicator(graphics, button);
                }
            }
        }

        if (splash != null && !Minecraft.getInstance().options.hideSplashTexts().get()) {
            graphics.pose().pushPose();
            // Vanilla places the splash at (width / 2 + 123, 69)
            graphics.pose().translate(splashAt[0] - (width / 2F + 123), splashAt[1] - 69, 0);
            splash.render(graphics, width, font, OPAQUE);
            graphics.pose().popPose();
        }

        ClientHooks.renderMainMenu(screen, graphics, font, width, height, OPAQUE);
        BrandingControl.forEachLine(true, true, (line, text) ->
                graphics.drawString(font, text, 2, height - (10 + line * (font.lineHeight + 1)), 0xFFFFFFFF));
        BrandingControl.forEachAboveCopyrightLine((line, text) ->
                graphics.drawString(font, text, width - font.width(text), height - (10 + (line + 1) * (font.lineHeight + 1)), 0xFFFFFFFF));

        AbstractWidget realmsButton = MainMenuController.widget(Role.REALMS);
        if (realms != null && realmsButton != null) {
            graphics.pose().pushPose();
            // The notification icons are drawn relative to where vanilla puts the Realms button
            graphics.pose().translate(realmsButton.getRight() - (width / 2 + 100), realmsButton.getY() - (height / 4 + 80), 0);
            RenderSystem.enableDepthTest();
            realms.render(graphics, mouseX, mouseY, partialTick);
            graphics.pose().popPose();
        }
    }

    private static void skin(GuiGraphics graphics, Font font, AbstractButton button, Skin skin, MainMenuStyle style) {
        int x = button.getX();
        int y = button.getY();
        int w = button.getWidth();
        int h = button.getHeight();
        boolean lit = button.active && button.isHoveredOrFocused();
        graphics.fill(x, y, x + w, y + h, lit ? skin.hover : skin.fill);
        graphics.renderOutline(x, y, w, h, lit ? skin.hoverBorder : skin.border);
        switch (style) {
            // Brass tag on the left edge
            case ARMORY -> graphics.fill(x + 1, y + 1, x + (lit ? 5 : 3), y + h - 1, skin.accent);
            // Targeting brackets on the corners
            case BRIEFING -> brackets(graphics, x - (lit ? 2 : 0), y - (lit ? 2 : 0), w + (lit ? 4 : 0), h + (lit ? 4 : 0), 4, skin.accent);
            // Underline, like a ticked entry on a score sheet
            case RANGE -> graphics.fill(x + 3, y + h - 3, x + (lit ? w - 3 : 9), y + h - 2, skin.accent);
        }
        int color = !button.active ? 0x7A7A7A : lit ? skin.hoverText : skin.text;
        if (style == MainMenuStyle.RANGE && font.width(button.getMessage()) <= w - 6) {
            // Dark text on paper reads better without the drop shadow
            graphics.drawString(font, button.getMessage(), x + (w - font.width(button.getMessage())) / 2, y + (h - 8) / 2, color, false);
        } else {
            button.renderString(graphics, font, color | OPAQUE);
        }
    }

    /** The mods button draws this itself, under the skin, so it has to be drawn again. */
    private static void updateIndicator(GuiGraphics graphics, AbstractButton button) {
        VersionChecker.Status status = ClientModLoader.checkForUpdates();
        if (status == null || !status.shouldDraw() || !FMLConfig.getBoolConfigValue(FMLConfig.ConfigValue.VERSION_CHECK)) {
            return;
        }
        int h = button.getHeight();
        int frame = status.isAnimated() && (System.currentTimeMillis() / 800 & 1) == 1 ? 8 : 0;
        graphics.blit(VERSION_CHECK_ICONS, button.getX() + button.getWidth() - (h / 2 + 4), button.getY() + (h / 2 - 4),
                status.getSheetOffset() * 8, frame, 8, 8, 64, 16);
    }

    // Armory: warm workshop light, a pegboard with the guns hanging from it

    private static int[] armory(GuiGraphics graphics, Font font, int width, int height) {
        int column = MainMenuLayout.armoryColumnWidth(width);
        int edge = column + 28;
        graphics.fillGradient(0, 0, width, height, 0x9012090A, 0xD0180E06);
        graphics.fill(0, 0, edge, height, 0xD0120D09);
        graphics.fill(edge, 0, edge + 2, height, 0xFFE8A33D);

        int top = MainMenuLayout.armoryTop(height);
        int titleY = Math.max(24, top - 34);
        fittedString(graphics, font, Component.translatable("gui.tacz.main_menu.title"), 14, titleY, column, 1.6F, 0xFFFFD27A, false);
        fittedString(graphics, font, Component.translatable("gui.tacz.main_menu.subtitle"), 14, titleY + 17, column, 1.0F, 0xFFB8A488, false);

        int left = edge + 12;
        int right = width - 10;
        int boardTop = 28;
        int boardBottom = height - 36;
        graphics.fill(left, boardTop, right, boardBottom, 0xC85A4028);
        graphics.renderOutline(left, boardTop, right - left, boardBottom - boardTop, 0xFF2A1B0E);
        for (int x = left + 8; x < right - 4; x += 12) {
            for (int y = boardTop + 8; y < boardBottom - 4; y += 12) {
                graphics.fill(x, y, x + 2, y + 2, 0xFF2A1B0E);
            }
        }

        List<MainMenuGunArt.Gun> guns = MainMenuGunArt.guns();
        if (!guns.isEmpty()) {
            int columns = right - left >= 300 ? 2 : 1;
            int cell = (right - left) / columns;
            int gunWidth = Math.min(cell - 20, 150) / 3 * 3;
            int rowHeight = gunWidth / 3 + 16;
            int rows = Math.max(1, (boardBottom - boardTop - 8) / rowHeight);
            int offsetY = boardTop + (boardBottom - boardTop - rows * rowHeight) / 2;
            // The rack is restocked every few seconds
            long page = Util.getMillis() / 8000;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < columns; col++) {
                    MainMenuGunArt.Gun gun = MainMenuGunArt.pick(guns, page * rows * columns + row * columns + col);
                    int x = left + col * cell + (cell - gunWidth) / 2;
                    int y = offsetY + row * rowHeight + 4;
                    int shelf = y + gunWidth / 3 + 1;
                    MainMenuGunArt.side(graphics, gun, x + 2, y + 2, gunWidth, 0x90000000);
                    MainMenuGunArt.side(graphics, gun, x, y, gunWidth, 0xFFF4E6CC);
                    graphics.fill(x + gunWidth / 5, shelf, x + gunWidth / 5 + 3, shelf + 4, 0xFFB0B0B0);
                    graphics.fill(x + gunWidth * 4 / 5, shelf, x + gunWidth * 4 / 5 + 3, shelf + 4, 0xFFB0B0B0);
                    graphics.drawCenteredString(font, gun.name(), x + gunWidth / 2, shelf + 4, 0xFFD8C090);
                }
            }
        }
        return new int[]{Math.min(column, 150), titleY + 24};
    }

    // Briefing: night vision console, radar and one weapon under inspection

    private static int[] briefing(GuiGraphics graphics, Font font, int width, int height) {
        long time = Util.getMillis();
        graphics.fillGradient(0, 0, width, height, 0xD8021410, 0xF0010806);
        for (int x = width / 2 % 24; x < width; x += 24) {
            graphics.fill(x, 0, x + 1, height, 0x182FFF9A);
        }
        for (int y = 0; y < height; y += 24) {
            graphics.fill(0, y, width, y + 1, 0x182FFF9A);
        }
        int scan = (int) (time / 18 % (height + 40)) - 40;
        graphics.fillGradient(0, scan, width, scan + 40, 0x002FFF9A, 0x282FFF9A);

        int centerX = width / 2;
        fittedString(graphics, font, Component.translatable("gui.tacz.main_menu.title"), centerX, 26, width - 16, 1.4F, 0xFF6DFFB0, true);
        fittedString(graphics, font, Component.translatable("gui.tacz.main_menu.subtitle"), centerX, 41, width - 16, 1.0F, 0xFF4FA882, true);

        int panelTop = 54;
        int panelBottom = MainMenuLayout.briefingTop(height) - 8;
        int space = panelBottom - panelTop;
        int middle = panelTop + space / 2;

        // Radar behind the weapon
        int radius = Math.max(20, Math.min(space, width / 3) / 2 + 12);
        ring(graphics, centerX, middle, radius, 0x602FFF9A);
        ring(graphics, centerX, middle, radius * 2 / 3, 0x402FFF9A);
        ring(graphics, centerX, middle, radius / 3, 0x402FFF9A);
        double sweep = time % 4000 / 4000D * Math.PI * 2;
        for (int trail = 0; trail < 10; trail++) {
            double angle = sweep - trail * 0.045;
            for (int r = 2; r < radius; r += 2) {
                int x = centerX + (int) (Math.cos(angle) * r);
                int y = middle + (int) (Math.sin(angle) * r);
                graphics.fill(x, y, x + 2, y + 2, (0x70 - trail * 10) << 24 | 0x2FFF9A);
            }
        }

        int gunWidth = Math.min(Math.min(width - 60, 240), (space - 14) * 3) / 3 * 3;
        List<MainMenuGunArt.Gun> guns = MainMenuGunArt.guns();
        if (!guns.isEmpty() && gunWidth >= 60) {
            long index = time / 4000;
            MainMenuGunArt.Gun gun = MainMenuGunArt.pick(guns, index);
            int x = centerX - gunWidth / 2;
            int y = middle - gunWidth / 6 - 5;
            MainMenuGunArt.side(graphics, gun, x, y, gunWidth, 0xFFB8FFD8);
            brackets(graphics, x - 6, y - 4, gunWidth + 12, gunWidth / 3 + 20, 8, 0xFF6DFFB0);
            graphics.drawCenteredString(font, Component.translatable("gui.tacz.main_menu.briefing.file", gun.name()),
                    centerX, y + gunWidth / 3 + 4, 0xFF6DFFB0);
            if (width >= 420) {
                int iconX = x - 56;
                graphics.fill(iconX, middle - 22, iconX + 40, middle + 18, 0x90071A14);
                graphics.renderOutline(iconX, middle - 22, 40, 40, 0xFF1F6B4C);
                MainMenuGunArt.icon(graphics, gun, iconX + 4, middle - 18, 32);
            }
        }

        int consoleWidth = MainMenuLayout.briefingWidth(width);
        int consoleX = (width - consoleWidth) / 2;
        int consoleTop = MainMenuLayout.briefingTop(height) - 6;
        graphics.fill(consoleX - 8, consoleTop, consoleX + consoleWidth + 8, consoleTop + 82, 0xB0010A07);
        graphics.fill(consoleX - 8, consoleTop, consoleX + consoleWidth + 8, consoleTop + 1, 0xFF6DFFB0);
        return new int[]{centerX + 90, 46};
    }

    // Range: daylight over the panorama, a paper target that keeps getting hit and a wooden bench

    private static int[] range(GuiGraphics graphics, Font font, int width, int height) {
        long time = Util.getMillis();
        graphics.fillGradient(0, 0, width, height / 2, 0x3087CEEB, 0x10FFFFFF);
        graphics.fillGradient(0, height / 2, width, height, 0x10FFFFFF, 0x70203010);

        int boardX = MainMenuLayout.rangeBoardX(width);
        int boardY = MainMenuLayout.rangeBoardY(height);
        int boardWidth = MainMenuLayout.rangeBoardWidth(width);
        int boardHeight = Math.min(204, height - boardY - 14);
        graphics.fill(boardX + 4, boardY + 4, boardX + boardWidth + 4, boardY + boardHeight + 4, 0x60000000);
        graphics.fill(boardX, boardY, boardX + boardWidth, boardY + boardHeight, 0xF0D9C49A);
        graphics.renderOutline(boardX, boardY, boardWidth, boardHeight, 0xFF5A4028);
        graphics.fill(boardX + boardWidth / 2 - 14, boardY - 3, boardX + boardWidth / 2 + 14, boardY + 5, 0xFF707880);
        Component header = Component.translatable("gui.tacz.main_menu.range.header");
        graphics.drawString(font, header, boardX + (boardWidth - font.width(header)) / 2, boardY + 9, 0x3A2B1C, false);

        int area = boardX - 8;
        int titleCenter = area / 2 + 4;
        fittedString(graphics, font, Component.translatable("gui.tacz.main_menu.title"), titleCenter, 28, area - 8, 1.6F, 0xFFFFFFFF, true);
        fittedString(graphics, font, Component.translatable("gui.tacz.main_menu.subtitle"), titleCenter, 45, area - 8, 1.0F, 0xFFFFE9B0, true);

        int benchTop = height - 76;
        int radius = Mth.clamp(Math.min(area / 2 - 12, (benchTop - 64) / 2), 12, 70);
        int targetY = 60 + (benchTop - 60) / 2;
        graphics.fill(titleCenter - 3, targetY, titleCenter + 3, benchTop, 0xFF5A4028);
        int[] rings = {0xFFF4EEDC, 0xFF2B2B2B, 0xFFF4EEDC, 0xFF2B2B2B, 0xFFC0392B};
        for (int i = 0; i < rings.length; i++) {
            disc(graphics, titleCenter, targetY, radius * (rings.length - i) / rings.length, rings[i]);
        }
        // A new hole every 700 ms, the sheet is changed after eight
        long shot = time / 700;
        for (long i = shot - shot % 8; i <= shot; i++) {
            long seed = i * 0x9E3779B97F4A7C15L;
            double angle = (seed >>> 40 & 1023) / 1023D * Math.PI * 2;
            double reach = (seed >>> 20 & 1023) / 1023D * radius * 0.8;
            int x = titleCenter + (int) (Math.cos(angle) * reach);
            int y = targetY + (int) (Math.sin(angle) * reach);
            disc(graphics, x, y, 3, 0xFFB09870);
            disc(graphics, x, y, 2, 0xFF100C08);
            if (i == shot && time % 700 < 90) {
                graphics.fill(x - 6, y, x + 7, y + 1, 0xFFFFE070);
                graphics.fill(x, y - 6, x + 1, y + 7, 0xFFFFE070);
            }
        }

        graphics.fill(0, benchTop, area, benchTop + 6, 0xFFB08050);
        graphics.fill(0, benchTop + 6, area, benchTop + 36, 0xE06E4A2A);
        List<MainMenuGunArt.Gun> guns = MainMenuGunArt.guns();
        if (!guns.isEmpty()) {
            int count = Math.max(1, (area - 8) / 40);
            int start = (area - count * 40) / 2;
            for (int i = 0; i < count; i++) {
                MainMenuGunArt.icon(graphics, MainMenuGunArt.pick(guns, i + 3), start + i * 40 + 4, benchTop - 14, 32);
            }
        }
        return new int[]{titleCenter + Math.min(70, area / 2 - 20), 54};
    }

    /** Text scaled up to the wanted size, or down until it fits in the given width. */
    private static void fittedString(GuiGraphics graphics, Font font, Component text, int x, int y, int maxWidth,
                                     float scale, int color, boolean centered) {
        float fitted = Math.min(scale, maxWidth / (float) font.width(text));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(fitted, fitted, 1);
        graphics.drawString(font, text, centered ? -font.width(text) / 2 : 0, 0, color);
        graphics.pose().popPose();
    }

    private static void brackets(GuiGraphics graphics, int x, int y, int w, int h, int length, int color) {
        graphics.fill(x, y, x + length, y + 1, color);
        graphics.fill(x, y, x + 1, y + length, color);
        graphics.fill(x + w - length, y, x + w, y + 1, color);
        graphics.fill(x + w - 1, y, x + w, y + length, color);
        graphics.fill(x, y + h - 1, x + length, y + h, color);
        graphics.fill(x, y + h - length, x + 1, y + h, color);
        graphics.fill(x + w - length, y + h - 1, x + w, y + h, color);
        graphics.fill(x + w - 1, y + h - length, x + w, y + h, color);
    }

    private static void disc(GuiGraphics graphics, int centerX, int centerY, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int dx = (int) Math.sqrt((radius + 0.5) * (radius + 0.5) - dy * dy);
            graphics.fill(centerX - dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
        }
    }

    private static void ring(GuiGraphics graphics, int centerX, int centerY, int radius, int color) {
        int steps = radius * 6;
        for (int i = 0; i < steps; i++) {
            double angle = i * Math.PI * 2 / steps;
            int x = centerX + (int) Math.round(Math.cos(angle) * radius);
            int y = centerY + (int) Math.round(Math.sin(angle) * radius);
            graphics.fill(x, y, x + 1, y + 1, color);
        }
    }
}
