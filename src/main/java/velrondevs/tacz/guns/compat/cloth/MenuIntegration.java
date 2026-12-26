package velrondevs.tacz.guns.compat.cloth;

import velrondevs.tacz.guns.compat.cloth.client.*;
import velrondevs.tacz.guns.compat.cloth.common.AmmoClothConfig;
import velrondevs.tacz.guns.compat.cloth.common.GunClothConfig;
import velrondevs.tacz.guns.compat.cloth.common.OtherClothConfig;
import velrondevs.tacz.guns.config.ClientConfig;
import velrondevs.tacz.guns.config.CommonConfig;
import velrondevs.tacz.guns.config.PreLoadConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.IExtensionPoint;

import javax.annotation.Nullable;

public class MenuIntegration implements IExtensionPoint {
    public static ConfigBuilder getConfigBuilder() {
        ConfigBuilder root = ConfigBuilder.create().setTitle(Component.literal("Timeless and Classics Guns"));
        root.setSavingRunnable(() -> {
            CommonConfig.COMMON_CONFIG_SPEC.save();
            ClientConfig.CLIENT_CONFIG_SPEC.save();
        });
        root.setGlobalized(true);
        root.setGlobalizedExpanded(false);
        root.setSavingRunnable(() -> {
            if (ClientConfig.CLIENT_CONFIG_SPEC != null) {
                ClientConfig.CLIENT_CONFIG_SPEC.save();
            }
            if (CommonConfig.COMMON_CONFIG_SPEC != null) {
                CommonConfig.COMMON_CONFIG_SPEC.save();
            }
            PreLoadConfig.save();
        });
        ConfigEntryBuilder entryBuilder = root.entryBuilder();

        KeyClothConfig.init(root, entryBuilder);
        RenderClothConfig.init(root, entryBuilder);
        ResourceClothConfig.init(root, entryBuilder);
        SoundClothConfig.init(root, entryBuilder);
        ZoomClothConfig.init(root, entryBuilder);
        MainMenuClothConfig.init(root, entryBuilder);

        GunClothConfig.init(root, entryBuilder);
        AmmoClothConfig.init(root, entryBuilder);
        OtherClothConfig.init(root, entryBuilder);

        return root;
    }

    public static Screen getConfigScreen(@Nullable Screen parent) {
        return MenuIntegration.getConfigBuilder().setParentScreen(parent).build();
    }
}
