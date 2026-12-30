package com.fende.obesecat.world;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AequitasSpectacleTest {

    @Test
    @DisplayName("distanceFactor attenuates smoothly between 24m and 64m")
    void testDistanceFactor() {
        assertEquals(1.0F, AequitasSpectacleMath.distanceFactor(0.0D), 0.0001F);
        assertEquals(1.0F, AequitasSpectacleMath.distanceFactor(24.0D), 0.0001F);
        float mid = AequitasSpectacleMath.distanceFactor(44.0D);
        assertTrue(mid > 0.4F && mid < 0.6F);
        assertEquals(0.0F, AequitasSpectacleMath.distanceFactor(64.0D), 0.0001F);
        assertEquals(0.0F, AequitasSpectacleMath.distanceFactor(120.0D), 0.0001F);
    }

    @Test
    @DisplayName("triadOffset produces 3 evenly spaced positions matching animateStormTriad radius range")
    void testTriadOffset() {
        float[] p0 = AequitasSpectacleMath.triadOffset(12.0F, 0, 3);
        float[] p1 = AequitasSpectacleMath.triadOffset(12.0F, 1, 3);
        float[] p2 = AequitasSpectacleMath.triadOffset(12.0F, 2, 3);

        double r0 = Math.hypot(p0[0], p0[2]);
        double r1 = Math.hypot(p1[0], p1[2]);
        double r2 = Math.hypot(p2[0], p2[2]);
        assertEquals(r0, r1, 0.001);
        assertEquals(r1, r2, 0.001);
        assertTrue(r0 >= 0.65 && r0 <= 3.85, "Orbital radius out of bounds: " + r0);

        double d01 = Math.hypot(p1[0] - p0[0], p1[2] - p0[2]);
        double d12 = Math.hypot(p2[0] - p1[0], p2[2] - p1[2]);
        double d20 = Math.hypot(p0[0] - p2[0], p0[2] - p2[2]);
        assertEquals(d01, d12, 0.001);
        assertEquals(d12, d20, 0.001);
    }

    @Test
    @DisplayName("singularity swells, pulses, pinches down before detonation, and yields to expanding blast dome")
    void testSingularityAndDomeLifecycle() {
        int cast = AequitasSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = AequitasSpectacleMath.DEFAULT_ATTACK_TICKS;

        assertTrue(AequitasSpectacleMath.singularityRadius(0.0F, cast, atk) < 0.5F);
        assertTrue(AequitasSpectacleMath.singularityRadius(cast - 1.0F, cast, atk) > 1.5F);
        assertTrue(AequitasSpectacleMath.singularityRadius(cast + 20.0F, cast, atk) > 1.0F);
        assertTrue(AequitasSpectacleMath.singularityRadius(cast + 76.8F, cast, atk) < 0.5F,
                "Singularity must pinch sharply right before detonation");
        assertEquals(0.0F, AequitasSpectacleMath.singularityRadius(cast + AequitasSpectacleMath.DETONATION_TICK, cast, atk), 0.0001F);

        assertEquals(0.0F, AequitasSpectacleMath.annihilationDomeRadius(76.0F), 0.0001F);
        float prev = AequitasSpectacleMath.annihilationDomeRadius(77.0F);
        for (int t = 78; t <= 99; t++) {
            float cur = AequitasSpectacleMath.annihilationDomeRadius(t);
            assertTrue(cur >= prev, "Annihilation dome must expand monotonically at tick " + t);
            prev = cur;
        }
        assertTrue(prev > 13.0F, "Annihilation dome must exceed 13m radius");
    }

    @Test
    @DisplayName("void-blink darkness precedes detonation flash and both respect distance factor")
    void testVoidBlinkAndFlash() {
        assertEquals(0.0F, AequitasSpectacleMath.implosionDarknessAlpha(70.0F, 1.0F), 0.0001F);
        assertTrue(AequitasSpectacleMath.implosionDarknessAlpha(76.5F, 1.0F) > 0.4F);
        assertEquals(0.0F, AequitasSpectacleMath.implosionDarknessAlpha(76.5F, 0.0F), 0.0001F);
        assertEquals(0.0F, AequitasSpectacleMath.implosionDarknessAlpha(77.0F, 1.0F), 0.0001F);

        assertEquals(0.0F, AequitasSpectacleMath.annihilationFlashAlpha(76.5F, 1.0F), 0.0001F);
        assertEquals(0.72F, AequitasSpectacleMath.annihilationFlashAlpha(77.0F, 1.0F), 0.0001F);
        assertEquals(0.0F, AequitasSpectacleMath.annihilationFlashAlpha(77.0F, 0.0F), 0.0001F);
        assertEquals(0.0F, AequitasSpectacleMath.annihilationFlashAlpha(94.0F, 1.0F), 0.0001F);
    }

    @Test
    @DisplayName("cameraRollDegrees stays strictly clamped and zero outside active window or distance")
    void testCameraRollBounds() {
        int cast = AequitasSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = AequitasSpectacleMath.DEFAULT_ATTACK_TICKS;
        assertEquals(0.0F, AequitasSpectacleMath.cameraRollDegrees(-1.0F, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, AequitasSpectacleMath.cameraRollDegrees(cast + atk, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, AequitasSpectacleMath.cameraRollDegrees(cast + 77.0F, cast, atk, 0.0F), 0.0001F);

        for (int t = 0; t < cast + atk; t++) {
            float roll = AequitasSpectacleMath.cameraRollDegrees(t, cast, atk, 1.0F);
            assertTrue(Math.abs(roll) <= AequitasSpectacleMath.MAX_CAMERA_ROLL_DEG + 0.0001F);
        }
    }

    @Test
    @DisplayName("Payload, client listeners, and 3-sprite triad are all wired properly")
    void testSourceContracts() throws Exception {
        String net = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModNetworking.java"));
        assertTrue(net.contains("AequitasSpectaclePayload"));
        assertTrue(net.contains("AequitasWorldRenderer.spawn"));
        assertTrue(net.contains("AequitasAntimatterOverlay.trigger"));

        String mgr = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/AequitasSummonManager.java"));
        assertTrue(mgr.contains("new AequitasSpectaclePayload("));
        assertTrue(mgr.contains("animateStormTriad"));
        assertTrue(mgr.contains("List<Display.ItemDisplay> images"));
        assertTrue(mgr.contains("images.size()"));

        String client = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatModClient.java"));
        assertTrue(client.contains("AequitasWorldRenderer::onRenderLevelStage"));
        assertTrue(client.contains("AequitasWorldRenderer::onLevelUnload"));
        assertTrue(client.contains("AequitasAntimatterOverlay::onClientTick"));
        assertTrue(client.contains("AequitasAntimatterOverlay::onComputeCameraAngles"));
        assertTrue(client.contains("AequitasAntimatterOverlay::onLevelUnload"));
        assertTrue(client.contains("AequitasAntimatterOverlay.ID, AequitasAntimatterOverlay::render"));
    }
}
