package velrondevs.tacz.guns.config;

import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * All configuration files of the mod live in config/TACZ.
 */
public final class ConfigPaths {
    public static final String FOLDER = "TACZ";
    public static final String PRE = FOLDER + "/tacz-pre.toml";
    public static final String COMMON = FOLDER + "/tacz-common.toml";
    public static final String SERVER = FOLDER + "/tacz-server.toml";
    public static final String CLIENT = FOLDER + "/tacz-client.toml";

    private ConfigPaths() {
    }

    public static Path folder() {
        return FMLPaths.CONFIGDIR.get().resolve(FOLDER);
    }

    /**
     * Moves the files written by older versions into config/TACZ, without overwriting newer ones.
     */
    public static void migrateOldFiles() {
        Path config = FMLPaths.CONFIGDIR.get();
        for (String name : new String[]{PRE, COMMON, SERVER, CLIENT}) {
            move(config.resolve(name.substring(FOLDER.length() + 1)), config.resolve(name));
        }
        move(config.resolve("tacz/gunpack-conversion-rules.json"), folder().resolve("gunpack-conversion-rules.json"));
    }

    private static void move(Path from, Path to) {
        if (!Files.isRegularFile(from) || Files.exists(to)) {
            return;
        }
        try {
            Files.createDirectories(to.getParent());
            Files.move(from, to);
        } catch (IOException e) {
            LogManager.getLogger("tacz").warn("Could not move {} to {}", from, to, e);
        }
    }
}
