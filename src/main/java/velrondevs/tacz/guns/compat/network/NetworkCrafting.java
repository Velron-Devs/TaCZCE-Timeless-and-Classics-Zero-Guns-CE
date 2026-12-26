package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.crafting.GunSmithTableIngredient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Pays a gun smith table recipe with the player inventory first and the network second. */
public final class NetworkCrafting {
    public static final int MAX_SHOWN = 9999;

    private NetworkCrafting() {
    }

    private static final class Stored {
        private final ItemStack variant;
        private long left;
        private long take;

        private Stored(ItemStack variant, long amount) {
            this.variant = variant.copyWithCount(1);
            this.left = amount;
        }
    }

    private static List<Stored> snapshot(MaterialNetwork network, List<GunSmithTableIngredient> ingredients) {
        List<Stored> result = new ArrayList<>();
        network.forEachStored(item -> true, (stack, amount) -> {
            if (amount <= 0) {
                return;
            }
            for (GunSmithTableIngredient ingredient : ingredients) {
                if (ingredient.getIngredient().test(stack)) {
                    result.add(new Stored(stack, amount));
                    return;
                }
            }
        });
        return result;
    }

    /** Amount of each ingredient held by the network, for display. */
    public static int[] count(MaterialNetwork network, List<GunSmithTableIngredient> ingredients) {
        List<Stored> stored = snapshot(network, ingredients);
        int[] counts = new int[ingredients.size()];
        for (int i = 0; i < counts.length; i++) {
            Ingredient ingredient = ingredients.get(i).getIngredient();
            long total = 0;
            for (Stored entry : stored) {
                if (ingredient.test(entry.variant)) {
                    total += Math.min(entry.left, MAX_SHOWN);
                }
            }
            counts[i] = (int) Math.min(total, MAX_SHOWN);
        }
        return counts;
    }

    /** Consumes every ingredient or nothing at all. */
    public static boolean consume(Player player, IItemHandler inventory, List<GunSmithTableIngredient> ingredients,
                                  @Nullable MaterialNetwork network) {
        int[] reserved = new int[inventory.getSlots()];
        List<Stored> stored = network == null ? List.of() : snapshot(network, ingredients);
        for (GunSmithTableIngredient required : ingredients) {
            Ingredient ingredient = required.getIngredient();
            long need = required.getCount();
            for (int slot = 0; slot < reserved.length && need > 0; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (!stack.isEmpty() && ingredient.test(stack)) {
                    int take = (int) Math.min(need, stack.getCount() - reserved[slot]);
                    reserved[slot] += take;
                    need -= take;
                }
            }
            for (Stored entry : stored) {
                if (need <= 0) {
                    break;
                }
                if (entry.left > 0 && ingredient.test(entry.variant)) {
                    long take = Math.min(need, entry.left);
                    entry.left -= take;
                    entry.take += take;
                    need -= take;
                }
            }
            if (need > 0) {
                return false;
            }
        }

        // The network goes first: it is the only part that can still refuse.
        List<Stored> extracted = new ArrayList<>();
        for (Stored entry : stored) {
            if (entry.take <= 0) {
                continue;
            }
            long got = network.extract(entry.variant, entry.take);
            boolean complete = got >= entry.take;
            entry.take = got;
            extracted.add(entry);
            if (!complete) {
                refund(player, network, extracted);
                return false;
            }
        }
        for (int slot = 0; slot < reserved.length; slot++) {
            if (reserved[slot] > 0) {
                inventory.extractItem(slot, reserved[slot], false);
            }
        }
        return true;
    }

    private static void refund(Player player, MaterialNetwork network, List<Stored> extracted) {
        for (Stored entry : extracted) {
            long left = entry.take - network.insert(entry.variant, entry.take);
            while (left > 0) {
                int count = (int) Math.min(left, entry.variant.getMaxStackSize());
                ItemHandlerHelper.giveItemToPlayer(player, entry.variant.copyWithCount(count));
                left -= count;
            }
        }
    }
}
