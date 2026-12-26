package velrondevs.tacz.guns.ammo;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.ammo.external.ExternalAmmoSources;
import velrondevs.tacz.guns.ammo.pouch.AmmoPouchItem;
import velrondevs.tacz.guns.ammo.pouch.AmmoPouchMenu;
import velrondevs.tacz.guns.ammo.pouch.AmmoPouchSource;
import velrondevs.tacz.guns.compat.sophisticated.SophisticatedSetup;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the ammo pouch and of the optional backpack and storage links. */
public final class AmmoSupport {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GunMod.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, GunMod.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, GunMod.MOD_ID);

    public static final DeferredItem<AmmoPouchItem> AMMO_POUCH = ITEMS.register("ammo_pouch", AmmoPouchItem::new);

    public static final DeferredHolder<MenuType<?>, MenuType<AmmoPouchMenu>> AMMO_POUCH_MENU =
            MENUS.register("ammo_pouch_menu", () -> IMenuTypeExtension.create(AmmoPouchMenu::new));

    /** Position of the storage that the pouch draws from. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINKED_STORAGE =
            COMPONENTS.registerComponentType("linked_storage", builder -> builder
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC));

    private AmmoSupport() {
    }

    public static void register(IEventBus bus) {
        ExternalAmmoSources.register(new AmmoPouchSource());
        SophisticatedSetup.register(ITEMS);
        COMPONENTS.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
    }

    public static void fillCreativeTab(CreativeModeTab.Output output) {
        ITEMS.getEntries().forEach(item -> output.accept(item.get()));
    }
}
