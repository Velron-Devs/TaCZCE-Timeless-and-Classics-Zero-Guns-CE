package velrondevs.tacz.guns.datagen.providers.neoforge;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.tacz.guns.compat.network.NetworkConfig;
import velrondevs.tacz.guns.config.ClientConfig;
import velrondevs.tacz.guns.config.CommonConfig;
import velrondevs.tacz.guns.config.PreLoadConfig;
import velrondevs.tacz.guns.config.ServerConfig;
import velrondevs.tacz.guns.datagen.providers.lang.TaczLanguageProvider;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Names used by NeoForge's config screen. Every option of the config files gets an entry, so none shows
 * as a raw translation key; the tooltips come from the config comments.
 */
public final class ConfigScreenTranslations {
    private ConfigScreenTranslations() {
    }

    public static void english(TaczLanguageProvider lang) {
        add(lang, "Timeless & Classics Guns: Zero Config", "Pack loading", "Common", "Server", "Client", "Storage networks", Map.of());
    }

    public static void spanish(TaczLanguageProvider lang) {
        add(lang, "Configuración de Timeless & Classics Guns: Zero", "Carga de paquetes", "Común", "Servidor", "Cliente",
                "Redes de almacenamiento", Map.ofEntries(
                        Map.entry("HoldToAim", "Mantener para apuntar"),
                        Map.entry("HoldToCrawl", "Mantener para arrastrarse"),
                        Map.entry("AutoReload", "Recarga automática"),
                        Map.entry("EnableLaserFadeOut", "Desvanecer el láser"),
                        Map.entry("RenderMuzzleSmoke", "Mostrar humo del cañón"),
                        Map.entry("DisableThirdPersonOffhandAndHotbarGunRender", "Ocultar armas guardadas en tercera persona"),
                        Map.entry("GunLodRenderDistance", "Distancia del modelo LOD"),
                        Map.entry("BulletHoleParticleLife", "Duración de los agujeros de bala"),
                        Map.entry("BulletHoleParticleFadeThreshold", "Umbral de desvanecimiento de los agujeros"),
                        Map.entry("HitParticleEnable", "Partículas de impacto"),
                        Map.entry("HitExtraParticleEnable", "Partículas de impacto adicionales"),
                        Map.entry("HitParticleMaxDistance", "Distancia máxima de las partículas"),
                        Map.entry("CrosshairType", "Tipo de mira"),
                        Map.entry("HitMarketStartPosition", "Posición del marcador de impacto"),
                        Map.entry("HeadShotDebugHitbox", "Ver caja de disparo a la cabeza"),
                        Map.entry("GunHUDEnable", "HUD del arma"),
                        Map.entry("KillAmountEnable", "Contador de bajas"),
                        Map.entry("KillAmountDurationSecond", "Duración del contador de bajas (s)"),
                        Map.entry("TargetRenderDistance", "Distancia de visión de las dianas"),
                        Map.entry("FirstPersonBulletTracerEnable", "Trazadoras en primera persona"),
                        Map.entry("DisableInteractHudText", "Ocultar texto de interacción"),
                        Map.entry("AutoSelectGunSmithTableFilter", "Filtrar la mesa según la mano"),
                        Map.entry("RenderCreativePackSidebar", "Barra de paquetes en creativo"),
                        Map.entry("DamageCounterResetTime", "Reinicio del contador de daño (ms)"),
                        Map.entry("DisableMovementAttributeFov", "Sin cambio de FOV por velocidad"),
                        Map.entry("GunHurtBobMultiplier", "Sacudida al recibir daño"),
                        Map.entry("EnableTaczIdInTooltip", "ID de TACZ en la descripción"),
                        Map.entry("EnableBlockEntityTranslucent", "Translucidez en bloques"),
                        Map.entry("EnableExperimentalDisplayGunVbo", "VBO en armas expuestas (experimental)"),
                        Map.entry("EnableStaticItemGunVbo", "VBO en armas en mano o suelo"),
                        Map.entry("EnableExperimentalScopeLens", "Lentes de mira (experimental)"),
                        Map.entry("EnableScopeThermal", "Visión térmica en miras"),
                        Map.entry("EnableOcularInflate", "Expandir el ocular"),
                        Map.entry("OcularInflate", "Expansión del ocular"),
                        Map.entry("EnableLazyClientAssetLoad", "Carga diferida de recursos"),
                        Map.entry("HitSoundConcurrencyLimit", "Límite de sonidos de impacto"),
                        Map.entry("DefaultSoundConcurrencyLimit", "Límite de sonidos de armas"),
                        Map.entry("HighFrequencySoundConcurrencyLimit", "Límite de sonidos frecuentes"),
                        Map.entry("FirstPersonAnimationSoundTracking", "Sonido de animación sigue al jugador"),
                        Map.entry("ScreenDistanceCoefficient", "Coeficiente de distancia de pantalla"),
                        Map.entry("ZoomSensitivityBaseMultiplier", "Sensibilidad con zoom"),
                        Map.entry("DefaultGunFireSoundDistance", "Alcance del sonido de disparo"),
                        Map.entry("DefaultGunSilenceSoundDistance", "Alcance del disparo con silenciador"),
                        Map.entry("DefaultGunOtherSoundDistance", "Alcance de otros sonidos del arma"),
                        Map.entry("EnableGunSoundAnger", "Los disparos enfadan a los mobs"),
                        Map.entry("DefaultGunSoundNeutralMobAngerDistance", "Distancia de enfado de mobs neutrales"),
                        Map.entry("DefaultGunSoundHostileMobAngerDistance", "Distancia de atracción de mobs hostiles"),
                        Map.entry("CreativePlayerConsumeAmmo", "Gastar munición en creativo"),
                        Map.entry("AutoReloadWhenRespawn", "Recargar al reaparecer"),
                        Map.entry("ExplosiveAmmoDestroysBlock", "La munición explosiva rompe bloques"),
                        Map.entry("ExplosiveAmmoFire", "La munición explosiva prende fuego"),
                        Map.entry("ExplosiveAmmoKnockBack", "Empuje de la munición explosiva"),
                        Map.entry("EnableSableCompat", "Compatibilidad con Sable"),
                        Map.entry("ExplosiveAmmoVisibleDistance", "Distancia de visión de explosiones"),
                        Map.entry("PassThroughBlocks", "Bloques que las balas atraviesan"),
                        Map.entry("DestroyGlass", "Las balas rompen bloques frágiles"),
                        Map.entry("DestroyBlocks", "Bloques que las balas rompen"),
                        Map.entry("DestroyBlockHardnessThreshold", "Dureza máxima que se rompe"),
                        Map.entry("IgniteBlock", "Las balas prenden bloques"),
                        Map.entry("IgniteEntity", "Las balas prenden entidades"),
                        Map.entry("IgnoreTeamFriendlyFire", "Atravesar aliados del equipo"),
                        Map.entry("EnableBulletDamageIgnoreList", "Usar lista de entidades ignoradas"),
                        Map.entry("BulletDamageIgnoreList", "Entidades inmunes a las balas"),
                        Map.entry("GlobalBulletSpeedModifier", "Velocidad global de las balas"),
                        Map.entry("DefaultPackDebug", "No sobrescribir el paquete por defecto"),
                        Map.entry("HideGunPackCompatibilityWarning", "Ocultar avisos de compatibilidad"),
                        Map.entry("TargetSoundDistance", "Alcance del sonido de la diana"),
                        Map.entry("ServerHitboxOffset", "Desfase de cajas de impacto"),
                        Map.entry("ServerHitboxLatencyFix", "Corrección de latencia"),
                        Map.entry("ServerHitboxLatencyMaxSaveMs", "Latencia máxima guardada (ms)"),
                        Map.entry("InteractKeyWhitelistBlocks", "Bloques permitidos"),
                        Map.entry("InteractKeyWhitelistEntities", "Entidades permitidas"),
                        Map.entry("InteractKeyBlacklistBlocks", "Bloques bloqueados"),
                        Map.entry("InteractKeyBlacklistEntities", "Entidades bloqueadas"),
                        Map.entry("GunPegboardWhitelistItems", "Objetos permitidos en el panel"),
                        Map.entry("GunPegboardBlacklistItems", "Objetos prohibidos en el panel"),
                        Map.entry("DamageBaseMultiplier", "Multiplicador de daño"),
                        Map.entry("ArmorIgnoreBaseMultiplier", "Multiplicador de penetración de armadura"),
                        Map.entry("HeadShotBaseMultiplier", "Multiplicador de disparo a la cabeza"),
                        Map.entry("WeightSpeedMultiplier", "Penalización de velocidad por peso"),
                        Map.entry("HeadShotAABB", "Cajas de cabeza"),
                        Map.entry("AmmoBoxStackSize", "Capacidad de la caja de munición"),
                        Map.entry("ClientGunPackDownloadUrls", "Descarga de paquetes (obsoleto)"),
                        Map.entry("EnableCrawl", "Permitir arrastrarse"),
                        Map.entry("EnableCrawlWithoutGun", "Arrastrarse sin arma"),
                        Map.entry("CrawlMaxUpAngle", "Ángulo máximo hacia arriba arrastrándose"),
                        Map.entry("CrawlMaxDownAngle", "Ángulo máximo hacia abajo arrastrándose"),
                        Map.entry("UseHipFireInaccuracyWhileAirborne", "Dispersión de cadera en el aire"),
                        Map.entry("EnableDefaultGunSmithTableFilter", "Filtro de recetas de la mesa"),
                        Map.entry("BulletHitBlockEffectSendDistance", "Distancia de envío de impactos"),
                        Map.entry("ServerShootNetworkCheck", "Comprobar disparos en red"),
                        Map.entry("ServerShootCooldownCheck", "Comprobar cadencia en servidor"),
                        Map.entry("LinkedStorageRange", "Alcance del almacén enlazado"),
                        Map.entry("Ae2TableIdlePower", "Consumo de la mesa ME (AE/t)"),
                        Map.entry("RefinedStorageTableEnergyUsage", "Consumo de la mesa RS (FE/t)"),
                        Map.entry("RefinedStorageWirelessEnergyPerRound", "Energía por bala inalámbrica RS (FE)"),
                        Map.entry("ammo", "Munición"),
                        Map.entry("ammo_link", "Enlace de munición"),
                        Map.entry("base_multiplier", "Multiplicadores base"),
                        Map.entry("gun", "Armas"),
                        Map.entry("gun_pegboard", "Panel de armas"),
                        Map.entry("gunpack", "Paquete de armas"),
                        Map.entry("interact_key", "Tecla de interacción"),
                        Map.entry("key", "Controles"),
                        Map.entry("misc", "Varios"),
                        Map.entry("other", "Otros"),
                        Map.entry("render", "Renderizado"),
                        Map.entry("resource", "Recursos"),
                        Map.entry("sound", "Sonido"),
                        Map.entry("Zoom", "Zoom")));
    }

