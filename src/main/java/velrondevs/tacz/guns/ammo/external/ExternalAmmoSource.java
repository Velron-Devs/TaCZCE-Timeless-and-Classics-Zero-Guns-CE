package velrondevs.tacz.guns.ammo.external;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Ammo that a player can reload from but that is not in the player inventory. Server side only. */
public interface ExternalAmmoSource {
    /** Rounds available for this gun; {@link Integer#MAX_VALUE} means unlimited. */
    int count(ServerPlayer player, ItemStack gun);

    /** Removes up to {@code amount} rounds for this gun and returns how many were removed. */
    int extract(ServerPlayer player, ItemStack gun, int amount);
}
