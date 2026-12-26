package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.item.GunSmithTableItem;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;

/** Item of a network table: fixed workbench id, but its own name. */
public class NetworkTableItem extends GunSmithTableItem {
    private final ResourceLocation tableId;

    public NetworkTableItem(Block block, ResourceLocation tableId) {
        super(block);
        this.tableId = tableId;
    }

    @Override
    @NotNull
    public ResourceLocation getBlockId(ItemStack block) {
        return tableId;
    }

    @Override
    public void setBlockId(ItemStack block, @Nullable ResourceLocation blockId) {
    }

    @Override
    @Nonnull
    public Component getName(@Nonnull ItemStack stack) {
        return Component.translatable(getDescriptionId(stack));
    }
}
