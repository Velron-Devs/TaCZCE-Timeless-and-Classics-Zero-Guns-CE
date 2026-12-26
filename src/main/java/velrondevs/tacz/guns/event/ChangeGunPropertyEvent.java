package velrondevs.tacz.guns.event;

import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.api.event.common.AttachmentPropertyEvent;
import velrondevs.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class ChangeGunPropertyEvent {
    @ApiStatus.Internal
    public static void internalOnAttachmentPropertyEvent(AttachmentPropertyEvent event) {
        ItemStack gunItem = event.getGunItem();
        IGun iGun = IGun.getIGunOrNull(gunItem);
        if (iGun == null) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItem);
        TimelessAPI.getCommonGunIndex(gunId).ifPresent(gunIndex -> event.getCacheProperty().eval(gunItem, gunIndex.getGunData()));
    }
}
