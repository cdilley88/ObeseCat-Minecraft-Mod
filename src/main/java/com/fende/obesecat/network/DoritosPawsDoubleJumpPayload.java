package com.fende.obesecat.network;

import com.fende.obesecat.ObeseCatMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DoritosPawsDoubleJumpPayload(byte token) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DoritosPawsDoubleJumpPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "doritos_paws_double_jump"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DoritosPawsDoubleJumpPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> buffer.writeByte(payload.token()),
            buffer -> new DoritosPawsDoubleJumpPayload(buffer.readByte())
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
