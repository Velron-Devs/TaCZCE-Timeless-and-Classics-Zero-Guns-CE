package velrondevs.tacz.guns.compat.tooltip;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.tacz.guns.block.AbstractGunSmithTableBlock;
import velrondevs.tacz.guns.block.entity.AmmoStorageBlockEntity;
import velrondevs.tacz.guns.compat.network.NetworkTableBlockEntity;
import velrondevs.tacz.guns.inventory.AmmoStorageInventory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** What only the server knows. */
public final class OverlayServerData {
    static final String NETWORK = "tacz:network_status";
    static final String AMMO_STORAGE = "tacz:ammo_storage";

    private OverlayServerData() {
    }

    public static void networkStatus(CompoundTag data, Level level, BlockPos pos, BlockState state, ServerPlayer player) {
        // Only the root part of a multi block table is the one connected to the network
        if (state.getBlock() instanceof AbstractGunSmithTableBlock block
                && level.getBlockEntity(block.getRootPos(pos, state)) instanceof NetworkTableBlockEntity table) {
            data.putString(NETWORK, table.status(player).name());
        }
    }

    public static void ammoStorage(CompoundTag data, AmmoStorageBlockEntity storage, HolderLookup.Provider registries) {
        List<AmmoStorageInventory.Content> contents = new ArrayList<>(storage.getContents());
        contents.sort(Comparator.comparingLong(AmmoStorageInventory.Content::count).reversed());
        ListTag list = new ListTag();
        for (AmmoStorageInventory.Content content : contents) {
            CompoundTag entry = new CompoundTag();
            entry.put("Stack", content.sample().saveOptional(registries));
            entry.putLong("Count", content.count());
            list.add(entry);
        }
        CompoundTag tag = new CompoundTag();
        tag.put("Entries", list);
        tag.putLong("Used", storage.getUsedStacks());
        tag.putInt("Capacity", storage.getCapacityStacks());
        data.put(AMMO_STORAGE, tag);
    }
}
