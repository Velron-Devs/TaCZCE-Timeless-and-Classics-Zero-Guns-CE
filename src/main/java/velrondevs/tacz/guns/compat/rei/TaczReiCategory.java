package velrondevs.tacz.guns.compat.rei;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TaczReiCategory implements DisplayCategory<TaczReiDisplay> {
    public enum Layout {
        GUN_SMITH_TABLE(184, 50),
        ATTACHMENT_QUERY(170, 154),
        GUN_ATTACHMENT_QUERY(170, 164),
        GUN_AMMO_QUERY(170, 66),
        AMMO_QUERY(170, 164);

        private final int width;
        private final int height;

        Layout(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    private static final int PADDING = 4;
    private static final int COLUMNS = 9;
    private final CategoryIdentifier<TaczReiDisplay> id;
    private final Layout layout;
    private final Renderer icon;
    private final Component title;

    public TaczReiCategory(CategoryIdentifier<TaczReiDisplay> id, Layout layout, ItemStack icon, Component title) {
        this.id = id;
        this.layout = layout;
        this.icon = EntryStacks.of(icon);
        this.title = title;
    }

    @Override
    public CategoryIdentifier<? extends TaczReiDisplay> getCategoryIdentifier() {
        return id;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public Renderer getIcon() {
        return icon;
    }

    @Override
    public int getDisplayWidth(TaczReiDisplay display) {
        return layout.width;
    }

    @Override
    public int getDisplayHeight() {
        return layout.height;
    }

    @Override
    public List<Widget> setupDisplay(TaczReiDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        int left = bounds.x + PADDING;
        int top = bounds.y + PADDING;
        switch (layout) {
            case GUN_SMITH_TABLE -> addGunSmithTable(widgets, display, left, top);
            case ATTACHMENT_QUERY -> {
                addOutput(widgets, display, left + 72, top);
                addGrid(widgets, display, left, top + 20);
                if (display.footer() != null) {
                    widgets.add(label(left + 128, top + 134, display.footer()).leftAligned());
                }
            }
            case GUN_ATTACHMENT_QUERY, AMMO_QUERY -> {
                addOutput(widgets, display, left + 73, top + 1);
                addCenteredText(widgets, display.header(), bounds, top + 22);
                addGrid(widgets, display, left + 1, top + 35);
                addCenteredText(widgets, display.footer(), bounds, top + 145);
            }
            case GUN_AMMO_QUERY -> {
                addOutput(widgets, display, left + 73, top + 1);
                addCenteredText(widgets, display.header(), bounds, top + 24);
                addGrid(widgets, display, left + 73, top + 39);
            }
        }
        return widgets;
    }

    private void addGunSmithTable(List<Widget> widgets, TaczReiDisplay display, int left, int top) {
        addOutput(widgets, display, left + 1, top + 13);
        widgets.add(Widgets.createArrow(new Point(left + 24, top + 12)));
        int size = display.inputs().size();
        for (int i = 0; i < size; i++) {
            // One row up to six ingredients, two rows otherwise.
            int x = left + 53 + 20 * (i % 6);
            int y = size < 7 ? top + 13 : top + 3 + 20 * (i / 6);
            widgets.add(Widgets.createSlot(new Point(x, y)).entries(display.inputs().get(i)).markInput());
        }
    }

    private static void addGrid(List<Widget> widgets, TaczReiDisplay display, int left, int top) {
        for (int i = 0; i < display.inputs().size(); i++) {
            Point point = new Point(left + i % COLUMNS * 18, top + i / COLUMNS * 18);
            widgets.add(Widgets.createSlot(point).entries(display.inputs().get(i)).markInput());
        }
    }

    private static void addOutput(List<Widget> widgets, TaczReiDisplay display, int x, int y) {
        widgets.add(Widgets.createSlot(new Point(x, y)).entries(display.output()).markOutput());
    }

    private static void addCenteredText(List<Widget> widgets, Component text, Rectangle bounds, int y) {
        if (text != null) {
            widgets.add(label(bounds.getCenterX(), y, text).centered());
        }
    }

    private static me.shedaniel.rei.api.client.gui.widgets.Label label(int x, int y, Component text) {
        return Widgets.createLabel(new Point(x, y), text).noShadow().color(0xFF555555, 0xFFBBBBBB);
    }
}
