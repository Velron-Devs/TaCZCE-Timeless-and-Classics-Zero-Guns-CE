package velrondevs.tacz.guns.ammo.client;

import com.mojang.blaze3d.platform.InputConstants;
import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.ammo.AmmoSupport;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = GunMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AmmoPouchClientSetup {
    public static final KeyMapping OPEN_POUCH_KEY = new KeyMapping("key.tacz.ammo_pouch.desc",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "key.category.tacz");

    private AmmoPouchClientSetup() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_POUCH_KEY);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(AmmoSupport.AMMO_POUCH_MENU.get(), AmmoPouchScreen::new);
    }
}