    private static void add(TaczLanguageProvider lang, String title, String pre, String common, String server, String client,
                            String network, Map<String, String> names) {
        lang.add("tacz.configuration.title", title);
        file(lang, "pre", pre);
        file(lang, "common", common);
        file(lang, "server", server);
        file(lang, "client", client);
        file(lang, "network", network);

        Set<String> keys = new LinkedHashSet<>();
        for (ModConfigSpec spec : new ModConfigSpec[]{PreLoadConfig.spec, CommonConfig.COMMON_CONFIG_SPEC,
                ServerConfig.spec, ClientConfig.CLIENT_CONFIG_SPEC, NetworkConfig.SPEC}) {
            collect(spec.getValues(), keys);
        }
        keys.forEach(key -> lang.add("tacz.configuration." + key, names.getOrDefault(key, readable(key))));
    }

    private static void file(TaczLanguageProvider lang, String file, String name) {
        String key = "tacz.configuration.section.tacz.tacz." + file + ".toml";
        lang.add(key, name);
        lang.add(key + ".title", name);
    }

    private static void collect(UnmodifiableConfig config, Set<String> keys) {
        config.valueMap().forEach((key, value) -> {
            keys.add(key);
            if (value instanceof UnmodifiableConfig section) {
                collect(section, keys);
            }
        });
    }

    /** "HitParticleMaxDistance" or "interact_key" turned into separate words. */
    private static String readable(String key) {
        String words = key.replace('_', ' ').replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", " ");
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}
