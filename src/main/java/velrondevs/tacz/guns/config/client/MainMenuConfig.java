package velrondevs.tacz.guns.config.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MainMenuConfig {
    public static ModConfigSpec.BooleanValue ENABLE_CUSTOM_MAIN_MENU;
    public static ModConfigSpec.EnumValue<MainMenuStyle> MAIN_MENU_STYLE;

    public static void init(ModConfigSpec.Builder builder) {
        builder.push("MainMenu");

        builder.comment("Replace the look of the title screen with a gun themed one. When false, the vanilla title screen is shown");
        ENABLE_CUSTOM_MAIN_MENU = builder.define("EnableCustomMainMenu", true);

        builder.comment("Style of the custom title screen");
        MAIN_MENU_STYLE = builder.defineEnum("MainMenuStyle", MainMenuStyle.ARMORY);

        builder.pop();
    }
}
