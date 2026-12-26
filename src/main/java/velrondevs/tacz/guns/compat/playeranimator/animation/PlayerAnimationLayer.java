package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.animation.layered.ModifierLayer;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.BooleanSupplier;

public class PlayerAnimationLayer extends ModifierLayer<IAnimation> {
    // Retain normal overlapping fades, but bound recursion even when entities stop ticking.
    private static final int MAX_FADES = 8;
    // The library rotates the whole player around y=0.75, TaCZ's animations were made for y=0.7.
    private static final float PIVOT_DIFFERENCE = 0.05f;
    private final BooleanSupplier suppressTransforms;
    private final boolean correctBodyPivot;

    public PlayerAnimationLayer(BooleanSupplier suppressTransforms) {
        this(suppressTransforms, false);
    }

    /**
     * @param correctBodyPivot set on the outermost TaCZ layer, so the correction is applied only once
     */
    public PlayerAnimationLayer(BooleanSupplier suppressTransforms, boolean correctBodyPivot) {
        this.suppressTransforms = suppressTransforms;
        this.correctBodyPivot = correctBodyPivot;
    }

    @Override
    public void replaceAnimationWithFade(@NotNull AbstractFadeModifier fade, @Nullable IAnimation animation, boolean fadeFromNothing) {
        if (getAnimation() == animation) {
            return;
        }
        while (size() >= MAX_FADES) {
            removeModifier(0);
        }
        // Not delegated: the library drops the new fade when another one has not ticked yet, which snaps the pose
        fade.setTransitionAnimation(getAnimation());
        addModifierLast(fade);
        setAnimation(animation);
    }

    public void setAnimationImmediately(@Nullable IAnimation animation) {
        while (size() > 0) {
            removeModifier(0);
        }
        setAnimation(animation);
    }

    public void clearAnimation() {
        setAnimationImmediately(null);
    }

    @Override
    public PlayerAnimBone get3DTransform(@NotNull PlayerAnimBone bone) {
        if (suppressTransforms.getAsBoolean()) {
            return bone;
        }
        PlayerAnimBone result = super.get3DTransform(bone);
        if (correctBodyPivot && result.getName().equals("body")) {
            Vector3f up = new Vector3f(0, 1, 0)
                    .rotate(new Quaternionf().rotationZYX(result.rotZ, -result.rotY, -result.rotX));
            float scale = PIVOT_DIFFERENCE * 16;
            result.positionX -= up.x * scale;
            result.positionY += (up.y - 1) * scale;
            result.positionZ += up.z * scale;
        }
        return result;
    }

    @Override
    public @NotNull FirstPersonMode getFirstPersonMode() {
        return FirstPersonMode.DISABLED;
    }
}
