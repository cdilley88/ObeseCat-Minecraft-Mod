package com.fende.obesecat.network;

import com.fende.obesecat.ObeseCatMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record VeritasSpectaclePayload(BlockPos origin, int castTicks, int attackTicks) implements CustomPacketPayload {
    public static final Type<VeritasSpectaclePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "veritas_spectacle"));

    public static final StreamCodec<ByteBuf, VeritasSpectaclePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            VeritasSpectaclePayload::origin,
            ByteBufCodecs.VAR_INT,
            VeritasSpectaclePayload::castTicks,
            ByteBufCodecs.VAR_INT,
            VeritasSpectaclePayload::attackTicks,
            VeritasSpectaclePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
