package velrondevs.tacz.guns.compat.network.message;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.compat.network.MaterialNetwork;
import velrondevs.tacz.guns.compat.network.NetworkCrafting;
import velrondevs.tacz.guns.compat.network.NetworkTableSession;
import velrondevs.tacz.guns.crafting.GunSmithTableRecipe;
import velrondevs.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/** Asks how much of a recipe's ingredients the table's network holds. */
public record ClientMessageNetworkQuery(int menuId, ResourceLocation recipeId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientMessageNetworkQuery> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "client_network_query"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessageNetworkQuery> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClientMessageNetworkQuery::menuId,
            ResourceLocation.STREAM_CODEC, ClientMessageNetworkQuery::recipeId,
            ClientMessageNetworkQuery::new);

    @Override
    public @NotNull CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessageNetworkQuery message, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (!(player.containerMenu instanceof GunSmithTableMenu menu) || menu.containerId != message.menuId) {
                return;
            }
            NetworkTableSession session = menu.getNetworkSession();
            if (session == null || !session.isUsableBy(player) || !session.acceptQuery(player.level().getGameTime())
                    || !menu.canSelectRecipe(message.recipeId, player.level().getRecipeManager())) {
                return;
            }
            player.level().getRecipeManager().byKey(message.recipeId).ifPresent(holder -> {
                if (holder.value() instanceof GunSmithTableRecipe recipe) {
                    MaterialNetwork network = session.open(player);
                    int[] counts = network == null ? new int[0] : NetworkCrafting.count(network, recipe.getInputs());
                    PacketDistributor.sendToPlayer(player,
                            new ServerMessageNetworkCounts(menu.containerId, message.recipeId, counts, network != null));
                }
            });
        });
    }
}
