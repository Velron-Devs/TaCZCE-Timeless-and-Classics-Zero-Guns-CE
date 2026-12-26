package velrondevs.tacz.guns.client.renderer.external;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.api.item.IGun;
import velrondevs.tacz.guns.client.model.ExternalGunModel;
import velrondevs.tacz.guns.client.model.functional.BeamRenderer;
import velrondevs.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import velrondevs.tacz.guns.client.renderer.block.DisplayGunGeometry;
import velrondevs.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import velrondevs.tacz.guns.client.renderer.item.SbmGunTransforms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class ExternalGunEffects {
    private ExternalGunEffects() {}

    public static void renderThirdPerson(ExternalGunAppearance.Snapshot snapshot, PoseStack pose,
                                         MultiBufferSource buffers, int packedLight, int packedOverlay) {
        ItemStack stack = snapshot.stack();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return;
        var attachments = DisplayGunGeometry.resolveAttachments(gun, stack);
        if (attachments == null) return;
        var instance = snapshot.model().displayInstance();
        instance.configureGun(gun, stack, attachments);

        pose.pushPose();
        DisplayGunGeometry.applyTransform(snapshot, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, true, pose);
        renderLasers(snapshot.model(), stack, pose, buffers);
        DisplayGunGeometry.forEachAttachmentModel(instance, pose, snapshot.useLod(), gun, stack, attachments,
                (model, texture, attached, modelPose) -> renderLasers(model, attached, modelPose, buffers));
        renderShells(snapshot, gun, pose, buffers, packedLight, packedOverlay);

        int muzzle = instance.muzzleFlashPosition();
        if (muzzle >= 0) {
            SbmGunTransforms.applyBonePivot(pose, instance, muzzle);
            pose.scale(-1, -1, 1);
            GunItemRendererWrapper.captureThirdPersonMuzzle(pose.last().pose());
        }
        pose.popPose();
    }

    private static void renderShells(ExternalGunAppearance.Snapshot snapshot, IGun gun, PoseStack pose,
                                     MultiBufferSource buffers, int packedLight, int packedOverlay) {
        var player = Minecraft.getInstance().player;
        if (player == null || ThirdPersonMuzzleParticleManager.currentEntity != player) return;
        var display = snapshot.display();
        var gunIndex = TimelessAPI.getClientGunIndex(gun.getGunId(snapshot.stack())).orElse(null);
        if (gunIndex == null) return;
        display.getExternalShellRenderer().render(display, gunIndex.getGunData(), snapshot.model().displayInstance(),
                pose, buffers, packedLight, packedOverlay);
    }

    private static void renderLasers(ExternalGunModel model, ItemStack stack, PoseStack pose,
                                     MultiBufferSource buffers) {
        var instance = model.displayInstance();
        for (int laser : instance.laserBeamBones()) {
            pose.pushPose();
            SbmGunTransforms.applyBonePivot(pose, instance, laser);
            pose.scale(-1, -1, 1);
            BeamRenderer.renderLaserBeamUnaccelerated(stack, pose, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, buffers);
            pose.popPose();
        }
    }
}
