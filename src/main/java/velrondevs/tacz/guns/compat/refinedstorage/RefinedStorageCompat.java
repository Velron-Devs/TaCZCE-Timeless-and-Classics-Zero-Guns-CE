package velrondevs.tacz.guns.compat.refinedstorage;

import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.compat.network.NetworkCompat;
import velrondevs.tacz.guns.compat.network.NetworkTableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Refined Storage content. Only touched when Refined Storage is loaded. */
public final class RefinedStorageCompat {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GunMod.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GunMod.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GunMod.MOD_ID);

    private static final NetworkTableSet<RefinedStorageTableBlockEntity> TABLES =
            new NetworkTableSet<>(BLOCKS, ITEMS, BLOCK_ENTITIES, "rs", RefinedStorageTableBlockEntity::new);
    private static final DeferredItem<RefinedStorageWirelessAmmoBoxItem> WIRELESS_AMMO_BOX =
            ITEMS.register("rs_wireless_ammo_box", RefinedStorageWirelessAmmoBoxItem::new);

    private RefinedStorageCompat() {
    }

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        NetworkCompat.addContent(bus, TABLES, List.of(WIRELESS_AMMO_BOX));
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(
                RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
                TABLES.blockEntityType(), (table, side) -> table.containerProvider()));
    }
}
