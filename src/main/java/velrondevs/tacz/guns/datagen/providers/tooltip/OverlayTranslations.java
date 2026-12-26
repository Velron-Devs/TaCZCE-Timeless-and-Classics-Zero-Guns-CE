package velrondevs.tacz.guns.datagen.providers.tooltip;

import velrondevs.tacz.guns.datagen.providers.lang.TaczLanguageProvider;

/** Lines shown by Jade and WTHIT, and the toggles of their config screens. */
public final class OverlayTranslations {
    private OverlayTranslations() {
    }

    public static void english(TaczLanguageProvider lang) {
        option(lang, "gun_smith_table", "Workbench info");
        option(lang, "network_status", "Workbench network status");
        option(lang, "ammo_storage", "Ammo storage contents");
        option(lang, "gun_pegboard", "Pegboard items");
        option(lang, "gun_display_case", "Gun display case items");
        option(lang, "statue", "Statue gun");
        option(lang, "target", "Shooting target state");
        option(lang, "target_minecart", "Target minecart info");

        lang.add("tacz.overlay.gun_disabled", "(disabled)");
        lang.add("tacz.overlay.ammo", "Loaded: %s/%s");
        lang.add("tacz.overlay.virtual_ammo", "Virtual ammo: %s");
        lang.add("tacz.overlay.categories", "Recipe categories: %s");
        lang.add("tacz.overlay.content_pack", "Pack: %s");
        lang.add("tacz.overlay.empty", "Empty");
        lang.add("tacz.overlay.entry", "%s x%s");
        lang.add("tacz.overlay.more", "and %s more...");
        lang.add("tacz.overlay.displayed", "Items on display: %s");
        lang.add("tacz.overlay.locked", "Locked");
        lang.add("tacz.overlay.unlocked", "Unlocked");
        lang.add("tacz.overlay.target.standing", "Ready");
        lang.add("tacz.overlay.target.down", "Knocked down");
        lang.add("tacz.overlay.target.redstone", "Redstone signal: %s");
        lang.add("tacz.overlay.target.skin", "Skin: %s");
        lang.add("tacz.overlay.target.distance", "Distance: %s m");
        lang.add("tacz.overlay.network.ae2", "ME network: %s");
        lang.add("tacz.overlay.network.rs", "Refined Storage: %s");
        lang.add("tacz.overlay.network.status.online", "Online");
        lang.add("tacz.overlay.network.status.offline", "Offline");
        lang.add("tacz.overlay.network.status.no_power", "No power");
        lang.add("tacz.overlay.network.status.no_channel", "Missing channel");
        lang.add("tacz.overlay.network.status.no_access", "No permission");
    }

    public static void spanish(TaczLanguageProvider lang) {
        option(lang, "gun_smith_table", "Información de la mesa");
        option(lang, "network_status", "Estado de red de la mesa");
        option(lang, "ammo_storage", "Contenido del almacén de munición");
        option(lang, "gun_pegboard", "Objetos del panel");
        option(lang, "gun_display_case", "Objetos de la vitrina");
        option(lang, "statue", "Arma de la estatua");
        option(lang, "target", "Estado de la diana");
        option(lang, "target_minecart", "Información de la vagoneta diana");

        lang.add("tacz.overlay.gun_disabled", "(desactivada)");
        lang.add("tacz.overlay.ammo", "Cargada: %s/%s");
        lang.add("tacz.overlay.virtual_ammo", "Munición virtual: %s");
        lang.add("tacz.overlay.categories", "Categorías de recetas: %s");
        lang.add("tacz.overlay.content_pack", "Paquete: %s");
        lang.add("tacz.overlay.empty", "Vacío");
        lang.add("tacz.overlay.entry", "%s x%s");
        lang.add("tacz.overlay.more", "y %s más...");
        lang.add("tacz.overlay.displayed", "Objetos expuestos: %s");
        lang.add("tacz.overlay.locked", "Cerrada con llave");
        lang.add("tacz.overlay.unlocked", "Abierta");
        lang.add("tacz.overlay.target.standing", "En pie");
        lang.add("tacz.overlay.target.down", "Derribada");
        lang.add("tacz.overlay.target.redstone", "Señal de redstone: %s");
        lang.add("tacz.overlay.target.skin", "Aspecto: %s");
        lang.add("tacz.overlay.target.distance", "Distancia: %s m");
        lang.add("tacz.overlay.network.ae2", "Red ME: %s");
        lang.add("tacz.overlay.network.rs", "Refined Storage: %s");
        lang.add("tacz.overlay.network.status.online", "Conectada");
        lang.add("tacz.overlay.network.status.offline", "Desconectada");
        lang.add("tacz.overlay.network.status.no_power", "Sin energía");
        lang.add("tacz.overlay.network.status.no_channel", "Sin canal");
        lang.add("tacz.overlay.network.status.no_access", "Sin permiso");
    }

    private static void option(TaczLanguageProvider lang, String id, String name) {
        lang.add("config.jade.plugin_tacz." + id, name);
        lang.add("config.waila.plugin_tacz." + id, name);
    }
}
