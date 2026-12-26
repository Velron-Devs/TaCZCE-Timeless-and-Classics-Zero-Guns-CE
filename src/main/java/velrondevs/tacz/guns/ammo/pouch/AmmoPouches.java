package velrondevs.tacz.guns.ammo.pouch;

import velrondevs.tacz.guns.ammo.AmmoSupport;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;
import java.util.function.BooleanSupplier;

/** Finds pouches and opens their screen. */
public final class AmmoPouches {
    private AmmoPouches() {
    }

    /** The pouches worn in Curios slots. */
    public static List<SlotResult> equipped(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(AmmoSupport.AMMO_POUCH.get()))
                .orElseGet(List::of);
    }

    public static void openEquipped(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        List<SlotResult> pouches = equipped(player);
        if (pouches.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.tacz.ammo_pouch.not_equipped"), true);
            return;
        }
        ItemStack pouch = pouches.getFirst().stack();
        SlotContext slot = pouches.getFirst().slotContext();
        open(player, pouch, -1, () -> CuriosApi.getCuriosInventory(player)
                .flatMap(handler -> handler.findCurio(slot.identifier(), slot.index()))
                .map(result -> result.stack() == pouch)
                .orElse(false));
    }

    public static void openHeld(ServerPlayer player, InteractionHand hand) {
        ItemStack pouch = player.getItemInHand(hand);
        int lockedSlot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
        open(player, pouch, lockedSlot, () -> player.getInventory().getItem(lockedSlot) == pouch);
    }

    private static void open(ServerPlayer player, ItemStack pouch, int lockedSlot, BooleanSupplier stillThere) {
        player.openMenu(new SimpleMenuProvider(
                        (id, inventory, user) -> new AmmoPouchMenu(id, inventory, new AmmoPouchContainer(pouch, stillThere), lockedSlot),
                        pouch.getHoverName()),
                buffer -> buffer.writeVarInt(lockedSlot));
    }
}
