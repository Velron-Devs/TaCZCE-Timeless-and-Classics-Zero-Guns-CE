package velrondevs.tacz.guns.network.message;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.config.GunToggleConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record ServerMessageSyncGunToggle(List<ResourceLocation> disabled) implements CustomPacketPayload {
    public static final Type<ServerMessageSyncGunToggle> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(GunMod.MOD_ID, "sync_gun_toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageSyncGunToggle> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), ServerMessageSyncGunToggle::disabled,
            ServerMessageSyncGunToggle::new);

    @Override
    public @NotNull Type<ServerMessageSyncGunToggle> type() {
        return TYPE;
    }

    public static void handle(ServerMessageSyncGunToggle message, IPayloadContext context) {
        context.enqueueWork(() -> GunToggleConfig.setDisabled(new ArrayList<>(message.disabled())));
    }
}
