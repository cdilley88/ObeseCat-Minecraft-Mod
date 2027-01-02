package com.fende.obesecat.registry;

import com.fende.obesecat.client.FissionFirestormOverlay;
import com.fende.obesecat.client.NuclearFlashOverlay;
import com.fende.obesecat.client.BigGeminiExplosionOverlay;
import com.fende.obesecat.client.GeminiExplosionOverlay;
import com.fende.obesecat.network.BigGeminiNuclearPayload;
import com.fende.obesecat.network.GeminiNuclearPayload;
import com.fende.obesecat.client.AequitasAntimatterOverlay;
import com.fende.obesecat.client.AequitasWorldRenderer;
import com.fende.obesecat.client.NightVisionOverlay;
import com.fende.obesecat.client.ParadoxGlitchOverlay;
import com.fende.obesecat.client.ParadoxWorldRenderer;
import com.fende.obesecat.client.PraxisBlizzardOverlay;
import com.fende.obesecat.client.PraxisWorldRenderer;
import com.fende.obesecat.client.SammyCrossActivationOverlay;
import com.fende.obesecat.client.VeritasHolyOverlay;
import com.fende.obesecat.client.VeritasWorldRenderer;
import com.fende.obesecat.network.AequitasSpectaclePayload;
import com.fende.obesecat.network.FissionFirestormPayload;
import com.fende.obesecat.network.IonStormPayload;
import com.fende.obesecat.client.IonStormOverlay;
import com.fende.obesecat.network.NightVisionOverlayPayload;
import com.fende.obesecat.network.ParadoxSpectaclePayload;
import com.fende.obesecat.network.PraxisSpectaclePayload;
import com.fende.obesecat.network.TelemetryOverlayPayload;
import com.fende.obesecat.network.VeritasSpectaclePayload;
import com.fende.obesecat.network.SammyCrossActivationPayload;
import com.fende.obesecat.network.SniperPacoFirePayload;
import com.fende.obesecat.network.ScannerLockPayload;
import com.fende.obesecat.network.DoritosPawsDoubleJumpPayload;
import com.fende.obesecat.network.NuclearFlashPayload;
import com.fende.obesecat.world.MrKittysPawsManager;
import com.fende.obesecat.world.SniperPacoManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ModNetworking {
    private ModNetworking() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(NuclearFlashPayload.TYPE, NuclearFlashPayload.STREAM_CODEC, ModNetworking::handleNuclearFlash)
                .playToClient(GeminiNuclearPayload.TYPE, GeminiNuclearPayload.STREAM_CODEC, ModNetworking::handleGeminiNuclear)
                .playToClient(BigGeminiNuclearPayload.TYPE, BigGeminiNuclearPayload.STREAM_CODEC, ModNetworking::handleBigGeminiNuclear)
                .playToClient(com.fende.obesecat.network.TacticalNuclearPayload.TYPE, com.fende.obesecat.network.TacticalNuclearPayload.STREAM_CODEC, ModNetworking::handleTacticalNuclear)
                .playToClient(NightVisionOverlayPayload.TYPE, NightVisionOverlayPayload.STREAM_CODEC, ModNetworking::handleNightVisionOverlay)
                .playToClient(TelemetryOverlayPayload.TYPE, TelemetryOverlayPayload.STREAM_CODEC, ModNetworking::handleTelemetryOverlay)
                .playToClient(com.fende.obesecat.network.ScannerOverlayPayload.TYPE, com.fende.obesecat.network.ScannerOverlayPayload.STREAM_CODEC, ModNetworking::handleScannerOverlay)
                .playToClient(ScannerLockPayload.TYPE, ScannerLockPayload.STREAM_CODEC, ModNetworking::handleScannerLock)
                .playToClient(FissionFirestormPayload.TYPE, FissionFirestormPayload.STREAM_CODEC, ModNetworking::handleFissionFirestorm)
                .playToClient(IonStormPayload.TYPE, IonStormPayload.STREAM_CODEC, ModNetworking::handleIonStorm)
                .playToClient(ParadoxSpectaclePayload.TYPE, ParadoxSpectaclePayload.STREAM_CODEC, ModNetworking::handleParadoxSpectacle)
                .playToClient(AequitasSpectaclePayload.TYPE, AequitasSpectaclePayload.STREAM_CODEC, ModNetworking::handleAequitasSpectacle)
                .playToClient(PraxisSpectaclePayload.TYPE, PraxisSpectaclePayload.STREAM_CODEC, ModNetworking::handlePraxisSpectacle)
                .playToClient(VeritasSpectaclePayload.TYPE, VeritasSpectaclePayload.STREAM_CODEC, ModNetworking::handleVeritasSpectacle)
                .playToClient(SammyCrossActivationPayload.TYPE, SammyCrossActivationPayload.STREAM_CODEC, ModNetworking::handleSammyCrossActivation)
                .playToServer(SniperPacoFirePayload.TYPE, SniperPacoFirePayload.STREAM_CODEC, ModNetworking::handleSniperPacoFire)
                .playToServer(DoritosPawsDoubleJumpPayload.TYPE, DoritosPawsDoubleJumpPayload.STREAM_CODEC, ModNetworking::handleDoritosPawsDoubleJump);
    }

    private static void handleGeminiNuclear(GeminiNuclearPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                GeminiExplosionOverlay.trigger(payload.origin(), payload.durationTicks(), payload.intensity());
                com.fende.obesecat.client.GeminiFireballRenderer.spawn(payload.origin(), payload.durationTicks(), 78.0F);
            }
        });
    }

    private static void handleBigGeminiNuclear(BigGeminiNuclearPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                BigGeminiExplosionOverlay.trigger(payload.origin(), payload.durationTicks(), payload.intensity());
                com.fende.obesecat.client.BigGeminiFireballRenderer.spawn(payload.origin(), payload.durationTicks(), 148.0F);
            }
        });
    }

    private static void handleTacticalNuclear(com.fende.obesecat.network.TacticalNuclearPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                com.fende.obesecat.client.TacticalExplosionOverlay.trigger(payload.origin(), payload.durationTicks(), payload.intensity());
                com.fende.obesecat.client.TacticalFireballRenderer.spawn(payload.origin(), payload.durationTicks(), 14.0F);
            }
        });
    }

    private static void handleNuclearFlash(NuclearFlashPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                NuclearFlashOverlay.trigger(payload.intensity());
            }
        });
    }

    private static void handleNightVisionOverlay(NightVisionOverlayPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                NightVisionOverlay.setActive(payload.active());
            }
        });
    }

    private static void handleTelemetryOverlay(TelemetryOverlayPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                com.fende.obesecat.client.TelemetryOverlay.setActive(payload.active());
            }
        });
    }

    private static void handleScannerOverlay(com.fende.obesecat.network.ScannerOverlayPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                com.fende.obesecat.client.ScannerOverlay.setActive(payload.active());
            }
        });
    }

    private static void handleScannerLock(ScannerLockPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                com.fende.obesecat.client.ScannerOverlay.updateLockState(
                        payload.entityId(),
                        payload.lockTicks(),
                        payload.requiredTicks(),
                        payload.locked()
                );
            }
        });
    }

    private static void handleFissionFirestorm(FissionFirestormPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                FissionFirestormOverlay.trigger(payload.holdTicks());
            }
        });
    }

    private static void handleIonStorm(IonStormPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> { if (FMLEnvironment.dist.isClient()) IonStormOverlay.setActive(payload.active(), payload.remainingTicks()); });
    }

    private static void handleParadoxSpectacle(ParadoxSpectaclePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                ParadoxWorldRenderer.spawn(payload.origin(), payload.castTicks(), payload.attackTicks());
                ParadoxGlitchOverlay.trigger(payload.origin(), payload.castTicks(), payload.attackTicks());
            }
        });
    }

    private static void handleAequitasSpectacle(AequitasSpectaclePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                AequitasWorldRenderer.spawn(payload.origin(), payload.castTicks(), payload.attackTicks());
                AequitasAntimatterOverlay.trigger(payload.origin(), payload.castTicks(), payload.attackTicks());
            }
        });
    }

    private static void handlePraxisSpectacle(PraxisSpectaclePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                PraxisWorldRenderer.spawn(payload.origin(), payload.castTicks(), payload.attackTicks());
                PraxisBlizzardOverlay.trigger(payload.origin(), payload.castTicks(), payload.attackTicks());
            }
        });
    }

    private static void handleVeritasSpectacle(VeritasSpectaclePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                VeritasWorldRenderer.spawn(payload.origin(), payload.castTicks(), payload.attackTicks());
                VeritasHolyOverlay.trigger(payload.origin(), payload.castTicks(), payload.attackTicks());
            }
        });
    }

    private static void handleSammyCrossActivation(SammyCrossActivationPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                SammyCrossActivationOverlay.trigger();
            }
        });
    }

    private static void handleSniperPacoFire(SniperPacoFirePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                SniperPacoManager.queueShot(serverPlayer);
            }
        });
    }

    private static void handleDoritosPawsDoubleJump(DoritosPawsDoubleJumpPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                MrKittysPawsManager.handleDoubleJump(serverPlayer);
            }
        });
    }}


