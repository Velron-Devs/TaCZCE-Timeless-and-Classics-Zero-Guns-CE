package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.api.item.IAmmo;
import velrondevs.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Ammo reachable through the wireless boxes a player carries. It complements the inventory:
 * every place that looks for ammo there asks here afterwards.
 */
public final class WirelessAmmoSupply {
    private WirelessAmmoSupply() {
    }

    private record Variant(ItemStack stack, long amount) {
    }

    @Nullable
    static ResourceLocation ammoIdOf(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return null;
        }
        return TimelessAPI.getCommonGunIndex(iGun.getGunId(gun))
                .map(index -> index.getGunData().getAmmoId()).orElse(null);
    }

    public static boolean has(LivingEntity shooter, ItemStack gun) {
        return count(shooter, gun) > 0;
    }

    /** Server: live network content. Client: the synced cache. */
    public static int count(LivingEntity shooter, ItemStack gun) {
        if (!NetworkCompat.isActive() || !(shooter instanceof Player player)) {
            return 0;
        }
        ResourceLocation ammo = ammoIdOf(gun);
        if (ammo == null) {
            return 0;
        }
        long best = 0;
        for (ItemStack stack : boxes(player)) {
            WirelessAmmoBoxItem box = (WirelessAmmoBoxItem) stack.getItem();
            // Several boxes usually point at the same network, so they are not added up.
            if (player instanceof ServerPlayer serverPlayer) {
                MaterialNetwork network = box.connect(serverPlayer, stack);
                if (network != null) {
                    best = Math.max(best, total(variants(network, gun)));
                }
            } else {
                WirelessAmmoCache cache = stack.get(NetworkCompat.AMMO_CACHE.get());
                if (cache != null && cache.ammo().equals(ammo)) {
                    best = Math.max(best, cache.count());
                }
            }
        }
        return (int) Math.min(best, NetworkCrafting.MAX_SHOWN);
    }

    /** Server side: pulls up to {@code amount} rounds from the linked networks. */
    public static int extract(LivingEntity shooter, ItemStack gun, int amount) {
        if (amount <= 0 || !NetworkCompat.isActive() || !(shooter instanceof ServerPlayer player)) {
            return 0;
        }
        ResourceLocation ammo = ammoIdOf(gun);
        if (ammo == null) {
            return 0;
        }
        int remaining = amount;
        for (ItemStack stack : boxes(player)) {
            if (remaining <= 0) {
                break;
            }
            WirelessAmmoBoxItem box = (WirelessAmmoBoxItem) stack.getItem();
            MaterialNetwork network = box.connect(player, stack);
            if (network == null) {
                continue;
            }
            for (Variant variant : variants(network, gun)) {
                if (remaining <= 0) {
                    break;
                }
                remaining -= (int) network.extract(variant.stack(), Math.min(remaining, variant.amount()));
            }
            updateCache(player, stack, box, gun, ammo);
        }
        return amount - remaining;
    }

    /** Every wireless box of the player: the one in its Curios slot first, then the inventory. */
    private static List<ItemStack> boxes(Player player) {
        List<ItemStack> result = new ArrayList<>();
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler
                .findCurios(stack -> stack.getItem() instanceof WirelessAmmoBoxItem)
                .forEach(found -> result.add(found.stack())));
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof WirelessAmmoBoxItem) {
                result.add(stack);
            }
        }
        return result;
    }

    static void updateCache(ServerPlayer player, ItemStack boxStack, WirelessAmmoBoxItem box, ItemStack gun, ResourceLocation ammo) {
        MaterialNetwork network = box.connect(player, boxStack);
        long total = network == null ? 0 : total(variants(network, gun));
        WirelessAmmoCache cache = new WirelessAmmoCache(ammo, (int) Math.min(total, NetworkCrafting.MAX_SHOWN));
        if (!cache.equals(boxStack.get(NetworkCompat.AMMO_CACHE.get()))) {
            boxStack.set(NetworkCompat.AMMO_CACHE.get(), cache);
        }
    }

    private static List<Variant> variants(MaterialNetwork network, ItemStack gun) {
        List<Variant> result = new ArrayList<>();
        network.forEachStored(item -> item instanceof IAmmo, (stack, stored) -> {
            if (stored > 0 && stack.getItem() instanceof IAmmo iAmmo && iAmmo.isAmmoOfGun(gun, stack)) {
                result.add(new Variant(stack.copyWithCount(1), stored));
            }
        });
        return result;
    }

    private static long total(List<Variant> variants) {
        long total = 0;
        for (Variant variant : variants) {
            total += Math.min(variant.amount(), NetworkCrafting.MAX_SHOWN);
        }
        return total;
    }
}
