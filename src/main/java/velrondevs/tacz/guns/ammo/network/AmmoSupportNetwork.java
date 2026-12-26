package velrondevs.tacz.guns.ammo.network;

import velrondevs.tacz.guns.GunMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = GunMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class AmmoSupportNetwork {
    private AmmoSupportNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ClientMessageOpenAmmoPouch.TYPE, ClientMessageOpenAmmoPouch.STREAM_CODEC, ClientMessageOpenAmmoPouch::handle);
        registrar.playToClient(ServerMessageExternalAmmo.TYPE, ServerMessageExternalAmmo.STREAM_CODEC, ServerMessageExternalAmmo::handle);
    }
}
