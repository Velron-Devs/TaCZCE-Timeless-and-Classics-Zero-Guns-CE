package velrondevs.tacz.guns.client.gui.menu;

import velrondevs.tacz.guns.config.client.MainMenuStyle;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Mth;

import java.util.List;

import static velrondevs.tacz.guns.client.gui.menu.MainMenuController.Role;
import static velrondevs.tacz.guns.client.gui.menu.MainMenuController.widget;

/** Positions of the title screen widgets in every style. All of them fit in the smallest GUI (320x240). */
final class MainMenuLayout {
    private MainMenuLayout() {
    }

    static void apply(MainMenuStyle style, int width, int height, List<AbstractWidget> extras) {
        switch (style) {
            case ARMORY -> armory(width, height);
            case BRIEFING -> briefing(width, height);
            case RANGE -> range(width, height);
        }
        place(widget(Role.DISABLE), width - 56, 4, 52, 16);
        place(widget(Role.STYLE), width - 56 - 108, 4, 104, 16);
        AbstractWidget copyright = widget(Role.COPYRIGHT);
        if (copyright != null) {
            copyright.setPosition(width - copyright.getWidth() - 2, height - 10);
        }
        tray(extras, width - 56 - 108 - 8);
    }

    /** Buttons of other mods go in rows at the top left, keeping their own size. */
    private static void tray(List<AbstractWidget> extras, int right) {
        int x = 4;
        int y = 4;
        int rowHeight = 0;
        for (AbstractWidget extra : extras) {
            if (x > 4 && x + extra.getWidth() > right) {
                x = 4;
                y += rowHeight + 2;
                rowHeight = 0;
            }
            extra.setPosition(x, y);
            x += extra.getWidth() + 2;
            rowHeight = Math.max(rowHeight, extra.getHeight());
        }
    }

    // Armory: a single column on the left, the gun rack takes the right side

    static int armoryColumnWidth(int width) {
        return Mth.clamp(width * 2 / 5, 130, 190);
    }

    static int armoryTop(int height) {
        return Math.max(64, height / 2 - 62);
    }

    private static void armory(int width, int height) {
        int x = 14;
        int w = armoryColumnWidth(width);
        int y = armoryTop(height);
        y = stack(x, y, w, 20, 3, Role.SINGLEPLAYER, Role.MULTIPLAYER, Role.REALMS, Role.PLAY_DEMO, Role.RESET_DEMO, Role.MODS);
        y += 4;
        int half = (w - 4) / 2;
        place(widget(Role.OPTIONS), x, y, half, 20);
        place(widget(Role.QUIT), x + w - half, y, half, 20);
        y += 23;
        place(widget(Role.LANGUAGE), x, y, 20, 20);
        place(widget(Role.ACCESSIBILITY), x + 24, y, 20, 20);
    }

    // Briefing: a command console along the bottom, the featured weapon in the middle

    static int briefingWidth(int width) {
        return Math.min(width - 24, 340);
    }

    static int briefingTop(int height) {
        return height - 112;
    }

    private static void briefing(int width, int height) {
        int w = briefingWidth(width);
        int x = (width - w) / 2;
        int y = briefingTop(height);
        int half = (w - 4) / 2;
        boolean demo = widget(Role.PLAY_DEMO) != null;
        place(widget(demo ? Role.PLAY_DEMO : Role.SINGLEPLAYER), x, y, half, 24);
        place(widget(demo ? Role.RESET_DEMO : Role.MULTIPLAYER), x + w - half, y, half, 24);
        y += 27;
        AbstractWidget realms = widget(Role.REALMS);
        AbstractWidget mods = widget(Role.MODS);
        if (realms != null && mods != null) {
            place(realms, x, y, half, 20);
            place(mods, x + w - half, y, half, 20);
        } else {
            place(realms != null ? realms : mods, x, y, w, 20);
        }
        y += 23;
        place(widget(Role.LANGUAGE), x, y, 20, 20);
        place(widget(Role.ACCESSIBILITY), x + w - 20, y, 20, 20);
        int inner = w - 48;
        int small = (inner - 4) / 2;
        place(widget(Role.OPTIONS), x + 24, y, small, 20);
        place(widget(Role.QUIT), x + 24 + inner - small, y, small, 20);
    }

    // Range: a score board on the right, the target and the bench on the left

    static int rangeBoardWidth(int width) {
        return Mth.clamp(width * 2 / 5, 136, 180);
    }

    static int rangeBoardX(int width) {
        return width - rangeBoardWidth(width) - 14;
    }

    static int rangeBoardY(int height) {
        return Math.max(24, (height - 204) / 2);
    }

    private static void range(int width, int height) {
        int x = rangeBoardX(width) + 8;
        int w = rangeBoardWidth(width) - 16;
        int y = rangeBoardY(height) + 22;
        y = stack(x, y, w, 20, 2, Role.SINGLEPLAYER, Role.MULTIPLAYER, Role.REALMS, Role.PLAY_DEMO, Role.RESET_DEMO,
                Role.MODS, Role.OPTIONS, Role.QUIT);
        y += 2;
        place(widget(Role.LANGUAGE), x + w / 2 - 22, y, 20, 20);
        place(widget(Role.ACCESSIBILITY), x + w / 2 + 2, y, 20, 20);
    }

    private static int stack(int x, int y, int w, int h, int gap, Role... roles) {
        for (Role role : roles) {
            AbstractWidget widget = widget(role);
            if (widget != null) {
                place(widget, x, y, w, h);
                y += h + gap;
            }
        }
        return y;
    }

    private static void place(AbstractWidget widget, int x, int y, int w, int h) {
        if (widget != null) {
            widget.setSize(w, h);
            widget.setPosition(x, y);
        }
    }
}
