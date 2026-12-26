package velrondevs.tacz.guns.ammo.pouch;

import velrondevs.tacz.guns.ammo.AmmoSupport;
import velrondevs.tacz.guns.api.item.IAmmo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AmmoPouchMenu extends AbstractContainerMenu {
    public static final int ROWS = AmmoPouchContents.SIZE / 9;
    public static final int INVENTORY_Y = 32 + ROWS * 18;
    private final Container pouch;
    /** Inventory index of the held pouch, or -1 when it is worn. */
    private final int lockedSlot;

    /** Client menu: the contents arrive through the normal slot sync. */
    public AmmoPouchMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, new SimpleContainer(AmmoPouchContents.SIZE), data.readVarInt());
    }

    public AmmoPouchMenu(int id, Inventory inventory, Container pouch, int lockedSlot) {
        super(AmmoSupport.AMMO_POUCH_MENU.get(), id);
        this.pouch = pouch;
        this.lockedSlot = lockedSlot;
        for (int i = 0; i < AmmoPouchContents.SIZE; i++) {
            addSlot(new Slot(pouch, i, 8 + i % 9 * 18, 18 + i / 9 * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof IAmmo;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addInventorySlot(inventory, col + row * 9 + 9, 8 + col * 18, INVENTORY_Y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            addInventorySlot(inventory, col, 8 + col * 18, INVENTORY_Y + 58);
        }
    }

    private void addInventorySlot(Inventory inventory, int index, int x, int y) {
        addSlot(new Slot(inventory, index, x, y) {
            @Override
            public boolean mayPickup(Player player) {
                return index != lockedSlot;
            }
        });
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        // Number keys and the offhand key would move the open pouch without touching its slot.
        if (clickType == ClickType.SWAP && button == lockedSlot) {
            return;
        }
        if (!player.level().isClientSide() && !stillValid(player)) {
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player) || !stillValid(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index < AmmoPouchContents.SIZE
                ? moveItemStackTo(stack, AmmoPouchContents.SIZE, slots.size(), true)
                : stack.getItem() instanceof IAmmo && moveItemStackTo(stack, 0, AmmoPouchContents.SIZE, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return pouch.stillValid(player);
    }
}
