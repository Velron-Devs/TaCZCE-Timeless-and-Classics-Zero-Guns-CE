package velrondevs.tacz.guns.client.gui.compat;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import velrondevs.tacz.guns.compat.cloth.MenuIntegration;
import velrondevs.tacz.guns.init.CompatRegistry;

import javax.annotation.Nullable;

/** The config screen of the mod: Cloth Config when installed, NeoForge's own screen otherwise. */
public final class ConfigScreens {
    private ConfigScreens() {
    }

    public static Screen create(ModContainer container, @Nullable Screen parent) {
        if (ModList.get().isLoaded(CompatRegistry.CLOTH_CONFIG)) {
            return MenuIntegration.getConfigScreen(parent);
        }
        return new ConfigurationScreen(container, parent);
    }
}
