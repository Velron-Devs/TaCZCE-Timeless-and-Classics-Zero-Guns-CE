package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import com.zigythebird.playeranimcore.easing.EasingType;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Plays a {@link TaczAnimation} as a layer of the player animation library, with the timing and
 * interpolation of playerAnimator's keyframe player.
 */
final class TaczAnimationPlayer implements IAnimation {
    private static final float DEG = (float) (Math.PI * 2);

    private final TaczAnimation data;
    private final AbstractClientPlayer player;
    private int currentTick;
    private float tickDelta;
    private boolean running = true;
    private boolean loopStarted;

    TaczAnimationPlayer(TaczAnimation data, AbstractClientPlayer player) {
        this.data = data;
        this.player = player;
    }

    TaczAnimation getData() {
        return data;
    }

    @Override
    public void tick(AnimationData state) {
        if (!running) {
            return;
        }
        currentTick++;
        if (data.infinite && currentTick > data.endTick) {
            currentTick = data.returnTick;
            loopStarted = true;
        }
        if (currentTick >= data.stopTick) {
            running = false;
        }
    }

    @Override
    public void setupAnim(AnimationData state) {
        tickDelta = state.getPartialTick();
    }

    @Override
    public boolean isActive() {
        return running;
    }

    /**
     * The library hands over bones relative to the vanilla pose with its own axis conventions, while the keyframes
     * are stored in playerAnimator's. Each bone is converted, animated and converted back.
     */
    @Override
    public PlayerAnimBone get3DTransform(@NotNull PlayerAnimBone bone) {
        if (!running) {
            return bone;
        }
        switch (bone.getName()) {
            case "head" -> applyPart(bone, "head", 0, 0, 0);
            case "torso" -> applyPart(bone, "torso", 0, 0, 0);
            case "right_arm" -> applyPart(bone, "rightArm", -5, armHeight(), 0);
            case "left_arm" -> applyPart(bone, "leftArm", 5, armHeight(), 0);
            case "right_leg" -> applyPart(bone, "rightLeg", -1.9f, 12, 0);
            case "left_leg" -> applyPart(bone, "leftLeg", 1.9f, 12, 0);
            case "body" -> applyBody(bone);
            case "right_item" -> applyItem(bone, "rightItem");
            case "left_item" -> applyItem(bone, "leftItem");
            default -> {
            }
        }
        return bone;
    }

    private float armHeight() {
        return player.getSkin().model() == PlayerSkin.Model.SLIM ? 2.5f : 2;
    }

    private void applyPart(PlayerAnimBone bone, String name, float pivotX, float pivotY, float pivotZ) {
        List<TaczAnimation.Key>[] part = data.parts.get(name);
        if (part == null) {
            return;
        }
        bone.positionX = value(name, part, TaczAnimation.X, bone.positionX + pivotX) - pivotX;
        bone.positionY = pivotY - value(name, part, TaczAnimation.Y, pivotY - bone.positionY);
        bone.positionZ = value(name, part, TaczAnimation.Z, bone.positionZ + pivotZ) - pivotZ;
        bone.rotX = angle(name, part, TaczAnimation.PITCH, bone.rotX);
        bone.rotY = angle(name, part, TaczAnimation.YAW, bone.rotY);
        bone.rotZ = angle(name, part, TaczAnimation.ROLL, bone.rotZ);
        applyScale(bone, name, part);
    }

    /** Whole player transform: the library uses pixels, mirrored X and mirrored pitch and yaw. */
    private void applyBody(PlayerAnimBone bone) {
        String name = "body";
        List<TaczAnimation.Key>[] part = data.parts.get("body");
        if (part == null) {
            return;
        }
        bone.positionX = -16 * value(name, part, TaczAnimation.X, -bone.positionX / 16);
        bone.positionY = 16 * value(name, part, TaczAnimation.Y, bone.positionY / 16);
        bone.positionZ = 16 * value(name, part, TaczAnimation.Z, bone.positionZ / 16);
        bone.rotX = -angle(name, part, TaczAnimation.PITCH, -bone.rotX);
        bone.rotY = -angle(name, part, TaczAnimation.YAW, -bone.rotY);
        bone.rotZ = angle(name, part, TaczAnimation.ROLL, bone.rotZ);
        applyScale(bone, name, part);
    }

