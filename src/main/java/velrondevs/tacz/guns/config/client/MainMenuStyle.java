package velrondevs.tacz.guns.config.client;

/** The custom title screen layouts, in the order the menu button cycles through them. */
public enum MainMenuStyle {
    ARMORY,
    BRIEFING,
    RANGE;

    public MainMenuStyle next() {
        MainMenuStyle[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public String translationKey() {
        return "gui.tacz.main_menu.style." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
