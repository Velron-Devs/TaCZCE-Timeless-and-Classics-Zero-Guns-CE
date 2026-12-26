package velrondevs.tacz.guns.mixin.common.create;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.api.item.IAmmo;
import velrondevs.tacz.guns.api.item.IAttachment;
import velrondevs.tacz.guns.api.item.IGun;

import java.util.Optional;

/**
 * Crushing wheels destroy what they have no recipe for. Guns, ammo and attachments that can not be
 * recycled (a loaded gun, a gun with attachments) come out unchanged instead.
 */
@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity", remap = false)
public abstract class CrushingWheelKeepMixin {
    @Inject(method = "applyRecipe", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void tacz$keepUnrecyclable(CallbackInfo ci) {
        try {
            Object inventory = getClass().getField("inventory").get(this);
            if (!(inventory instanceof IItemHandlerModifiable handler)) {
                return;
            }
            ItemStack input = handler.getStackInSlot(0);
            if (!(input.getItem() instanceof IGun || input.getItem() instanceof IAmmo
                    || input.getItem() instanceof IAttachment)) {
                return;
            }
            if (((Optional<?>) getClass().getMethod("findRecipe").invoke(this)).isPresent()) {
                return;
            }
            handler.setStackInSlot(0, ItemStack.EMPTY);
            handler.setStackInSlot(1, input);
            ci.cancel();
        } catch (ReflectiveOperationException e) {
            GunMod.LOGGER.error("Could not keep a TaCZ item in the crushing wheels", e);
        }
    }
}
