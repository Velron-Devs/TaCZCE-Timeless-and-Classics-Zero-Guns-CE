package velrondevs.tacz.guns.compat.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import velrondevs.tacz.guns.api.DefaultAssets;
import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.block.AbstractGunSmithTableBlock;
import velrondevs.tacz.guns.block.GunDisplayCaseBlock;
import velrondevs.tacz.guns.block.GunDisplayCaseSlotHelper;
import velrondevs.tacz.guns.block.GunPegboardSlotHelper;
import velrondevs.tacz.guns.block.StatueBlock;
import velrondevs.tacz.guns.block.TargetBlock;
import velrondevs.tacz.guns.block.entity.AmmoStorageBlockEntity;
import velrondevs.tacz.guns.block.entity.GunDisplayBlockEntity;
import velrondevs.tacz.guns.block.entity.GunDisplayCaseBlockEntity;
import velrondevs.tacz.guns.block.entity.GunPegboardBlockEntity;
import velrondevs.tacz.guns.block.entity.GunSmithTableBlockEntity;
import velrondevs.tacz.guns.block.entity.StatueBlockEntity;
import velrondevs.tacz.guns.block.entity.TargetBlockEntity;
import velrondevs.tacz.guns.client.resource.ClientAssetsManager;
import velrondevs.tacz.guns.client.resource.pojo.PackInfo;
import velrondevs.tacz.guns.compat.network.NetworkTableBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Content of the overlay of every block and entity of the mod. Only called on the client. */
public final class BlockOverlays {
    private static final int SHORT_AMMO_LIST = 5;
    private static final int SHORT_ITEM_LIST = 4;

    private BlockOverlays() {
    }

