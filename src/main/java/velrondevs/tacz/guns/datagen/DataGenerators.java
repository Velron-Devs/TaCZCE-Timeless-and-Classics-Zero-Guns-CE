package velrondevs.tacz.guns.datagen;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.datagen.providers.*;
import velrondevs.tacz.guns.datagen.providers.ae2.Ae2BlockStateProvider;
import velrondevs.tacz.guns.datagen.providers.create.CreateRecipeProvider;
import velrondevs.tacz.guns.datagen.providers.ae2.Ae2LootTableProvider;
import velrondevs.tacz.guns.datagen.providers.ae2.Ae2RecipeProvider;
import velrondevs.tacz.guns.datagen.providers.curios.AmmoPouchItemTagsProvider;
import velrondevs.tacz.guns.datagen.providers.curios.AmmoPouchModelProvider;
import velrondevs.tacz.guns.datagen.providers.curios.AmmoPouchRecipeProvider;
import velrondevs.tacz.guns.datagen.providers.curios.AmmoPouchSlotProvider;
import velrondevs.tacz.guns.datagen.providers.curios.WirelessAmmoBoxItemTagsProvider;
import velrondevs.tacz.guns.datagen.providers.lang.TaczLanguageProvider;
import velrondevs.tacz.guns.datagen.providers.refinedstorage.RefinedStorageBlockStateProvider;
import velrondevs.tacz.guns.datagen.providers.refinedstorage.RefinedStorageLootTableProvider;
import velrondevs.tacz.guns.datagen.providers.refinedstorage.RefinedStorageRecipeProvider;
import velrondevs.tacz.guns.datagen.providers.sophisticatedbackpacks.GunLinkBackpackRecipeProvider;
import velrondevs.tacz.guns.datagen.providers.sophisticatedbackpacks.GunLinkModelProvider;
import velrondevs.tacz.guns.datagen.providers.sophisticatedstorage.GunLinkStorageRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

/** Registers every data provider of the mod. */
@EventBusSubscriber(modid = GunMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class DataGenerators {
    private DataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper files = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
        boolean server = event.includeServer();
        boolean client = event.includeClient();

        // Damage types and painting variants; their tags need the lookup that contains them
        TaczDatapackProvider datapack = generator.addProvider(server, new TaczDatapackProvider(output, lookup));
        CompletableFuture<HolderLookup.Provider> patched = datapack.getRegistryProvider();

        TaczBlockTagsProvider blockTags = generator.addProvider(server, new TaczBlockTagsProvider(output, lookup, files));
        generator.addProvider(server, new TaczItemTagsProvider(output, lookup, blockTags.contentsGetter(), files));
        generator.addProvider(server, new TaczEntityTypeTagsProvider(output, lookup, files));
        generator.addProvider(server, new TaczDamageTypeTagsProvider(output, patched, files));
        generator.addProvider(server, new TaczPaintingVariantTagsProvider(output, patched, files));
        generator.addProvider(server, new TaczRecipeProvider(output, lookup));
        generator.addProvider(server, new TaczLootTableProvider(output, lookup));
        generator.addProvider(server, new TaczLootModifierProvider(output, lookup));

        generator.addProvider(client, new TaczBlockStateProvider(output, files));
        generator.addProvider(client, new TaczItemModelProvider(output, files));
        TaczLanguageProvider.addAll(generator, client);

        // Storage networks
        generator.addProvider(server, new Ae2RecipeProvider(output, lookup));
        generator.addProvider(server, new Ae2LootTableProvider(output, lookup));
        generator.addProvider(client, new Ae2BlockStateProvider(output, files));
        generator.addProvider(server, new RefinedStorageRecipeProvider(output, lookup));
        generator.addProvider(server, new RefinedStorageLootTableProvider(output, lookup));
        generator.addProvider(client, new RefinedStorageBlockStateProvider(output, files));

        // Curios
        generator.addProvider(server, new AmmoPouchSlotProvider(output, files, lookup));
        generator.addProvider(server, new AmmoPouchItemTagsProvider(output, lookup, files));
        generator.addProvider(server, new WirelessAmmoBoxItemTagsProvider(output, lookup, files));
        generator.addProvider(server, new AmmoPouchRecipeProvider(output, lookup));
        generator.addProvider(client, new AmmoPouchModelProvider(output, files));

        // Sophisticated mods
        generator.addProvider(server, new GunLinkBackpackRecipeProvider(output, lookup));
        generator.addProvider(server, new GunLinkStorageRecipeProvider(output, lookup));
        generator.addProvider(client, new GunLinkModelProvider(output, files));

        // Create
        generator.addProvider(server, new CreateRecipeProvider(output));
    }
}
