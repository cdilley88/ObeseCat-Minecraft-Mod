package com.fende.obesecat.network;

import com.fende.obesecat.ObeseCatMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AequitasSpectaclePayload(BlockPos origin, int castTicks, int attackTicks) implements CustomPacketPayload {
    public static final Type<AequitasSpectaclePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "aequitas_spectacle"));

    public static final StreamCodec<ByteBuf, AequitasSpectaclePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            AequitasSpectaclePayload::origin,
            ByteBufCodecs.VAR_INT,
            AequitasSpectaclePayload::castTicks,
            ByteBufCodecs.VAR_INT,
            AequitasSpectaclePayload::attackTicks,
            AequitasSpectaclePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
