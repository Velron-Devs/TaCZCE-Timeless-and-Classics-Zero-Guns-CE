package velrondevs.tacz.guns.compat.cloth.client;

import velrondevs.tacz.guns.config.client.MainMenuConfig;
import velrondevs.tacz.guns.config.client.MainMenuStyle;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class MainMenuClothConfig {
    public static void init(ConfigBuilder root, ConfigEntryBuilder entryBuilder) {
        ConfigCategory menu = root.getOrCreateCategory(Component.translatable("config.tacz.client.main_menu"));

        menu.addEntry(entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.main_menu.enable"), MainMenuConfig.ENABLE_CUSTOM_MAIN_MENU.get())
                .setDefaultValue(true).setTooltip(Component.translatable("config.tacz.client.main_menu.enable.desc"))
                .setSaveConsumer(value -> {
                    MainMenuConfig.ENABLE_CUSTOM_MAIN_MENU.set(value);
                    MainMenuConfig.ENABLE_CUSTOM_MAIN_MENU.save();
                }).build());

        menu.addEntry(entryBuilder.startEnumSelector(Component.translatable("config.tacz.client.main_menu.style"), MainMenuStyle.class, MainMenuConfig.MAIN_MENU_STYLE.get())
                .setDefaultValue(MainMenuStyle.ARMORY).setTooltip(Component.translatable("config.tacz.client.main_menu.style.desc"))
                .setEnumNameProvider(value -> Component.translatable(((MainMenuStyle) value).translationKey()))
                .setSaveConsumer(value -> {
                    MainMenuConfig.MAIN_MENU_STYLE.set(value);
                    MainMenuConfig.MAIN_MENU_STYLE.save();
                }).build());
    }
}
