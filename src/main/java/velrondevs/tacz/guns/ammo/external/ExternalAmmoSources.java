package velrondevs.tacz.guns.ammo.external;

import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Entry point used by reloading and ammo counters. The server asks the registered sources; the client
 * cannot see their contents, so it uses the total that the server sends for the held gun.
 */
public final class ExternalAmmoSources {
    private static final List<ExternalAmmoSource> SOURCES = new CopyOnWriteArrayList<>();
    @Nullable
    private static volatile ResourceLocation clientAmmoId;
    private static volatile int clientCount;

    private ExternalAmmoSources() {
    }

    public static void register(ExternalAmmoSource source) {
        SOURCES.add(source);
    }

    public static int count(LivingEntity shooter, ItemStack gun) {
        if (shooter.level().isClientSide()) {
            ResourceLocation ammoId = getAmmoId(gun);
            return ammoId != null && ammoId.equals(clientAmmoId) ? clientCount : 0;
        }
        if (!(shooter instanceof ServerPlayer player) || player.isSpectator()) {
            return 0;
        }
        long total = 0;
        for (ExternalAmmoSource source : SOURCES) {
            total += Math.max(source.count(player, gun), 0);
            if (total >= Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }
        }
        return (int) total;
    }

    public static boolean has(LivingEntity shooter, ItemStack gun) {
        return count(shooter, gun) > 0;
    }

    /** Returns the rounds removed; always 0 on the client. */
    public static int extract(LivingEntity shooter, ItemStack gun, int amount) {
        if (!(shooter instanceof ServerPlayer player) || player.isSpectator()) {
            return 0;
        }
        int extracted = 0;
        for (ExternalAmmoSource source : SOURCES) {
            if (extracted >= amount) {
                break;
            }
            extracted += source.extract(player, gun, amount - extracted);
        }
        return extracted;
    }

    public static void setClientCount(@Nullable ResourceLocation ammoId, int count) {
        clientAmmoId = ammoId;
        clientCount = count;
    }

    @Nullable
    public static ResourceLocation getAmmoId(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return null;
        }
        return TimelessAPI.getCommonGunIndex(iGun.getGunId(gun))
                .map(index -> index.getGunData().getAmmoId())
                .orElse(null);
    }
}