    private void applyItem(PlayerAnimBone bone, String name) {
        List<TaczAnimation.Key>[] part = data.parts.get(name);
        if (part == null) {
            return;
        }
        bone.positionX = value(name, part, TaczAnimation.X, bone.positionX);
        bone.positionY = -value(name, part, TaczAnimation.Y, -bone.positionY);
        bone.positionZ = value(name, part, TaczAnimation.Z, bone.positionZ);
        bone.rotX = -angle(name, part, TaczAnimation.PITCH, -bone.rotX);
        bone.rotZ = -angle(name, part, TaczAnimation.YAW, -bone.rotZ);
        bone.rotY = -angle(name, part, TaczAnimation.ROLL, -bone.rotY);
        applyScale(bone, name, part);
    }

    private void applyScale(PlayerAnimBone bone, String name, List<TaczAnimation.Key>[] part) {
        bone.scaleX = value(name, part, TaczAnimation.SCALE_X, bone.scaleX);
        bone.scaleY = value(name, part, TaczAnimation.SCALE_Y, bone.scaleY);
        bone.scaleZ = value(name, part, TaczAnimation.SCALE_Z, bone.scaleZ);
    }

    private float angle(String name, List<TaczAnimation.Key>[] part, int channel, float current) {
        return wrap(value(name, part, channel, wrap(current)));
    }

    private static float wrap(float radians) {
        double angle = radians % DEG;
        if (angle >= Math.PI) angle -= DEG;
        if (angle < -Math.PI) angle += DEG;
        return (float) angle;
    }

    private float value(String name, List<TaczAnimation.Key>[] part, int channel, float current) {
        List<TaczAnimation.Key> keys = part[channel];
        if (keys == null) {
            return current;
        }
        // Value of the frames the keyframe list does not provide
        float fallback = TaczAnimationParser.defaultValue(name, channel);
        int position = indexAt(keys, currentTick);
        TaczAnimation.Key before = before(keys, position, current, fallback);
        if (loopStarted && before.tick() < data.returnTick) {
            before = before(keys, indexAt(keys, data.endTick), current, fallback);
        }
        TaczAnimation.Key after = after(keys, position, current, fallback);
        if (data.infinite && after.tick() > data.endTick) {
            after = after(keys, indexAt(keys, data.returnTick - 1), current, fallback);
        }
        return interpolate(before, after);
    }

    private static int indexAt(List<TaczAnimation.Key> keys, int tick) {
        int low = 0;
        int high = keys.size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (keys.get(middle).tick() <= tick) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low - 1;
    }

    private static TaczAnimation.Key synthetic(int tick, float value) {
        return new TaczAnimation.Key(tick, value, EasingType.EASE_IN_OUT_SINE, null);
    }

    private TaczAnimation.Key before(List<TaczAnimation.Key> keys, int position, float current, float fallback) {
        if (position < 0) {
            if (currentTick < data.beginTick) return synthetic(0, current);
            return synthetic(currentTick < data.endTick ? data.beginTick : data.endTick, fallback);
        }
        TaczAnimation.Key frame = keys.get(position);
        if (!data.infinite && currentTick >= data.endTick && position == keys.size() - 1 && frame.tick() < data.endTick) {
            return new TaczAnimation.Key(data.endTick, frame.value(), frame.easing(), frame.easingArg());
        }
        return frame;
    }

    private TaczAnimation.Key after(List<TaczAnimation.Key> keys, int position, float current, float fallback) {
        if (keys.size() > position + 1) {
            return keys.get(position + 1);
        }
        if (data.infinite) {
            return synthetic(data.endTick + 1, fallback);
        }
        if (currentTick < data.endTick && !keys.isEmpty()) {
            TaczAnimation.Key last = keys.get(keys.size() - 1);
            return new TaczAnimation.Key(data.endTick, last.value(), last.easing(), last.easingArg());
        }
        if (currentTick >= data.endTick) return synthetic(data.stopTick, current);
        return synthetic(currentTick >= data.beginTick ? data.endTick : data.beginTick, fallback);
    }

    private float interpolate(TaczAnimation.Key before, TaczAnimation.Key after) {
        int from = before.tick();
        int to = after.tick();
        if (from >= to) {
            int loopLength = data.endTick - data.returnTick + 1;
            if (currentTick < from) {
                from -= loopLength;
            } else {
                to += loopLength;
            }
        }
        if (from == to) {
            return before.value();
        }
        float progress = (currentTick + tickDelta - from) / (to - from);
        TaczAnimation.Key easing = data.easingBefore ? after : before;
        float alpha = easing.easing().buildTransformer(easing.easingArg()).apply(progress);
        return before.value() + alpha * (after.value() - before.value());
    }
}
