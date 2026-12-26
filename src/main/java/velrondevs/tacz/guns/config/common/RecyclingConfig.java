package velrondevs.tacz.guns.config.common;

import net.neoforged.neoforge.common.ModConfigSpec;

public class RecyclingConfig {
    public static ModConfigSpec.BooleanValue ENABLED;
    public static ModConfigSpec.IntValue RETURN_PERCENT;

    public static void init(ModConfigSpec.Builder builder) {
        builder.push("recycling");

        builder.comment("Recycle empty guns and ammo in the crushers of Create, Mekanism and Oritech. Applied on /reload.");
        ENABLED = builder.define("Enabled", true);

        builder.comment("Percentage of the crafting materials that recycling gives back. Applied on /reload.");
        RETURN_PERCENT = builder.defineInRange("ReturnPercent", 50, 0, 90);

        builder.pop();
    }
}
