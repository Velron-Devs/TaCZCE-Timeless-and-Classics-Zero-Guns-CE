package velrondevs.tacz.guns.config;

import velrondevs.tacz.guns.config.common.AmmoConfig;
import velrondevs.tacz.guns.config.common.GunConfig;
import velrondevs.tacz.guns.config.common.OtherConfig;
import velrondevs.tacz.guns.config.common.RecyclingConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class CommonConfig {
    public static ModConfigSpec COMMON_CONFIG_SPEC;

    public static ModConfigSpec init() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        GunConfig.init(builder);
        AmmoConfig.init(builder);
        OtherConfig.init(builder);
        RecyclingConfig.init(builder);
        COMMON_CONFIG_SPEC = builder.build();
        return COMMON_CONFIG_SPEC;
    }
}
