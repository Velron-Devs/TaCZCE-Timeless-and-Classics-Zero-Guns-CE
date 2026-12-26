package velrondevs.tacz.guns.datagen.providers.ae2;

import velrondevs.tacz.guns.datagen.providers.network.NetworkBlockStateProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class Ae2BlockStateProvider extends NetworkBlockStateProvider {
    public Ae2BlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, files, "ae2", "ae");
    }
}
