package velrondevs.tacz.guns.compat.sophisticated;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import java.util.List;
import java.util.function.Consumer;

/** Marks a backpack or storage whose ammo can be used to reload guns. */
public class GunLinkUpgradeItem extends UpgradeItemBase<GunLinkUpgradeItem.Wrapper> {
    private static final UpgradeType<Wrapper> TYPE = new UpgradeType<>(Wrapper::new);

    private static final IUpgradeCountLimitConfig ONE_PER_STORAGE = new IUpgradeCountLimitConfig() {
        @Override
        public int getMaxUpgradesPerStorage(String storageType, ResourceLocation upgradeRegistryName) {
            return 1;
        }

        @Override
        public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup upgradeGroup) {
            return Integer.MAX_VALUE;
        }
    };

    /** Kept here so that no class that loads without Sophisticated has to verify this item. */
    static void register(DeferredRegister.Items items) {
        items.register("gun_link_upgrade", GunLinkUpgradeItem::new);
    }

    public GunLinkUpgradeItem() {
        super(ONE_PER_STORAGE);
    }

    @Override
    public UpgradeType<Wrapper> getType() {
        return TYPE;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }

    public static boolean isLinked(IStorageWrapper storage) {
        return storage.getUpgradeHandler().getTypeWrappers(TYPE).stream().anyMatch(Wrapper::isEnabled);
    }

    public static class Wrapper extends UpgradeWrapperBase<Wrapper, GunLinkUpgradeItem> {
        public Wrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
            super(storageWrapper, upgrade, upgradeSaveHandler);
        }
    }
}
