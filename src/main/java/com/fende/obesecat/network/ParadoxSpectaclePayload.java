package com.fende.obesecat.network;

import com.fende.obesecat.ObeseCatMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ParadoxSpectaclePayload(BlockPos origin, int castTicks, int attackTicks) implements CustomPacketPayload {
    public static final Type<ParadoxSpectaclePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "paradox_spectacle"));

    public static final StreamCodec<ByteBuf, ParadoxSpectaclePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ParadoxSpectaclePayload::origin,
            ByteBufCodecs.VAR_INT,
            ParadoxSpectaclePayload::castTicks,
            ByteBufCodecs.VAR_INT,
            ParadoxSpectaclePayload::attackTicks,
            ParadoxSpectaclePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
