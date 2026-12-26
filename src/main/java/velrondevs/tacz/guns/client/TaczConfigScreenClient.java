package velrondevs.tacz.guns.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.client.gui.compat.ConfigScreens;

/** Client entry point: enables the "Config" button of the mods list. */
@Mod(value = GunMod.MOD_ID, dist = Dist.CLIENT)
public class TaczConfigScreenClient {
    public TaczConfigScreenClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigScreens::create);
    }
}
