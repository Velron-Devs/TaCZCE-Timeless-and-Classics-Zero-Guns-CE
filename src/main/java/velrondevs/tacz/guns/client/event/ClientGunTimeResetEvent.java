package velrondevs.tacz.guns.client.event;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import velrondevs.tacz.guns.client.animation.screen.RefitTransform;
import velrondevs.tacz.guns.client.gameplay.LocalPlayerDataHolder;
import velrondevs.tacz.guns.client.gui.overlay.GunHudOverlay;
import velrondevs.tacz.guns.client.gui.overlay.KillAmountOverlay;
import velrondevs.tacz.guns.client.model.functional.MuzzleFlashRender;
import velrondevs.tacz.guns.client.particle.MuzzleParticleManager;
import velrondevs.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import velrondevs.tacz.guns.client.renderer.other.GunHurtBobTweak;
import velrondevs.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import velrondevs.tacz.guns.client.resource.pojo.display.gun.RangefinderManager;
import velrondevs.tacz.guns.util.time.GunTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

/** Clears timestamps tied to a client world after SBM resets its animation clock. */
@net.neoforged.fml.common.EventBusSubscriber(value = Dist.CLIENT, modid = GunMod.MOD_ID)
public final class ClientGunTimeResetEvent {
    private ClientGunTimeResetEvent() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ScopeLensRenderer.close();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            LocalPlayerDataHolder dataHolder = IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder();
            dataHolder.cancelShootFutures();
            dataHolder.resetAmmoCountCache();
        }
        GunTime.resetEpoch();
        LocalPlayerDataHolder.clientClickButtonTimestamp = -1L;
        RefitTransform.resetTimestamps();
        RenderCrosshairEvent.resetTimestamps();
        KillAmountOverlay.resetTimestamp();
        ClientHitMark.resetTimestamp();
        GunHudOverlay.resetTimestamp();
        FirstPersonRenderGunEvent.resetTimestamps();
        CameraSetupEvent.resetTimestamp();
        MuzzleFlashRender.resetTimestamps();
        MuzzleParticleManager.resetMuzzleLight();
        ThirdPersonMuzzleParticleManager.resetTimestamps();
        RangefinderManager.resetTimestamps();
        GunHurtBobTweak.resetTimestamp();
    }
}
