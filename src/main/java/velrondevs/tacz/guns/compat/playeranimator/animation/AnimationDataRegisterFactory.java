package velrondevs.tacz.guns.compat.playeranimator.animation;

import velrondevs.tacz.guns.client.animation.third.AnimationRenderContext;
import velrondevs.tacz.guns.compat.playeranimator.PlayerAnimatorCompat;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import net.minecraft.client.player.AbstractClientPlayer;

public class AnimationDataRegisterFactory {
    public static void registerData() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.LOWER_ANIMATION, 93, AnimationDataRegisterFactory::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, 94, AnimationDataRegisterFactory::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, 95, AnimationDataRegisterFactory::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.ROTATION_ANIMATION, 96,
                player -> new PlayerAnimationLayer(() -> AnimationRenderContext.isFirstPersonHand(player), true));
    }

    private static PlayerAnimationLayer createLayer(AbstractClientPlayer player) {
        return new PlayerAnimationLayer(() -> AnimationRenderContext.isFirstPersonHand(player));
    }
}
