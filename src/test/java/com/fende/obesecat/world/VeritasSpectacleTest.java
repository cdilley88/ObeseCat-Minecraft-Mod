package com.fende.obesecat.world;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class VeritasSpectacleTest {

    @Test
    @DisplayName("distanceFactor attenuates smoothly between 24m and 64m")
    void testDistanceFactor() {
        assertEquals(1.0F, VeritasSpectacleMath.distanceFactor(0.0D), 0.0001F);
        assertEquals(1.0F, VeritasSpectacleMath.distanceFactor(24.0D), 0.0001F);
        float mid = VeritasSpectacleMath.distanceFactor(44.0D);
        assertTrue(mid > 0.4F && mid < 0.6F);
        assertEquals(0.0F, VeritasSpectacleMath.distanceFactor(64.0D), 0.0001F);
        assertEquals(0.0F, VeritasSpectacleMath.distanceFactor(120.0D), 0.0001F);
    }

    @Test
    @DisplayName("veritasOffset matches animateSanctifiedOrbit figure-eight trajectory")
    void testVeritasOffset() {
        float[] start = VeritasSpectacleMath.veritasOffset(0.0F);
        assertEquals(0.0F, start[0], 0.0001F);
        assertEquals(5.0F, start[1], 0.0001F);
        assertEquals(0.0F, start[2], 0.0001F);

        float age = 25.0F;
        double phase = age * 0.055D;
        float[] sample = VeritasSpectacleMath.veritasOffset(age);
        assertEquals((float) (Math.sin(phase) * 1.35D), sample[0], 0.0001F);
        assertEquals((float) (5.0D + Math.sin(phase * 2.0D) * 0.55D), sample[1], 0.0001F);
        assertEquals((float) (Math.sin(phase) * Math.cos(phase) * 0.9D), sample[2], 0.0001F);
    }

    @Test
    @DisplayName("judgmentDomeRadius expands cubic ease-out across ticks 78..99")
    void testJudgmentDomeRadius() {
        assertEquals(0.0F, VeritasSpectacleMath.judgmentDomeRadius(77.9F), 0.0001F);
        assertEquals(1.5F, VeritasSpectacleMath.judgmentDomeRadius(VeritasSpectacleMath.JUDGMENT_TICK), 0.001F);
        float mid = VeritasSpectacleMath.judgmentDomeRadius(88.5F);
        assertTrue(mid > 10.0F && mid < 15.2F, "Expected cubic ease-out mid radius > 10, got " + mid);
        assertEquals(15.2F, VeritasSpectacleMath.judgmentDomeRadius(99.0F), 0.001F);
    }

    @Test
    @DisplayName("radiancePulse and judgmentFlashAlpha peak cleanly at Divine Judgment (tick 78)")
    void testRadianceAndJudgmentFlash() {
        int cast = VeritasSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = VeritasSpectacleMath.DEFAULT_ATTACK_TICKS;

        assertEquals(0.0F, VeritasSpectacleMath.radiancePulse(-1.0F, cast, atk), 0.0001F);
        assertTrue(VeritasSpectacleMath.radiancePulse(cast, cast, atk) >= 0.60F);
        assertEquals(1.0F, VeritasSpectacleMath.radiancePulse(cast + VeritasSpectacleMath.JUDGMENT_TICK, cast, atk), 0.0001F);
        assertEquals(0.0F, VeritasSpectacleMath.radiancePulse(cast + atk, cast, atk), 0.0001F);

        assertEquals(0.0F, VeritasSpectacleMath.judgmentFlashAlpha(76.5F, 1.0F), 0.0001F);
        assertEquals(0.72F, VeritasSpectacleMath.judgmentFlashAlpha(VeritasSpectacleMath.JUDGMENT_TICK, 1.0F), 0.0001F);
        assertEquals(0.0F, VeritasSpectacleMath.judgmentFlashAlpha(VeritasSpectacleMath.JUDGMENT_TICK, 0.0F), 0.0001F);
        assertEquals(0.0F, VeritasSpectacleMath.judgmentFlashAlpha(96.0F, 1.0F), 0.0001F);
    }

    @Test
    @DisplayName("cameraRollDegrees stays strictly clamped and zero outside active window or distance")
    void testCameraRollBounds() {
        int cast = VeritasSpectacleMath.DEFAULT_CAST_TICKS;
        int atk = VeritasSpectacleMath.DEFAULT_ATTACK_TICKS;
        assertEquals(0.0F, VeritasSpectacleMath.cameraRollDegrees(-1.0F, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, VeritasSpectacleMath.cameraRollDegrees(cast + atk, cast, atk, 1.0F), 0.0001F);
        assertEquals(0.0F, VeritasSpectacleMath.cameraRollDegrees(cast + 78.0F, cast, atk, 0.0F), 0.0001F);

        for (int t = 0; t < cast + atk; t++) {
            float roll = VeritasSpectacleMath.cameraRollDegrees(t, cast, atk, 1.0F);
            assertTrue(Math.abs(roll) <= VeritasSpectacleMath.MAX_CAMERA_ROLL_DEG + 0.0001F);
        }
    }

    @Test
    @DisplayName("Payload, client listeners, sacred palette, and sanctified orbit are wired properly")
    void testSourceContracts() throws Exception {
        String net = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModNetworking.java"));
        assertTrue(net.contains("VeritasSpectaclePayload"));
        assertTrue(net.contains("VeritasWorldRenderer.spawn"));
        assertTrue(net.contains("VeritasHolyOverlay.trigger"));

        String mgr = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/VeritasSummonManager.java"));
        assertTrue(mgr.contains("new VeritasSpectaclePayload("));
        assertTrue(mgr.contains("animateSanctifiedOrbit"));
        assertTrue(mgr.contains("Math.sin(phase * 2.0D)"));
        assertTrue(mgr.contains("emitDivineJudgment"));
        assertTrue(mgr.contains("ELECTRIC_SPARK"));
        assertFalse(mgr.contains("0xFF2BD6"), "Rainbow Paradox color should be removed from Veritas CAST_COLORS");

        String client = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatModClient.java"));
        assertTrue(client.contains("VeritasWorldRenderer::onRenderLevelStage"));
        assertTrue(client.contains("VeritasWorldRenderer::onLevelUnload"));
        assertTrue(client.contains("VeritasHolyOverlay::onClientTick"));
        assertTrue(client.contains("VeritasHolyOverlay::onComputeCameraAngles"));
        assertTrue(client.contains("VeritasHolyOverlay::onLevelUnload"));
        assertTrue(client.contains("VeritasHolyOverlay.ID, VeritasHolyOverlay::render"));
    }

    @Test
    @DisplayName("Custom Praxis and Veritas Ogg Vorbis summon sounds exist and are valid OggS files > 25KB")
    void testCustomSummonOggFiles() throws Exception {
        for (String name : new String[]{"praxissummon.ogg", "veritassummon.ogg"}) {
            Path path = Path.of("src/main/resources/assets/obesecat/sounds/item/" + name);
            assertTrue(Files.exists(path), "Missing sound file: " + path);
            long size = Files.size(path);
            assertTrue(size > 25_000L, "Expected " + name + " > 25KB, got " + size);
            byte[] bytes = Files.readAllBytes(path);
            String magic = new String(bytes, 0, 4, StandardCharsets.US_ASCII);
            assertEquals("OggS", magic, name + " must start with OggS magic header");
        }
    }
}
