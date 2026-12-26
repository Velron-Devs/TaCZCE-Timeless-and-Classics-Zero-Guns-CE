package velrondevs.tacz.guns.compat.network.client;

import velrondevs.tacz.guns.client.gui.GunSmithTableScreen;
import velrondevs.tacz.guns.client.renderer.block.GunSmithTableRenderer;
import velrondevs.tacz.guns.compat.network.NetworkTableSession;
import velrondevs.tacz.guns.compat.network.NetworkTableSet;
import velrondevs.tacz.guns.compat.network.message.ClientMessageNetworkQuery;
import velrondevs.tacz.guns.compat.network.message.ServerMessageNetworkCounts;
import velrondevs.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

public final class NetworkTableClient {
    private NetworkTableClient() {
    }

    public static void registerRenderer(IEventBus bus, NetworkTableSet<?> tables) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(tables.blockEntityType(), GunSmithTableRenderer::new));
    }

    /** Called every tick by the table screen. */
    public static void tick(GunSmithTableMenu menu, @Nullable ResourceLocation recipeId) {
        NetworkTableSession session = menu.getNetworkSession();
        if (session != null && recipeId != null && session.shouldRequest(recipeId)) {
            PacketDistributor.sendToServer(new ClientMessageNetworkQuery(menu.containerId, recipeId));
        }
    }

    public static void receive(ServerMessageNetworkCounts message) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu.containerId == message.menuId()
                && player.containerMenu instanceof GunSmithTableMenu menu && menu.getNetworkSession() != null) {
            menu.getNetworkSession().receive(message.recipeId(), message.counts(), message.online());
            if (Minecraft.getInstance().screen instanceof GunSmithTableScreen screen) {
                screen.refreshIngredientCount();
            }
        }
    }
}
