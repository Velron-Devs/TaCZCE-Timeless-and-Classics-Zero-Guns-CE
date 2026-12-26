package velrondevs.tacz.guns.datagen.providers.refinedstorage;

import velrondevs.tacz.guns.datagen.providers.network.NetworkBlockStateProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class RefinedStorageBlockStateProvider extends NetworkBlockStateProvider {
    public RefinedStorageBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, files, "refinedstorage", "rs");
    }
}
