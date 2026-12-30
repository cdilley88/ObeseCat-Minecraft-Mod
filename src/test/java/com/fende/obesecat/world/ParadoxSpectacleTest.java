package com.fende.obesecat.world;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ParadoxSpectacleTest {

    @Test
    @DisplayName("distanceFactor attenuates smoothly between 24m and 64m")
    void testDistanceFactor() {
        assertEquals(1.0F, ParadoxSpectacleMath.distanceFactor(0.0D), 0.0001F);
        assertEquals(1.0F, ParadoxSpectacleMath.distanceFactor(24.0D), 0.0001F);
        float mid = ParadoxSpectacleMath.distanceFactor(44.0D);
        assertTrue(mid > 0.4F && mid < 0.6F, "Mid-range attenuation should be ~0.5, got " + mid);
        assertEquals(0.0F, ParadoxSpectacleMath.distanceFactor(64.0D), 0.0001F);
        assertEquals(0.0F, ParadoxSpectacleMath.distanceFactor(120.0D), 0.0001F);
    }

    @Test
    @DisplayName("stageForTick walks through all 4 Konami virus stages")
    void testStageProgression() {
        int cast = ParadoxSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = ParadoxSpectacleMath.DEFAULT_ATTACK_TICKS;
        assertEquals(ParadoxSpectacleMath.STAGE_BREACH, ParadoxSpectacleMath.stageForTick(0.0F, cast, atk));
        assertEquals(ParadoxSpectacleMath.STAGE_BREACH, ParadoxSpectacleMath.stageForTick(cast - 1.0F, cast, atk));
        assertEquals(ParadoxSpectacleMath.STAGE_TAKEOVER, ParadoxSpectacleMath.stageForTick(cast, cast, atk));
        assertEquals(ParadoxSpectacleMath.STAGE_TAKEOVER, ParadoxSpectacleMath.stageForTick(cast + 50.0F, cast, atk));
        assertEquals(ParadoxSpectacleMath.STAGE_COLLAPSE, ParadoxSpectacleMath.stageForTick(cast + 60.0F, cast, atk));
        assertEquals(ParadoxSpectacleMath.STAGE_RESTORING, ParadoxSpectacleMath.stageForTick(cast + 90.0F, cast, atk));
    }

    @Test
    @DisplayName("glitchSpike surges on manifest, damage pulses, and climax while staying bounded in [0, 1]")
    void testGlitchSpike() {
        int cast = ParadoxSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = ParadoxSpectacleMath.DEFAULT_ATTACK_TICKS;
        assertEquals(0.0F, ParadoxSpectacleMath.glitchSpike(-1.0F, cast, atk), 0.0001F);
        assertEquals(0.0F, ParadoxSpectacleMath.glitchSpike(cast + atk, cast, atk), 0.0001F);
        assertEquals(1.0F, ParadoxSpectacleMath.glitchSpike(cast, cast, atk), 0.0001F);
        assertTrue(ParadoxSpectacleMath.glitchSpike(cast + 20.0F, cast, atk) > 0.9F);
        assertTrue(ParadoxSpectacleMath.glitchSpike(cast + 40.0F, cast, atk) > 0.9F);
        assertTrue(ParadoxSpectacleMath.glitchSpike(cast + 60.0F, cast, atk) > 0.9F);
        assertTrue(ParadoxSpectacleMath.glitchSpike(cast + 80.0F, cast, atk) > 0.9F);
        assertEquals(1.0F, ParadoxSpectacleMath.glitchSpike(cast + ParadoxSpectacleMath.CLIMAX_OFFSET, cast, atk), 0.0001F);

        for (int t = 0; t <= cast + atk; t++) {
            float v = ParadoxSpectacleMath.glitchSpike(t, cast, atk);
            assertTrue(v >= 0.0F && v <= 1.0F, "glitchSpike out of bounds at tick " + t + ": " + v);
        }
    }

    @Test
    @DisplayName("toastyProgress pops in, holds cleanly, and retracts to zero")
    void testToastyProgress() {
        int cast = ParadoxSpectacleMath.DEFAULT_CAST_TICKS;
        assertEquals(0.0F, ParadoxSpectacleMath.toastyProgress(cast + 30.0F, cast), 0.0001F);
        assertEquals(0.0F, ParadoxSpectacleMath.toastyProgress(cast + 34.0F, cast), 0.0001F);
        assertEquals(1.0F, ParadoxSpectacleMath.toastyProgress(cast + 45.0F, cast), 0.0001F);
        assertEquals(1.0F, ParadoxSpectacleMath.toastyProgress(cast + 55.0F, cast), 0.0001F);
        assertEquals(0.0F, ParadoxSpectacleMath.toastyProgress(cast + 64.0F, cast), 0.0001F);

        float prev = 0.0F;
        for (int t = 34; t <= 40; t++) {
            float cur = ParadoxSpectacleMath.toastyProgress(cast + t, cast);
            assertTrue(cur >= prev, "Pop-in must be monotonic at offset " + t);
            prev = cur;
        }
    }

    @Test
    @DisplayName("cameraRollDegrees stays strictly clamped and zero outside active window or distance")
    void testCameraRollBounds() {
        int cast = ParadoxSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = ParadoxSpectacleMath.DEFAULT_ATTACK_TICKS;
        assertEquals(0.0F, ParadoxSpectacleMath.cameraRollDegrees(-1.0F, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, ParadoxSpectacleMath.cameraRollDegrees(cast + atk, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, ParadoxSpectacleMath.cameraRollDegrees(cast + 20.0F, cast, atk, 0.0F), 0.0001F);

        for (int t = 0; t < cast + atk; t++) {
            float roll = ParadoxSpectacleMath.cameraRollDegrees(t, cast, atk, 1.0F);
            assertTrue(Math.abs(roll) <= ParadoxSpectacleMath.MAX_CAMERA_ROLL_DEG + 0.0001F,
                    "Camera roll exceeded clamp at tick " + t + ": " + roll);
        }
    }

    @Test
    @DisplayName("Networking, client listeners, shader reset, and non-destructive terrain glitching are wired properly")
    void testSourceContracts() throws Exception {
        String net = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModNetworking.java"));
        assertTrue(net.contains("ParadoxSpectaclePayload"));
        assertTrue(net.contains("ParadoxWorldRenderer.spawn"));
        assertTrue(net.contains("ParadoxGlitchOverlay.trigger"));

        String mgr = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/ParadoxSummonManager.java"));
        assertTrue(mgr.contains("new ParadoxSpectaclePayload("));
        assertTrue(mgr.contains("animateRealityBreak"));

        String client = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatModClient.java"));
        assertTrue(client.contains("ParadoxWorldRenderer::onRenderLevelStage"));
        assertTrue(client.contains("ParadoxWorldRenderer::onLevelUnload"));
        assertTrue(client.contains("ParadoxGlitchOverlay::onClientTick"));
        assertTrue(client.contains("ParadoxGlitchOverlay::onComputeCameraAngles"));
        assertTrue(client.contains("ParadoxGlitchOverlay::onLevelUnload"));
        assertTrue(client.contains("ParadoxGlitchOverlay.ID, ParadoxGlitchOverlay::render"));

        String overlay = Files.readString(Path.of("src/main/java/com/fende/obesecat/client/ParadoxGlitchOverlay.java"));
        assertTrue(overlay.contains("RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)"),
                "Overlay must reset shader color after tinted RGB Dorito blits");
        assertTrue(overlay.contains("MEOWSTY!!"));
        assertTrue(overlay.contains("KERNEL PANIC"));
        assertTrue(overlay.contains("PARADOX"));

        String visuals = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/ParadoxVisuals.java"));
        assertTrue(visuals.contains("TerrainEcho"));
        assertTrue(visuals.contains("BlockDisplay"));
    }
}
