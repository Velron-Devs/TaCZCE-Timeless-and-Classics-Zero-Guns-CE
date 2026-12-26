package velrondevs.tacz.guns.client.event;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.client.resource.ClientIndexManager;
import velrondevs.tacz.guns.network.message.ServerMessageSyncGunPack;
import velrondevs.tacz.guns.resource.CommonAssetsManager;
import velrondevs.tacz.guns.resource.network.CommonNetworkCache;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = GunMod.MOD_ID)
public class CommonNetworkCacheEvent {
    @SubscribeEvent
    public static void onClientPlayerLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ServerMessageSyncGunPack.clearPendingSync();
        if (event.getConnection().isMemoryConnection()) {
            return;
        }
        CommonAssetsManager.clearInstance();
        CommonNetworkCache.INSTANCE.clear();
        ClientIndexManager.clear();
    }

    @SubscribeEvent
    public static void onClientPlayerLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ServerMessageSyncGunPack.clearPendingSync();
    }
}
