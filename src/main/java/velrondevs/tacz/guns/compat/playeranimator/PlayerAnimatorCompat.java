package velrondevs.tacz.guns.compat.playeranimator;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.api.item.IGun;
import velrondevs.tacz.guns.client.resource.GunDisplayInstance;
import velrondevs.tacz.guns.compat.playeranimator.animation.*;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.neoforged.neoforge.common.NeoForge;
import velrondevs.tacz.guns.compat.playeranimatorlegacy.LegacyPlayerAnimatorCompat;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

import java.io.File;
import java.util.function.Consumer;
import java.util.zip.ZipFile;

public class PlayerAnimatorCompat {
    public static ResourceLocation LOWER_ANIMATION = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "lower_animation");
    public static ResourceLocation LOOP_UPPER_ANIMATION = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "loop_upper_animation");
    public static ResourceLocation ONCE_UPPER_ANIMATION = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "once_upper_animation");
    public static ResourceLocation ROTATION_ANIMATION = ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "rotation");

    private static final String MOD_ID = "player_animation_library";
    private static boolean INSTALLED = false;

    public static void init() {
        // Player Animation Library wins when both libraries are present
        if (!ModList.get().isLoaded(MOD_ID)) {
            LegacyPlayerAnimatorCompat.init();
        }
        INSTALLED = ModList.get().isLoaded(MOD_ID);
        if (INSTALLED) {
            AnimationDataRegisterFactory.registerData();
            NeoForge.EVENT_BUS.register(new AnimationManager());
        }
    }

    public static boolean loadAnimationFromZip(ZipFile zipFile, String zipPath) {
        if (LegacyPlayerAnimatorCompat.isInstalled()) {
            return LegacyPlayerAnimatorCompat.loadAnimationFromZip(zipFile, zipPath);
        }
        if (INSTALLED) {
            return PlayerAnimatorLoader.load(zipFile, zipPath);
        }
        return false;
    }

    public static void loadAnimationFromFile(File file) {
        LegacyPlayerAnimatorCompat.loadAnimationFromFile(file);
        if (INSTALLED) {
            PlayerAnimatorLoader.load(file);
        }
    }

    public static void clearAllAnimationCache() {
        LegacyPlayerAnimatorCompat.clearAllAnimationCache();
        if (INSTALLED) {
            PlayerAnimatorAssetManager.get().clearAll();
        }
    }

    public static boolean hasPlayerAnimator3rd(LivingEntity livingEntity, GunDisplayInstance display) {
        if (LegacyPlayerAnimatorCompat.isInstalled()) {
            return LegacyPlayerAnimatorCompat.hasPlayerAnimator3rd(livingEntity, display);
        }
        if (INSTALLED && livingEntity instanceof AbstractClientPlayer) {
            return AnimationManager.hasPlayerAnimator3rd(display);
        }
        return false;
    }

    public static boolean canPlayAnimation(LivingEntity entity) {
        return IGun.getIGunOrNull(entity.getMainHandItem()) != null
                && entity.getPose() != Pose.SLEEPING && !entity.onClimbable()
                && !entity.isSwimming() && entity.getPose() != Pose.FALL_FLYING;
    }

    public static void stopAllAnimation(LivingEntity livingEntity) {
        LegacyPlayerAnimatorCompat.stopAllAnimation(livingEntity);
        if (INSTALLED && livingEntity instanceof AbstractClientPlayer player) {
            AnimationManager.stopAllAnimation(player);
        }
    }

    public static void stopAllAnimation(LivingEntity livingEntity, int fadeTime) {
        LegacyPlayerAnimatorCompat.stopAllAnimation(livingEntity, fadeTime);
        if (INSTALLED && livingEntity instanceof AbstractClientPlayer player) {
            AnimationManager.stopAllAnimation(player, fadeTime);
        }
    }

    public static void playAnimation(LivingEntity livingEntity, GunDisplayInstance display, float limbSwingAmount) {
        LegacyPlayerAnimatorCompat.playAnimation(livingEntity, display, limbSwingAmount);
        if (INSTALLED && livingEntity instanceof AbstractClientPlayer player) {
            AnimationManager.playLowerAnimation(player, display, limbSwingAmount);
            AnimationManager.playLoopUpperAnimation(player, display, limbSwingAmount);
            AnimationManager.playRotationAnimation(player, display);
        }
    }

    public static boolean isInstalled() {
        return INSTALLED || LegacyPlayerAnimatorCompat.isInstalled();
    }

    public static Runnable captureModelState(PlayerModel<?> model) {
        if (LegacyPlayerAnimatorCompat.isInstalled()) {
            return LegacyPlayerAnimatorCompat.captureModelState(model);
        }
        return INSTALLED ? PlayerAnimatorModelState.capture(model) : () -> {};
    }

    public static void registerReloadListener(Consumer<PreparableReloadListener> register) {
        if (LegacyPlayerAnimatorCompat.isInstalled()) {
            LegacyPlayerAnimatorCompat.registerReloadListener(register);
            return;
        }
        if (INSTALLED) {
            register.accept(PlayerAnimatorAssetManager.get());
        }
    }
}
