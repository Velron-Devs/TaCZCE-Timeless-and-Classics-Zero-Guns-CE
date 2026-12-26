package velrondevs.tacz.guns.ammo.external;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.ammo.network.ServerMessageExternalAmmo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps the client informed about the external ammo of the gun it holds. */
@EventBusSubscriber(modid = GunMod.MOD_ID)
public final class ExternalAmmoSync {
    private static final int INTERVAL_TICKS = 5;
    private static final Map<UUID, ServerMessageExternalAmmo> SENT = new HashMap<>();

    private ExternalAmmoSync() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ResourceLocation ammoId = ExternalAmmoSources.getAmmoId(player.getMainHandItem());
        if (ammoId == null) {
            return;
        }
        ServerMessageExternalAmmo last = SENT.get(player.getUUID());
        // A gun with another ammo type is answered at once, everything else a few times per second.
        if (last != null && last.ammoId().equals(ammoId) && player.tickCount % INTERVAL_TICKS != 0) {
            return;
        }
        ServerMessageExternalAmmo message = new ServerMessageExternalAmmo(ammoId,
                ExternalAmmoSources.count(player, player.getMainHandItem()));
        if (!message.equals(last)) {
            SENT.put(player.getUUID(), message);
            PacketDistributor.sendToPlayer(player, message);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SENT.remove(event.getEntity().getUUID());
    }

    /** A respawned or transferred client starts without any total. */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        SENT.remove(event.getEntity().getUUID());
    }
}
