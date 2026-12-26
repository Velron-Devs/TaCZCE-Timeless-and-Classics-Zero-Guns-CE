package velrondevs.tacz.guns.compat.tooltip;

import net.minecraft.resources.ResourceLocation;
import velrondevs.tacz.guns.GunMod;

/** Every id is also a toggle of the config screen of Jade and WTHIT. */
public final class OverlayIds {
    public static final ResourceLocation GUN_SMITH_TABLE = id("gun_smith_table");
    public static final ResourceLocation NETWORK_STATUS = id("network_status");
    public static final ResourceLocation AMMO_STORAGE = id("ammo_storage");
    public static final ResourceLocation GUN_PEGBOARD = id("gun_pegboard");
    public static final ResourceLocation GUN_DISPLAY_CASE = id("gun_display_case");
    public static final ResourceLocation STATUE = id("statue");
    public static final ResourceLocation TARGET = id("target");
    public static final ResourceLocation TARGET_MINECART = id("target_minecart");

    private OverlayIds() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, path);
    }
}