    /** Content pack and recipe categories of a workbench. */
    public static void gunSmithTable(OverlayLines lines, OverlayTarget target) {
        if (!(target.state().getBlock() instanceof AbstractGunSmithTableBlock block)
                || !(target.level().getBlockEntity(block.getRootPos(target.pos(), target.state()))
                instanceof GunSmithTableBlockEntity table)) {
            return;
        }
        ResourceLocation id = table.getId() == null ? DefaultAssets.DEFAULT_BLOCK_ID : table.getId();
        TimelessAPI.getCommonBlockIndex(id).ifPresent(index -> lines.text(
                Component.translatable("tacz.overlay.categories", index.getData().getTabs().size())));
        PackInfo pack = ClientAssetsManager.INSTANCE.getPackInfo(id);
        if (pack != null) {
            lines.text(Component.translatable("tacz.overlay.content_pack", Component.translatable(pack.getName()))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    /** Connection state of the ME and Refined Storage tables. */
    public static void networkStatus(OverlayLines lines, OverlayTarget target) {
        if (!target.data().contains(OverlayServerData.NETWORK)) {
            return;
        }
        String status = target.data().getString(OverlayServerData.NETWORK);
        String block = BuiltInRegistries.BLOCK.getKey(target.state().getBlock()).getPath();
        String network = block.startsWith("ae_") ? "tacz.overlay.network.ae2" : "tacz.overlay.network.rs";
        boolean online = NetworkTableBlockEntity.Status.ONLINE.name().equals(status);
        lines.text(Component.translatable(network, Component
                .translatable("tacz.overlay.network.status." + status.toLowerCase(Locale.ROOT))
                .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED)));
    }

    public static void ammoStorage(OverlayLines lines, OverlayTarget target) {
        if (!target.data().contains(OverlayServerData.AMMO_STORAGE)) {
            return;
        }
        CompoundTag tag = target.data().getCompound(OverlayServerData.AMMO_STORAGE);
        ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
        lines.text(Component.translatable("gui.tacz.ammo_storage.capacity_detail", tag.getLong("Used"), tag.getInt("Capacity")));
        if (list.isEmpty()) {
            lines.text(empty());
            return;
        }
        lines.text(Component.translatable("gui.tacz.ammo_storage.types", list.size(), AmmoStorageBlockEntity.MAX_AMMO_TYPES));
        int shown = target.details() ? list.size() : Math.min(SHORT_AMMO_LIST, list.size());
        for (int i = 0; i < shown; i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(target.level().registryAccess(), entry.getCompound("Stack"));
            if (!stack.isEmpty()) {
                lines.item(stack, Component.translatable("tacz.overlay.entry", stack.getHoverName(), entry.getLong("Count")));
            }
        }
        more(lines, list.size() - shown);
    }

    public static void gunPegboard(OverlayLines lines, OverlayTarget target) {
        if (target.level().getBlockEntity(target.pos()) instanceof GunPegboardBlockEntity pegboard) {
            int aimed = GunPegboardSlotHelper.getSlot(target.state(), target.pos(), target.hit());
            display(lines, target, pegboard, GunPegboardBlockEntity.SLOT_COUNT, aimed);
        }
    }

    public static void gunDisplayCase(OverlayLines lines, OverlayTarget target) {
        boolean locked = target.state().getValue(GunDisplayCaseBlock.LOCKED);
        lines.text(Component.translatable(locked ? "tacz.overlay.locked" : "tacz.overlay.unlocked")
                .withStyle(locked ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        if (target.level().getBlockEntity(target.pos()) instanceof GunDisplayCaseBlockEntity displayCase) {
            int aimed = GunDisplayCaseSlotHelper.getSlot(target.state(), target.pos(), target.hit());
            display(lines, target, displayCase, GunDisplayCaseBlockEntity.SLOT_COUNT, aimed);
        }
    }

    /** The item being looked at and everything else on display. */
    private static void display(OverlayLines lines, OverlayTarget target, GunDisplayBlockEntity display, int slots, int aimed) {
        List<ItemStack> items = new ArrayList<>();
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = display.getItem(slot);
            if (!stack.isEmpty()) {
                items.add(stack);
            }
        }
        if (items.isEmpty()) {
            lines.text(empty());
            return;
        }
        ItemStack selected = aimed < 0 ? ItemStack.EMPTY : display.getItem(aimed);
        if (!selected.isEmpty()) {
            GunLines.item(lines, selected);
            GunLines.details(lines, selected, target.level().registryAccess(), target.details());
        }
        lines.text(Component.translatable("tacz.overlay.displayed", items.size()));
        // With an aimed item the full list is only shown on demand
        if (!selected.isEmpty() && !target.details()) {
            return;
        }
        int shown = target.details() ? items.size() : Math.min(SHORT_ITEM_LIST, items.size());
        for (int i = 0; i < shown; i++) {
            GunLines.item(lines, items.get(i));
        }
        more(lines, items.size() - shown);
    }

    /** The gun held by a statue. */
    public static void statue(OverlayLines lines, OverlayTarget target) {
        BlockPos pos = target.state().getValue(StatueBlock.HALF) == DoubleBlockHalf.UPPER
                ? target.pos().below() : target.pos();
        if (!(target.level().getBlockEntity(pos) instanceof StatueBlockEntity statue)) {
            return;
        }
        ItemStack gun = statue.getGunItem();
        if (gun.isEmpty()) {
            lines.text(empty());
            return;
        }
        GunLines.item(lines, gun);
        GunLines.details(lines, gun, target.level().registryAccess(), target.details());
    }

    /** Standing or down, redstone output, skin and distance of a shooting target. */
    public static void target(OverlayLines lines, OverlayTarget target) {
        boolean stand = target.state().getValue(TargetBlock.STAND);
        lines.text(Component.translatable(stand ? "tacz.overlay.target.standing" : "tacz.overlay.target.down")
                .withStyle(stand ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (!stand) {
            lines.text(Component.translatable("tacz.overlay.target.redstone", target.state().getValue(TargetBlock.OUTPUT_POWER)));
        }
        BlockPos pos = target.state().getValue(TargetBlock.HALF) == DoubleBlockHalf.UPPER
                ? target.pos().below() : target.pos();
        if (target.level().getBlockEntity(pos) instanceof TargetBlockEntity entity && entity.getCustomName() != null) {
            lines.text(Component.translatable("tacz.overlay.target.skin", entity.getCustomName()));
        }
        // Same measure as the hit message
        lines.text(distance(target.hit(), target.player().position()));
    }

    public static void targetMinecart(OverlayLines lines, Entity minecart, Player player) {
        Component name = minecart.getCustomName();
        if (name != null) {
            lines.text(Component.translatable("tacz.overlay.target.skin", name));
        }
        lines.text(distance(minecart.position(), player.position()));
    }

    private static Component distance(Vec3 from, Vec3 to) {
        return Component.translatable("tacz.overlay.target.distance", String.format(Locale.ROOT, "%.1f", from.distanceTo(to)));
    }

    private static Component empty() {
        return Component.translatable("tacz.overlay.empty").withStyle(ChatFormatting.GRAY);
    }

    private static void more(OverlayLines lines, int hidden) {
        if (hidden > 0) {
            lines.text(Component.translatable("tacz.overlay.more", hidden).withStyle(ChatFormatting.GRAY));
        }
    }
}
