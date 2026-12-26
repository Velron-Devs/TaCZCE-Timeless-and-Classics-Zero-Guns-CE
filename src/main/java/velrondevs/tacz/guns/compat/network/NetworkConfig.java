package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.config.ConfigPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

/** config/TACZ/tacz-network.toml */
public final class NetworkConfig {
    public static final String FILE = ConfigPaths.FOLDER + "/tacz-network.toml";
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue AE2_TABLE_IDLE_POWER;
    public static final ModConfigSpec.IntValue RS_TABLE_ENERGY_USAGE;
    public static final ModConfigSpec.IntValue RS_WIRELESS_ENERGY_PER_ROUND;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        AE2_TABLE_IDLE_POWER = builder.comment("Idle power (AE/t) of a gun table connected to an ME network")
                .defineInRange("Ae2TableIdlePower", 2.0, 0.0, 1000.0);
        RS_TABLE_ENERGY_USAGE = builder.comment("Energy usage (FE/t) of a gun table connected to a Refined Storage network")
                .defineInRange("RefinedStorageTableEnergyUsage", 4, 0, 10000);
        RS_WIRELESS_ENERGY_PER_ROUND = builder.comment("Network energy (FE) drained per round pulled by the Refined Storage wireless ammo box")
                .defineInRange("RefinedStorageWirelessEnergyPerRound", 1, 0, 10000);
        SPEC = builder.build();
    }

    private NetworkConfig() {
    }
}
