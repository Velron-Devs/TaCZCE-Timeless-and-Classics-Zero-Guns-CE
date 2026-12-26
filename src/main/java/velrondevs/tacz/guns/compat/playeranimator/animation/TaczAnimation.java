package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.zigythebird.playeranimcore.easing.EasingType;

import java.util.List;
import java.util.Map;

/**
 * A parsed {@code player_animator} animation. Values keep the playerAnimator 1.x conventions
 * (absolute model pivots, radians, body offset in blocks), which is what existing gunpacks were made for.
 */
final class TaczAnimation {
    static final int X = 0;
    static final int Y = 1;
    static final int Z = 2;
    static final int PITCH = 3;
    static final int YAW = 4;
    static final int ROLL = 5;
    static final int SCALE_X = 6;
    static final int SCALE_Y = 7;
    static final int SCALE_Z = 8;
    static final int CHANNELS = 9;

    record Key(int tick, float value, EasingType easing, Float easingArg) {
    }

    final String name;
    final int beginTick;
    final int endTick;
    final int stopTick;
    final boolean infinite;
    final int returnTick;
    final boolean easingBefore;
    /** Part name (camel case) to one keyframe list per channel; a null list means the channel is not animated. */
    final Map<String, List<Key>[]> parts;

    TaczAnimation(String name, int beginTick, int endTick, int stopTick, boolean infinite, int returnTick,
                  boolean easingBefore, Map<String, List<Key>[]> parts) {
        if (infinite && (returnTick < 0 || returnTick > endTick)) {
            throw new IllegalArgumentException("Trying to construct invalid animation: " + name);
        }
        this.name = name;
        this.beginTick = Math.max(beginTick, 0);
        this.endTick = Math.max(this.beginTick + 1, endTick);
        this.stopTick = stopTick <= endTick ? endTick + 3 : stopTick;
        this.infinite = infinite;
        this.returnTick = returnTick;
        this.easingBefore = easingBefore;
        this.parts = parts;
    }
}
