package velrondevs.tacz.guns.compat.playeranimatorlegacy.animation;

import velrondevs.tacz.guns.client.animation.third.AnimationRenderContext;
import velrondevs.tacz.guns.compat.playeranimatorlegacy.LegacyPlayerAnimatorCompat;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import net.minecraft.client.player.AbstractClientPlayer;

public class AnimationDataRegisterFactory {
    public static void registerData() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LegacyPlayerAnimatorCompat.LOWER_ANIMATION, 93, AnimationDataRegisterFactory::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LegacyPlayerAnimatorCompat.LOOP_UPPER_ANIMATION, 94, AnimationDataRegisterFactory::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LegacyPlayerAnimatorCompat.ONCE_UPPER_ANIMATION, 95, AnimationDataRegisterFactory::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LegacyPlayerAnimatorCompat.ROTATION_ANIMATION, 96, AnimationDataRegisterFactory::createLayer);
    }

    private static PlayerAnimationLayer createLayer(AbstractClientPlayer player) {
        return new PlayerAnimationLayer(() -> AnimationRenderContext.isFirstPersonHand(player));
    }
}
