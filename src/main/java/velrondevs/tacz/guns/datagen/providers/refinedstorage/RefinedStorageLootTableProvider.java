package velrondevs.tacz.guns.datagen.providers.refinedstorage;

import velrondevs.tacz.guns.datagen.providers.network.NetworkLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public class RefinedStorageLootTableProvider extends NetworkLootTableProvider {
    public RefinedStorageLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "refinedstorage", "rs");
    }
}
