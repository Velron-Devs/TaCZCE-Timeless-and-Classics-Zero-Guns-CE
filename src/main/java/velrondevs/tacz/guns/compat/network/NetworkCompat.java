package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.compat.ae2.Ae2Compat;
import velrondevs.tacz.guns.compat.network.client.NetworkTableClient;
import velrondevs.tacz.guns.compat.network.message.ClientMessageNetworkQuery;
import velrondevs.tacz.guns.compat.network.message.ServerMessageNetworkCounts;
import velrondevs.tacz.guns.compat.refinedstorage.RefinedStorageCompat;
import velrondevs.tacz.guns.init.ModCreativeTabs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

/** Entry point of the optional storage network integrations. */
public final class NetworkCompat {
    private static final String AE2_ID = "ae2";
    private static final String REFINED_STORAGE_ID = "refinedstorage";

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, GunMod.MOD_ID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WirelessAmmoCache>> AMMO_CACHE =
            COMPONENTS.registerComponentType("wireless_ammo_cache", builder -> builder
                    .persistent(WirelessAmmoCache.CODEC)
                    .networkSynchronized(WirelessAmmoCache.STREAM_CODEC));

    private static boolean active;

    private NetworkCompat() {
    }

    public static boolean isActive() {
        return active;
    }

    public static void init(IEventBus bus, ModContainer container) {
        boolean ae2 = ModList.get().isLoaded(AE2_ID);
        boolean refinedStorage = ModList.get().isLoaded(REFINED_STORAGE_ID);
        bus.addListener(NetworkCompat::registerPayloads);
        if (!ae2 && !refinedStorage) {
            return;
        }
        active = true;
        COMPONENTS.register(bus);
        container.registerConfig(ModConfig.Type.SERVER, NetworkConfig.SPEC, NetworkConfig.FILE);
        if (ae2) {
            Ae2Compat.init(bus);
        }
        if (refinedStorage) {
            RefinedStorageCompat.init(bus);
        }
    }

    /** Registers the renderer and creative tab entries of one mod's content. */
    public static void addContent(IEventBus bus, NetworkTableSet<?> tables, List<Supplier<? extends Item>> extraItems) {
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(ModCreativeTabs.OTHER_TAB.getKey())) {
                tables.items().forEach(item -> event.accept(item.get()));
                extraItems.forEach(item -> event.accept(item.get()));
            }
        });
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NetworkTableClient.registerRenderer(bus, tables);
        }
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ClientMessageNetworkQuery.TYPE, ClientMessageNetworkQuery.STREAM_CODEC, ClientMessageNetworkQuery::handle);
        registrar.playToClient(ServerMessageNetworkCounts.TYPE, ServerMessageNetworkCounts.STREAM_CODEC, ServerMessageNetworkCounts::handle);
    }
}
