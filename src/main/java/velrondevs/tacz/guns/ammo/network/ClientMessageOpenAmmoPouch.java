package velrondevs.tacz.guns.ammo.network;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.ammo.pouch.AmmoPouches;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/** Asks the server to open the equipped pouch. */
public record ClientMessageOpenAmmoPouch() implements CustomPacketPayload {
    public static final Type<ClientMessageOpenAmmoPouch> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "open_ammo_pouch"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessageOpenAmmoPouch> STREAM_CODEC =
            StreamCodec.unit(new ClientMessageOpenAmmoPouch());

    @Override
    public @NotNull Type<ClientMessageOpenAmmoPouch> type() {
        return TYPE;
    }

    public static void handle(ClientMessageOpenAmmoPouch message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                AmmoPouches.openEquipped(player);
            }
        });
    }
}
