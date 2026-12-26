package velrondevs.tacz.guns.compat.playeranimator.animation;

import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.client.resource.GunDisplayInstance;
import com.zigythebird.playeranimcore.animation.layered.modifier.AdjustmentModifier;
import com.zigythebird.playeranimcore.math.Vec3f;
import com.zigythebird.playeranimcore.animation.AnimationData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;
import java.util.function.Function;

public class AdjustmentYRotModifier implements Function<String, Optional<AdjustmentModifier.PartModifier>> {
    private final Player player;
    private float partialTick;

    private AdjustmentYRotModifier(Player player) {
        this.player = player;
    }

    @Override
    public Optional<AdjustmentModifier.PartModifier> apply(String partName) {
        if (player.getVehicle() != null && "body".equals(partName)) {
            return Optional.empty();
        }

        float yBodyRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float yHeadRot = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
        float xRot = Mth.lerp(partialTick, player.xRotO, player.getXRot());

        float yaw = yHeadRot - yBodyRot;
        yaw = Mth.wrapDegrees(yaw);
        yaw = Mth.clamp(yaw, -85f, 85f);

        float pitch = Mth.wrapDegrees(xRot);

        return switch (partName) {
            case "body" -> {
                if (!player.isSwimming() && player.getPose() == Pose.SWIMMING) {
                    yield Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(0, 0, -yaw * Mth.DEG_TO_RAD), Vec3f.ZERO));
                }
                yield Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(0, yaw * Mth.DEG_TO_RAD, 0), Vec3f.ZERO));
            }
            case "head" -> Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(pitch * Mth.DEG_TO_RAD, 0, 0), Vec3f.ZERO));
            case "left_arm", "right_arm" -> {
                if (TimelessAPI.getGunDisplay(player.getMainHandItem()).map(GunDisplayInstance::is3rdFixedHand).orElse(false)) {
                    yield Optional.empty();
                }
                yield Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(pitch * Mth.DEG_TO_RAD, 0, 0), Vec3f.ZERO));
            }
            default -> Optional.empty();
        };
    }

    public static AdjustmentModifier getModifier(Player player) {
        AdjustmentYRotModifier adjustmentSource = new AdjustmentYRotModifier(player);
        return new AdjustmentModifier(adjustmentSource) {
            @Override
            public void setupAnim(AnimationData state) {
                adjustmentSource.partialTick = state.getPartialTick();
                super.setupAnim(state);
            }

            // Apply the correction immediately; the outer layer owns its fade-out.
            @Override
            protected float getFadeIn() {
                return 1;
            }

            @Override
            protected float getFadeOut(float delta) {
                return 1;
            }
        };
    }
}
