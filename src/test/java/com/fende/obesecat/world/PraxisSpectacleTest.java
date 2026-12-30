package com.fende.obesecat.world;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PraxisSpectacleTest {

    @Test
    @DisplayName("distanceFactor attenuates smoothly between 24m and 64m")
    void testDistanceFactor() {
        assertEquals(1.0F, PraxisSpectacleMath.distanceFactor(0.0D), 0.0001F);
        assertEquals(1.0F, PraxisSpectacleMath.distanceFactor(24.0D), 0.0001F);
        float mid = PraxisSpectacleMath.distanceFactor(44.0D);
        assertTrue(mid > 0.4F && mid < 0.6F);
        assertEquals(0.0F, PraxisSpectacleMath.distanceFactor(64.0D), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.distanceFactor(120.0D), 0.0001F);
    }

    @Test
    @DisplayName("praxisY descends smoothly from 8.5 toward ~5.0 and spires shatter at tick 80")
    void testDescentAndSpires() {
        assertEquals(8.5F, PraxisSpectacleMath.praxisY(0.0F), 0.001F);
        float settled = PraxisSpectacleMath.praxisY(40.0F);
        assertTrue(settled > 4.6F && settled < 5.4F, "Expected settled height near 5.0, got " + settled);

        assertEquals(0.0F, PraxisSpectacleMath.spireGrowth(-1.0F), 0.0001F);
        assertTrue(PraxisSpectacleMath.spireGrowth(8.0F) > 0.5F);
        assertEquals(1.0F, PraxisSpectacleMath.spireGrowth(20.0F), 0.0001F);
        assertEquals(1.0F, PraxisSpectacleMath.spireGrowth(79.0F), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.spireGrowth(PraxisSpectacleMath.SHATTER_TICK), 0.0001F);
    }

    @Test
    @DisplayName("frostIntensity ramps, peaks at shatter, and melts away cleanly")
    void testFrostAndShatterFlash() {
        int cast = PraxisSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = PraxisSpectacleMath.DEFAULT_ATTACK_TICKS;

        assertEquals(0.0F, PraxisSpectacleMath.frostIntensity(-1.0F, cast, atk), 0.0001F);
        assertTrue(PraxisSpectacleMath.frostIntensity(cast, cast, atk) >= 0.44F);
        assertEquals(1.0F, PraxisSpectacleMath.frostIntensity(cast + PraxisSpectacleMath.SHATTER_TICK, cast, atk), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.frostIntensity(cast + atk, cast, atk), 0.0001F);

        assertEquals(0.0F, PraxisSpectacleMath.shatterFlashAlpha(78.0F, 1.0F), 0.0001F);
        assertEquals(0.68F, PraxisSpectacleMath.shatterFlashAlpha(80.0F, 1.0F), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.shatterFlashAlpha(80.0F, 0.0F), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.shatterFlashAlpha(96.0F, 1.0F), 0.0001F);
    }

    @Test
    @DisplayName("cameraRollDegrees stays strictly clamped and zero outside active window or distance")
    void testCameraRollBounds() {
        int cast = PraxisSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = PraxisSpectacleMath.DEFAULT_ATTACK_TICKS;
        assertEquals(0.0F, PraxisSpectacleMath.cameraRollDegrees(-1.0F, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.cameraRollDegrees(cast + atk, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, PraxisSpectacleMath.cameraRollDegrees(cast + 80.0F, cast, atk, 0.0F), 0.0001F);

        for (int t = 0; t < cast + atk; t++) {
            float roll = PraxisSpectacleMath.cameraRollDegrees(t, cast, atk, 1.0F);
            assertTrue(Math.abs(roll) <= PraxisSpectacleMath.MAX_CAMERA_ROLL_DEG + 0.0001F);
        }
    }

    @Test
    @DisplayName("Payload, client listeners, and frozen descent are all wired properly")
    void testSourceContracts() throws Exception {
        String net = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModNetworking.java"));
        assertTrue(net.contains("PraxisSpectaclePayload"));
        assertTrue(net.contains("PraxisWorldRenderer.spawn"));
        assertTrue(net.contains("PraxisBlizzardOverlay.trigger"));

        String mgr = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/PraxisSummonManager.java"));
        assertTrue(mgr.contains("new PraxisSpectaclePayload("));
        assertTrue(mgr.contains("animateFrozenDescent"));
        assertTrue(mgr.contains("Math.pow(1.0D - descent, 3.0D)"));

        String client = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatModClient.java"));
        assertTrue(client.contains("PraxisWorldRenderer::onRenderLevelStage"));
        assertTrue(client.contains("PraxisWorldRenderer::onLevelUnload"));
        assertTrue(client.contains("PraxisBlizzardOverlay::onClientTick"));
        assertTrue(client.contains("PraxisBlizzardOverlay::onComputeCameraAngles"));
        assertTrue(client.contains("PraxisBlizzardOverlay::onLevelUnload"));
        assertTrue(client.contains("PraxisBlizzardOverlay.ID, PraxisBlizzardOverlay::render"));
    }
}
