package velrondevs.tacz.guns.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ViewGroup;
import velrondevs.tacz.guns.block.entity.AmmoStorageBlockEntity;
import velrondevs.tacz.guns.compat.tooltip.OverlayIds;
import velrondevs.tacz.guns.compat.tooltip.OverlayServerData;

import java.util.List;

enum JadeServerData implements IServerDataProvider<BlockAccessor> {
    NETWORK_STATUS(OverlayIds.NETWORK_STATUS) {
        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getPlayer() instanceof ServerPlayer player) {
                OverlayServerData.networkStatus(data, accessor.getLevel(), accessor.getPosition(), accessor.getBlockState(), player);
            }
        }
    },
    AMMO_STORAGE(OverlayIds.AMMO_STORAGE) {
        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof AmmoStorageBlockEntity storage) {
                OverlayServerData.ammoStorage(data, storage, accessor.getLevel().registryAccess());
            }
        }
    };

    private final ResourceLocation uid;

    JadeServerData(ResourceLocation uid) {
        this.uid = uid;
    }

    @Override
    public ResourceLocation getUid() {
        return uid;
    }

    /** Replaces Jade's generic item list, which would repeat the ammo with truncated counts. */
    enum HiddenItemStorage implements IServerExtensionProvider<ItemStack> {
        INSTANCE;

        @Override
        public List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
            return List.of();
        }

        @Override
        public ResourceLocation getUid() {
            return OverlayIds.AMMO_STORAGE;
        }
    }
}
