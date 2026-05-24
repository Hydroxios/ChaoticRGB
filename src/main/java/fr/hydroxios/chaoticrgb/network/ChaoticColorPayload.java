package fr.hydroxios.chaoticrgb.network;

import fr.hydroxios.chaoticrgb.ChaoticRGB;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ChaoticColorPayload(int rgb, boolean clear, boolean yoloMode) implements CustomPacketPayload {
    public static final Type<ChaoticColorPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ChaoticRGB.MODID, "set_chaotic_color"));
    public static final StreamCodec<ByteBuf, ChaoticColorPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            payload -> payload.rgb & 0x00FFFFFF,
            ByteBufCodecs.VAR_INT,
            payload -> payload.clear ? 1 : 0,
            ByteBufCodecs.VAR_INT,
            payload -> payload.yoloMode ? 1 : 0,
            (rgb, clearFlag, yoloFlag) -> new ChaoticColorPayload(rgb, clearFlag != 0, yoloFlag != 0)
    );

    public ChaoticColorPayload {
        rgb &= 0x00FFFFFF;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
