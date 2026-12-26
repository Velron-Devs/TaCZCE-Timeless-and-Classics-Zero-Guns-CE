package velrondevs.tacz.guns.ammo.pouch;

import velrondevs.tacz.guns.ammo.external.AmmoHandlers;
import velrondevs.tacz.guns.ammo.external.ExternalAmmoSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import top.theillusivec4.curios.api.SlotResult;

/** Ammo inside the equipped pouches. */
public final class AmmoPouchSource implements ExternalAmmoSource {
    @Override
    public int count(ServerPlayer player, ItemStack gun) {
        long total = 0;
        for (SlotResult pouch : AmmoPouches.equipped(player)) {
            total += AmmoHandlers.count(AmmoPouchContents.handler(pouch.stack()), gun);
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    @Override
    public int extract(ServerPlayer player, ItemStack gun, int amount) {
        int extracted = 0;
        for (SlotResult pouch : AmmoPouches.equipped(player)) {
            if (extracted >= amount) {
                break;
            }
            ItemStackHandler handler = AmmoPouchContents.handler(pouch.stack());
            int taken = AmmoHandlers.extract(handler, gun, amount - extracted);
            if (taken > 0) {
                AmmoPouchContents.save(pouch.stack(), handler);
                extracted += taken;
            }
        }
        return extracted;
    }
}
