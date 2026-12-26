package velrondevs.tacz.guns.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import velrondevs.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * config/TACZ/gun-toggle.toml: one entry per gun id, false disables that gun.
 * The server owns the file; clients receive the disabled ids through the network.
 */
public final class GunToggleConfig {
    private static final String SECTION = "guns";
    private static volatile Set<ResourceLocation> disabled = Set.of();

    private GunToggleConfig() {
    }

    /** Reads the file and adds the guns that are not listed yet as enabled. */
    public static void load(Collection<ResourceLocation> gunIds) {
        Path path = ConfigPaths.folder().resolve("gun-toggle.toml");
        try {
            Files.createDirectories(path.getParent());
            try (CommentedFileConfig config = CommentedFileConfig.builder(path).sync().preserveInsertionOrder().build()) {
                config.load();
                Set<ResourceLocation> result = new HashSet<>();
                gunIds.stream().sorted().forEach(id -> {
                    List<String> key = List.of(SECTION, id.toString());
                    Object value = config.get(key);
                    if (value == null) {
                        config.set(key, true);
                    } else if (Boolean.FALSE.equals(value)) {
                        result.add(id);
                    }
                });
                config.setComment(List.of(SECTION), " false = the gun is disabled. Apply changes with /reload");
                config.save();
                disabled = Set.copyOf(result);
            }
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("tacz").error("Could not read {}", path, e);
        }
    }

    public static Set<ResourceLocation> getDisabled() {
        return disabled;
    }

    /** Client side: applies the list sent by the server. */
    public static void setDisabled(Collection<ResourceLocation> gunIds) {
        disabled = Set.copyOf(gunIds);
    }

    public static boolean isDisabled(ResourceLocation gunId) {
        return disabled.contains(gunId);
    }

    public static boolean isDisabled(ItemStack stack) {
        IGun gun = IGun.getIGunOrNull(stack);
        return gun != null && isDisabled(gun.getGunId(stack));
    }
}
