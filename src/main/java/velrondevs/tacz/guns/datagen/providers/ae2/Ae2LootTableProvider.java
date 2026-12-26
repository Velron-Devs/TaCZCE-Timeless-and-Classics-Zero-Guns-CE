package velrondevs.tacz.guns.datagen.providers.ae2;

import velrondevs.tacz.guns.datagen.providers.network.NetworkLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public class Ae2LootTableProvider extends NetworkLootTableProvider {
    public Ae2LootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, "ae2", "ae");
    }
}
