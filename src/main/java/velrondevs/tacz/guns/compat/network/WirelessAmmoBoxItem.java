package velrondevs.tacz.guns.compat.network;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

/** An ammo box that holds nothing: guns reload straight from the linked network. */
public abstract class WirelessAmmoBoxItem extends Item implements ICurioItem {
    private static final int REFRESH_TICKS = 10;

    protected WirelessAmmoBoxItem() {
        super(new Item.Properties().stacksTo(1));
    }

    /** The linked network, or null when unlinked, out of range, unpowered or not allowed. */
    @Nullable
    protected abstract MaterialNetwork connect(ServerPlayer player, ItemStack box);

    protected abstract boolean isLinked(ItemStack box);

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        refresh(stack, entity);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        refresh(stack, slotContext.entity());
    }

    private void refresh(ItemStack stack, Entity entity) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        ItemStack gun = player.getMainHandItem();
        ResourceLocation ammo = WirelessAmmoSupply.ammoIdOf(gun);
        if (ammo == null) {
            return;
        }
        WirelessAmmoCache cache = stack.get(NetworkCompat.AMMO_CACHE.get());
        if (cache == null || !cache.ammo().equals(ammo) || player.tickCount % REFRESH_TICKS == 0) {
            WirelessAmmoSupply.updateCache(player, stack, this, gun, ammo);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(isLinked(stack)
                ? "tooltip.tacz.wireless_ammo_box.linked"
                : "tooltip.tacz.wireless_ammo_box.unlinked").withStyle(ChatFormatting.GRAY));
    }
}
