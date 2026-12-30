package com.fende.obesecat.network;

import com.fende.obesecat.ObeseCatMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PraxisSpectaclePayload(BlockPos origin, int castTicks, int attackTicks) implements CustomPacketPayload {
    public static final Type<PraxisSpectaclePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "praxis_spectacle"));

    public static final StreamCodec<ByteBuf, PraxisSpectaclePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            PraxisSpectaclePayload::origin,
            ByteBufCodecs.VAR_INT,
            PraxisSpectaclePayload::castTicks,
            ByteBufCodecs.VAR_INT,
            PraxisSpectaclePayload::attackTicks,
            PraxisSpectaclePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
