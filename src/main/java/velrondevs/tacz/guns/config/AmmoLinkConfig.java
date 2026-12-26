package velrondevs.tacz.guns.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server settings of the ammo pouch link, written to config/TACZ/tacz-server.toml. */
public final class AmmoLinkConfig {
    public static ModConfigSpec.IntValue LINKED_STORAGE_RANGE;

    private AmmoLinkConfig() {
    }

    public static void init(ModConfigSpec.Builder builder) {
        builder.push("ammo_link");
        LINKED_STORAGE_RANGE = builder
                .comment("Maximum distance in blocks between the player and the Sophisticated Storage linked to the ammo pouch")
                .defineInRange("LinkedStorageRange", 32, 1, 256);
        builder.pop();
    }
}
