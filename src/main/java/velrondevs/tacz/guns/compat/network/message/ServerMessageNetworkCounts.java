package velrondevs.tacz.guns.compat.network.message;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.compat.network.client.NetworkTableClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ServerMessageNetworkCounts(int menuId, ResourceLocation recipeId, int[] counts,
                                         boolean online) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerMessageNetworkCounts> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "server_network_counts"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageNetworkCounts> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> {
                buf.writeVarInt(message.menuId);
                buf.writeResourceLocation(message.recipeId);
                buf.writeVarIntArray(message.counts);
                buf.writeBoolean(message.online);
            },
            buf -> new ServerMessageNetworkCounts(buf.readVarInt(), buf.readResourceLocation(), buf.readVarIntArray(), buf.readBoolean()));

    @Override
    public @NotNull CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageNetworkCounts message, IPayloadContext context) {
        context.enqueueWork(() -> NetworkTableClient.receive(message));
    }
}
