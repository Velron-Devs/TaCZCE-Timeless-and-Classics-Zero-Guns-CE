package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.google.common.collect.Maps;
import com.google.gson.JsonParseException;
import velrondevs.tacz.guns.GunMod;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class PlayerAnimatorAssetManager extends SimplePreparableReloadListener<Map<ResourceLocation, HashMap<String, TaczAnimation>>> {
    private static PlayerAnimatorAssetManager INSTANCE;

    private final FileToIdConverter filetoidconverter = new FileToIdConverter("player_animator", ".json");
    private final HashMap<ResourceLocation, HashMap<String, TaczAnimation>> animations = new HashMap<>();

    public static PlayerAnimatorAssetManager get() {
        if (INSTANCE == null) {
            INSTANCE = new PlayerAnimatorAssetManager();
        }
        return INSTANCE;
    }

    void putAnimation(ResourceLocation id, InputStream stream) throws IOException {
        for (TaczAnimation animation : TaczAnimationParser.parse(stream)) {
            animations.computeIfAbsent(id, k -> Maps.newHashMap()).put(animation.name, animation);
        }
    }

    Optional<TaczAnimation> getAnimations(ResourceLocation id, String name) {
        var animationHashMap = this.animations.get(id);
        if (animationHashMap == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(animationHashMap.get(name));
    }

    public boolean containsKey(ResourceLocation id) {
        return animations.containsKey(id);
    }

    public void clearAll() {
        animations.clear();
    }

    @Override
    protected Map<ResourceLocation, HashMap<String, TaczAnimation>> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, HashMap<String, TaczAnimation>> output = Maps.newHashMap();
        for(Map.Entry<ResourceLocation, Resource> entry : filetoidconverter.listMatchingResources(manager).entrySet()) {
            ResourceLocation resourcelocation = entry.getKey();
            ResourceLocation resourcelocation1 = filetoidconverter.fileToId(resourcelocation);

            try (InputStream stream = entry.getValue().open()) {
                for (TaczAnimation animation : TaczAnimationParser.parse(stream)) {
                    output.computeIfAbsent(resourcelocation1, k -> Maps.newHashMap()).put(animation.name, animation);
                }
            } catch (IllegalArgumentException | IOException | JsonParseException jsonparseexception) {
                GunMod.LOGGER.warn("Failed to player animation file: {}, entry: {}", resourcelocation, entry, jsonparseexception);
            }
        }
        return output;
    }

    @Override
    protected void apply(Map<ResourceLocation, HashMap<String, TaczAnimation>> map, ResourceManager manager, ProfilerFiller profiler) {
        animations.clear();
        animations.putAll(map);
    }
}
