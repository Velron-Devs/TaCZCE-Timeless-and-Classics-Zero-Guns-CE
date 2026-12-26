package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Network tables share the model of the basic ones but have their own texture. */
public final class NetworkTableTextures {
    private NetworkTableTextures() {
    }

    public static ResourceLocation of(Block block, ResourceLocation fallback) {
        if (!(block instanceof NetworkTableBlock)) {
            return fallback;
        }
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "textures/entity/network/" + name + ".png");
    }

    public static ResourceLocation of(ItemStack stack, ResourceLocation fallback) {
        return stack.getItem() instanceof NetworkTableItem item ? of(item.getBlock(), fallback) : fallback;
    }
}
