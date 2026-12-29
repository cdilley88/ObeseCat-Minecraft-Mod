package com.fende.obesecat.network;

import com.fende.obesecat.ObeseCatMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ScannerLockPayload(
        int entityId,
        int lockTicks,
        int requiredTicks,
        boolean locked
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ScannerLockPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "scanner_lock"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ScannerLockPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeVarInt(payload.entityId());
                buffer.writeVarInt(payload.lockTicks());
                buffer.writeVarInt(payload.requiredTicks());
                buffer.writeBoolean(payload.locked());
            },
            buffer -> new ScannerLockPayload(
                    buffer.readVarInt(),
                    buffer.readVarInt(),
                    buffer.readVarInt(),
                    buffer.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
