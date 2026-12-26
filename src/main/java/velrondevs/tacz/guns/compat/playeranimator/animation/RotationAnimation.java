package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.zigythebird.playeranimcore.animation.layered.AnimationContainer;
import com.zigythebird.playeranimcore.animation.layered.modifier.AdjustmentModifier;
import net.minecraft.client.player.AbstractClientPlayer;

/** Keep the correction inside the outer layer's fade-out, together with the existing empty animation. */
public class RotationAnimation extends AnimationContainer<AdjustmentModifier> {
    private final TaczAnimation data;

    RotationAnimation(TaczAnimation data, AbstractClientPlayer player, AdjustmentModifier adjustment) {
        super(adjustment);
        this.data = data;
        adjustment.setAnim(new TaczAnimationPlayer(data, player));
    }

    TaczAnimation getData() {
        return data;
    }
}
