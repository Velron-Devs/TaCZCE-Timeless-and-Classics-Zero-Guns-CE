package velrondevs.tacz.guns.ammo.network;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.ammo.external.ExternalAmmoSources;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ServerMessageExternalAmmo(ResourceLocation ammoId, int count) implements CustomPacketPayload {
    public static final Type<ServerMessageExternalAmmo> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "external_ammo"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageExternalAmmo> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, ServerMessageExternalAmmo::ammoId,
            ByteBufCodecs.VAR_INT, ServerMessageExternalAmmo::count,
            ServerMessageExternalAmmo::new);

    @Override
    public @NotNull Type<ServerMessageExternalAmmo> type() {
        return TYPE;
    }

    public static void handle(ServerMessageExternalAmmo message, IPayloadContext context) {
        context.enqueueWork(() -> ExternalAmmoSources.setClientCount(message.ammoId(), message.count()));
    }
}
