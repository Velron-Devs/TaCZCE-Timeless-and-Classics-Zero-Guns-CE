package velrondevs.tacz.guns.ammo.client;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.ammo.external.ExternalAmmoSources;
import velrondevs.tacz.guns.ammo.network.ClientMessageOpenAmmoPouch;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = GunMod.MOD_ID, value = Dist.CLIENT)
public final class AmmoPouchKeyHandler {
    private AmmoPouchKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (AmmoPouchClientSetup.OPEN_POUCH_KEY.consumeClick()) {
            if (minecraft.player != null && minecraft.screen == null && !minecraft.player.isSpectator()) {
                PacketDistributor.sendToServer(new ClientMessageOpenAmmoPouch());
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ExternalAmmoSources.setClientCount(null, 0);
    }
}
