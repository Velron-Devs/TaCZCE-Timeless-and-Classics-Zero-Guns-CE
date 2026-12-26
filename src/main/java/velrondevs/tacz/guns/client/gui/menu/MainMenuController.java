package velrondevs.tacz.guns.client.gui.menu;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.config.ClientConfig;
import velrondevs.tacz.guns.config.client.MainMenuConfig;
import velrondevs.tacz.guns.config.client.MainMenuStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Rearranges the widgets of the vanilla title screen into the selected style. Nothing is removed or
 * replaced: the vanilla buttons and the ones added by other mods only change position and size.
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = GunMod.MOD_ID)
public final class MainMenuController {
    /** Mods that build their own title screen on top of the vanilla class. */
    private static final String[] MENU_MODS = {"fancymenu"};

    private static WeakReference<TitleScreen> customized = new WeakReference<>(null);
    private static final Map<Role, AbstractWidget> WIDGETS = new EnumMap<>(Role.class);

    enum Role {
        SINGLEPLAYER("menu.singleplayer"),
        MULTIPLAYER("menu.multiplayer"),
        REALMS("menu.online"),
        PLAY_DEMO("menu.playdemo"),
        RESET_DEMO("menu.resetdemo"),
        MODS("fml.menu.mods"),
        OPTIONS("menu.options"),
        QUIT("menu.quit"),
        LANGUAGE("options.language"),
        ACCESSIBILITY("options.accessibility"),
        COPYRIGHT("title.credits"),
        STYLE(null),
        DISABLE(null);

        private final String key;

        Role(String key) {
            this.key = key;
        }

        /** Icon buttons and the credits link keep their vanilla look. */
        boolean isSkinned() {
            return this != LANGUAGE && this != ACCESSIBILITY && this != COPYRIGHT;
        }
    }

    private MainMenuController() {
    }

    public static boolean isCustomized(TitleScreen screen) {
        return customized.get() == screen;
    }

    static MainMenuStyle style() {
        return MainMenuConfig.MAIN_MENU_STYLE.get();
    }

    static AbstractWidget widget(Role role) {
        return WIDGETS.get(role);
    }

    static Role roleOf(Object widget) {
        for (Map.Entry<Role, AbstractWidget> entry : WIDGETS.entrySet()) {
            if (entry.getValue() == widget) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static boolean canTakeOver(Screen screen) {
        // A subclass or a different screen means another mod owns the title screen
        if (screen.getClass() != TitleScreen.class || !ClientConfig.CLIENT_CONFIG_SPEC.isLoaded()) {
            return false;
        }
        for (String modId : MENU_MODS) {
            if (ModList.get().isLoaded(modId)) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof TitleScreen title)) {
            return;
        }
        customized = new WeakReference<>(null);
        WIDGETS.clear();
        if (!canTakeOver(screen)) {
            return;
        }
        if (!MainMenuConfig.ENABLE_CUSTOM_MAIN_MENU.get()) {
            Button enable = Button.builder(Component.translatable("gui.tacz.main_menu.enable"), button -> setEnabled(screen, true))
                    .tooltip(Tooltip.create(Component.translatable("gui.tacz.main_menu.enable.tooltip")))
                    .bounds(4, 4, 72, 16)
                    .build();
            event.addListener(enable);
            return;
        }

        List<AbstractWidget> extras = new ArrayList<>();
        for (GuiEventListener listener : event.getListenersList()) {
            if (listener instanceof AbstractWidget widget && widget.visible) {
                Role role = identify(widget);
                if (role != null && !WIDGETS.containsKey(role)) {
                    WIDGETS.put(role, widget);
                } else {
                    extras.add(widget);
                }
            }
        }
        // Without the basic buttons this is not the menu we know, leave it alone
        boolean canPlay = WIDGETS.containsKey(Role.SINGLEPLAYER) || WIDGETS.containsKey(Role.PLAY_DEMO);
        if (!canPlay || !WIDGETS.containsKey(Role.OPTIONS) || !WIDGETS.containsKey(Role.QUIT)) {
            WIDGETS.clear();
            return;
        }

        Button style = Button.builder(Component.translatable("gui.tacz.main_menu.style", Component.translatable(style().translationKey())),
                        button -> cycleStyle(screen))
                .bounds(0, 0, 104, 16)
                .build();
        Button disable = Button.builder(Component.translatable("gui.tacz.main_menu.disable"), button -> setEnabled(screen, false))
                .tooltip(Tooltip.create(Component.translatable("gui.tacz.main_menu.disable.tooltip")))
                .bounds(0, 0, 52, 16)
                .build();
        event.addListener(style);
        event.addListener(disable);
        WIDGETS.put(Role.STYLE, style);
        WIDGETS.put(Role.DISABLE, disable);

        MainMenuLayout.apply(style(), screen.width, screen.height, extras);
        customized = new WeakReference<>(title);
    }

    private static Role identify(AbstractWidget widget) {
        if (widget.getMessage().getContents() instanceof TranslatableContents contents) {
            for (Role role : Role.values()) {
                if (contents.getKey().equals(role.key)) {
                    return role;
                }
            }
        }
        return null;
    }

    private static void cycleStyle(Screen screen) {
        MainMenuConfig.MAIN_MENU_STYLE.set(style().next());
        MainMenuConfig.MAIN_MENU_STYLE.save();
        rebuild(screen);
    }

    private static void setEnabled(Screen screen, boolean enabled) {
        MainMenuConfig.ENABLE_CUSTOM_MAIN_MENU.set(enabled);
        MainMenuConfig.ENABLE_CUSTOM_MAIN_MENU.save();
        rebuild(screen);
    }

    /** Runs the screen initialization again, so vanilla and other mods place their widgets from scratch. */
    private static void rebuild(Screen screen) {
        screen.resize(Minecraft.getInstance(), screen.width, screen.height);
    }
}
