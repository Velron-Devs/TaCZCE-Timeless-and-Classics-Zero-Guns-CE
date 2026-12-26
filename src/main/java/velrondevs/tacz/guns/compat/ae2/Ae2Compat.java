package velrondevs.tacz.guns.compat.ae2;

import appeng.api.AECapabilities;
import appeng.api.features.GridLinkables;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.compat.network.NetworkCompat;
import velrondevs.tacz.guns.compat.network.NetworkTableSet;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Applied Energistics 2 content. Only touched when AE2 is loaded. */
public final class Ae2Compat {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GunMod.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GunMod.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GunMod.MOD_ID);

    private static final NetworkTableSet<Ae2TableBlockEntity> TABLES =
            new NetworkTableSet<>(BLOCKS, ITEMS, BLOCK_ENTITIES, "ae", Ae2TableBlockEntity::new);
    private static final DeferredItem<Ae2WirelessAmmoBoxItem> WIRELESS_AMMO_BOX =
            ITEMS.register("ae_wireless_ammo_box", Ae2WirelessAmmoBoxItem::new);

    private Ae2Compat() {
    }

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        NetworkCompat.addContent(bus, TABLES, List.of(WIRELESS_AMMO_BOX));
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST, TABLES.blockEntityType(), (table, context) -> table));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Ae2Compat::registerLinking));
    }

    /** Lets the box be linked in the slot of a wireless access point, like a wireless terminal. */
    private static void registerLinking() {
        GridLinkables.register(WIRELESS_AMMO_BOX.get(), new IGridLinkableHandler() {
            @Override
            public boolean canLink(ItemStack stack) {
                return stack.getItem() instanceof Ae2WirelessAmmoBoxItem;
            }

            @Override
            public void link(ItemStack stack, GlobalPos pos) {
                stack.set(AEComponents.WIRELESS_LINK_TARGET, pos);
            }

            @Override
            public void unlink(ItemStack stack) {
                stack.remove(AEComponents.WIRELESS_LINK_TARGET);
            }
        });
    }
}
