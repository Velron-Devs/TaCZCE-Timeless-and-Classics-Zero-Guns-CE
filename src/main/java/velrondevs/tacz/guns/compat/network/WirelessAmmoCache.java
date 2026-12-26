package velrondevs.tacz.guns.compat.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/** Last amount of one ammo type seen in the network, synced so the client can predict reloads and draw the HUD. */
public record WirelessAmmoCache(ResourceLocation ammo, int count) {
    public static final Codec<WirelessAmmoCache> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("ammo").forGetter(WirelessAmmoCache::ammo),
            Codec.INT.fieldOf("count").forGetter(WirelessAmmoCache::count)
    ).apply(instance, WirelessAmmoCache::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WirelessAmmoCache> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, WirelessAmmoCache::ammo,
            ByteBufCodecs.VAR_INT, WirelessAmmoCache::count,
            WirelessAmmoCache::new
    );
}
