package velrondevs.tacz.guns.ammo.pouch;

import velrondevs.tacz.guns.ammo.AmmoSupport;
import velrondevs.tacz.guns.compat.sophisticated.SophisticatedSetup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

public class AmmoPouchItem extends Item implements ICurioItem {
    public AmmoPouchItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return SophisticatedSetup.tryLinkStorage(stack, context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean unlink = player.isSecondaryUseActive() && stack.has(AmmoSupport.LINKED_STORAGE)
                && getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getType() == HitResult.Type.MISS;
        if (player instanceof ServerPlayer serverPlayer) {
            if (unlink) {
                stack.remove(AmmoSupport.LINKED_STORAGE);
                player.displayClientMessage(Component.translatable("message.tacz.ammo_pouch.unlinked"), true);
            } else {
                AmmoPouches.openHeld(serverPlayer, hand);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        long rounds = AmmoPouchContents.read(stack).stream().mapToLong(ItemStack::getCount).sum();
        tooltip.add(Component.translatable("tooltip.tacz.ammo_pouch.rounds", rounds).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.tacz.ammo_pouch.usage").withStyle(ChatFormatting.GRAY));
        GlobalPos linked = stack.get(AmmoSupport.LINKED_STORAGE);
        if (linked != null) {
            tooltip.add(Component.translatable("tooltip.tacz.ammo_pouch.linked",
                    linked.pos().toShortString(), linked.dimension().location().toString()).withStyle(ChatFormatting.AQUA));
        }
    }
}
