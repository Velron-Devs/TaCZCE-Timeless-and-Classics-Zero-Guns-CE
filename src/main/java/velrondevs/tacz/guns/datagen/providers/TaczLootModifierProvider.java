package velrondevs.tacz.guns.datagen.providers;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.loot.LootTableInjectorModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;

import java.util.concurrent.CompletableFuture;

public class TaczLootModifierProvider extends GlobalLootModifierProvider {
    public TaczLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, GunMod.MOD_ID);
    }

    @Override
    protected void start() {
        add("loot_table_injector", new LootTableInjectorModifier(new LootItemCondition[0]));
    }
}
