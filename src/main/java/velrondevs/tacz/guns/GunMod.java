package velrondevs.tacz.guns;

import velrondevs.tacz.guns.api.resource.ResourceManager;
import velrondevs.tacz.guns.config.ClientConfig;
import velrondevs.tacz.guns.config.CommonConfig;
import velrondevs.tacz.guns.config.ConfigPaths;
import velrondevs.tacz.guns.config.PreLoadConfig;
import velrondevs.tacz.guns.config.ServerConfig;
import velrondevs.tacz.guns.init.*;
import velrondevs.tacz.guns.resource.GunPackLoader;
import velrondevs.tacz.guns.resource.modifier.AttachmentPropertyManager;
import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(GunMod.MOD_ID)
public class GunMod {
    public static final String MOD_ID = "tacz";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    /**
     * 默认模型包文件夹
     */
    public static final String DEFAULT_GUN_PACK_NAME = "tacz_default_gun";

    public static net.neoforged.fml.ModContainer container;

    public GunMod(IEventBus bus, net.neoforged.fml.ModContainer container) {
        GunMod.container = container;
        ConfigPaths.migrateOldFiles();
        container.registerConfig(ModConfig.Type.STARTUP, PreLoadConfig.spec, ConfigPaths.PRE);
        container.registerConfig(ModConfig.Type.COMMON, CommonConfig.init(), ConfigPaths.COMMON);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.spec, ConfigPaths.SERVER);
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.init(), ConfigPaths.CLIENT);

        Dist side = FMLLoader.getDist();
        GunPackLoader.INSTANCE.packType = side.isClient() ? PackType.CLIENT_RESOURCES : PackType.SERVER_DATA;

        CapabilityRegistry.ATTACHMENT_TYPES.register(bus);
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.TILE_ENTITIES.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITY_TYPES.register(bus);
        ModIngredientTypes.INGREDIENT_TYPES.register(bus);
        ModRecipe.RECIPE_SERIALIZERS.register(bus);
        ModRecipe.RECIPE_TYPES.register(bus);
        ModLootModifiers.LOOT_MODIFIER_SERIALIZERS.register(bus);
        ModContainer.CONTAINER_TYPE.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModParticles.PARTICLE_TYPES.register(bus);
        ModAttributes.ATTRIBUTES.register(bus);
        velrondevs.tacz.guns.ammo.AmmoSupport.register(bus);
        ModPainting.PAINTINGS.register(bus);
        velrondevs.tacz.guns.compat.network.NetworkCompat.init(bus, container);

        registerDefaultExtraGunPack();
        AttachmentPropertyManager.registerModifier();
    }

    private static void registerDefaultExtraGunPack() {
        String jarDefaultPackPath = String.format("/assets/%s/custom/%s", GunMod.MOD_ID, DEFAULT_GUN_PACK_NAME);
        ResourceManager.registerExportResource(GunMod.class, jarDefaultPackPath);
    }
}
