package velrondevs.tacz.guns.client.gui.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import velrondevs.tacz.guns.client.resource.ClientIndexManager;
import velrondevs.tacz.guns.client.resource.GunDisplayInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The guns of the loaded packs, drawn with their own HUD silhouette and inventory icon. These come from
 * the client assets, so they are available on the title screen, before any world is loaded.
 */
final class MainMenuGunArt {
    record Gun(String name, ResourceLocation side, ResourceLocation icon) {
    }

    private static List<Gun> guns = List.of();
    private static long revision = -1;

    private MainMenuGunArt() {
    }

    static List<Gun> guns() {
        long current = ClientIndexManager.resourceRevision();
        if (current != revision) {
            revision = current;
            List<Gun> found = new ArrayList<>();
            Map<ResourceLocation, GunDisplayInstance> sorted = new TreeMap<>(ClientIndexManager.GUN_DISPLAY);
            sorted.forEach((id, display) -> {
                ResourceLocation side = display.getHUDTexture();
                ResourceLocation icon = display.getSlotTexture();
                ResourceLocation missing = MissingTextureAtlasSprite.getLocation();
                if (!missing.equals(side) && !missing.equals(icon)) {
                    String path = id.getPath();
                    if (path.endsWith("_display")) {
                        path = path.substring(0, path.length() - "_display".length());
                    }
                    found.add(new Gun(path.replace('_', ' ').toUpperCase(java.util.Locale.ROOT), side, icon));
                }
            });
            guns = found;
        }
        return guns;
    }

    /** Picks a gun spread over the whole list, so neighbouring slots do not show variants of the same one. */
    static Gun pick(List<Gun> list, long index) {
        return list.get((int) Math.floorMod(index * 7, (long) list.size()));
    }

    /** Side silhouette, three times as wide as it is tall. */
    static void side(GuiGraphics graphics, Gun gun, int x, int y, int width, int color) {
        RenderSystem.enableBlend();
        graphics.setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, (color >>> 24) / 255F);
        graphics.blit(gun.side(), x, y, width, width / 3, 0, 0, 39, 13, 39, 13);
        graphics.setColor(1, 1, 1, 1);
    }

    static void icon(GuiGraphics graphics, Gun gun, int x, int y, int size) {
        RenderSystem.enableBlend();
        graphics.blit(gun.icon(), x, y, size, size, 0, 0, 32, 32, 32, 32);
    }
}
