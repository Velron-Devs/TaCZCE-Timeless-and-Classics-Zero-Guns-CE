package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.zigythebird.playeranim.accessors.IMutableModel;
import com.zigythebird.playeranim.animation.PlayerAnimManager;
import net.minecraft.client.model.PlayerModel;

public final class PlayerAnimatorModelState {
    private PlayerAnimatorModelState() {
    }

    public static Runnable capture(PlayerModel<?> model) {
        if (!(model instanceof IMutableModel mutable)) {
            return () -> {};
        }
        PlayerAnimManager manager = mutable.playerAnimLib$getAnimation();
        return () -> mutable.playerAnimLib$setAnimation(manager);
    }
}
