package com.fende.obesecat.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class ScannerLockStateTest {
    @Test
    void acquiresLockAfterTwoSecondsAndRespectsAcquireGracePeriod() {
        ScannerLockState.Tracker tracker = new ScannerLockState.Tracker();
        UUID mobA = UUID.randomUUID();

        for (int i = 1; i < ScannerLockState.LOCK_REQUIRED_TICKS; i++) {
            tracker.step(mobA, false, false);
            assertEquals(mobA, tracker.targetId());
            assertEquals(i, tracker.lockTicks());
            assertFalse(tracker.isLocked(), "Must not lock before 40 ticks (2.0s)");
        }

        // Pause during brief slip (<= ACQUIRE_GRACE_TICKS)
        for (int g = 0; g < ScannerLockState.ACQUIRE_GRACE_TICKS; g++) {
            tracker.step(null, false, false);
            assertEquals(mobA, tracker.targetId(), "Should hold acquiring progress during grace window");
            assertEquals(ScannerLockState.LOCK_REQUIRED_TICKS - 1, tracker.lockTicks());
        }

        // Back on target -> completes 2.0s lock
        tracker.step(mobA, true, true);
        assertTrue(tracker.isLocked(), "Tick 40 must transition to green LOCKED");
        assertEquals(ScannerLockState.LOCK_REQUIRED_TICKS, tracker.lockTicks());
    }

    @Test
    void dropsAcquireAfterGraceExpires() {
        ScannerLockState.Tracker tracker = new ScannerLockState.Tracker();
        UUID mobA = UUID.randomUUID();
        tracker.step(mobA, false, false);
        tracker.step(mobA, false, false);

        for (int g = 0; g <= ScannerLockState.ACQUIRE_GRACE_TICKS; g++) {
            tracker.step(null, false, false);
        }
        assertNull(tracker.targetId());
        assertEquals(0, tracker.lockTicks());
        assertFalse(tracker.isLocked());
    }

    @Test
    void persistentLockSurvivesShortLosBreakAndDropsAfterTimeout() {
        ScannerLockState.Tracker tracker = new ScannerLockState.Tracker();
        UUID mobA = UUID.randomUUID();
        for (int i = 0; i < ScannerLockState.LOCK_REQUIRED_TICKS; i++) {
            tracker.step(mobA, true, true);
        }
        assertTrue(tracker.isLocked());

        // Short LOS break (<= LOCKED_LOS_GRACE_TICKS) keeps green lock
        for (int m = 0; m < ScannerLockState.LOCKED_LOS_GRACE_TICKS; m++) {
            tracker.step(null, true, false);
            assertTrue(tracker.isLocked());
            assertEquals(mobA, tracker.targetId());
        }

        // Returning into clear LOS resets miss counter
        tracker.step(null, true, true);
        assertEquals(0, tracker.losMissTicks());
        assertTrue(tracker.isLocked());

        // Exceeding LOS grace drops lock completely
        for (int m = 0; m <= ScannerLockState.LOCKED_LOS_GRACE_TICKS; m++) {
            tracker.step(null, true, false);
        }
        assertFalse(tracker.isLocked());
        assertNull(tracker.targetId());
    }

    @Test
    void holdingAimOnDifferentTargetSwitchesAfterThreshold() {
        ScannerLockState.Tracker tracker = new ScannerLockState.Tracker();
        UUID mobA = UUID.randomUUID();
        UUID mobB = UUID.randomUUID();
        for (int i = 0; i < ScannerLockState.LOCK_REQUIRED_TICKS; i++) {
            tracker.step(mobA, true, true);
        }

        for (int i = 1; i < ScannerLockState.SWITCH_TARGET_TICKS; i++) {
            tracker.step(mobB, true, true);
            assertTrue(tracker.isLocked());
            assertEquals(mobA, tracker.targetId());
        }

        tracker.step(mobB, true, true);
        assertFalse(tracker.isLocked());
        assertEquals(mobB, tracker.targetId());
        assertEquals(1, tracker.lockTicks());
    }

    @Test
    void steerVelocityPreservesSpeedAndRespectsMaxTurnAngle() {
        Vec3 current = new Vec3(2.0D, 0.0D, 0.0D);
        Vec3 perpendicular = new Vec3(0.0D, 0.0D, 10.0D);
        double maxTurn = Math.toRadians(18.0D);

        Vec3 steered = ScannerLockState.steerVelocity(current, perpendicular, maxTurn);
        assertEquals(current.length(), steered.length(), 1.0E-6D, "Steering must preserve projectile speed");

        double actualAngle = Math.acos(current.normalize().dot(steered.normalize()));
        assertEquals(maxTurn, actualAngle, 1.0E-5D, "Steering should turn by exactly maxTurnRadians when clamped");

        // When target is within maxTurn, snaps cleanly onto target direction
        Vec3 slight = new Vec3(10.0D, 0.0D, 1.0D);
        Vec3 snapped = ScannerLockState.steerVelocity(current, slight, maxTurn);
        assertEquals(current.length(), snapped.length(), 1.0E-6D);
        assertEquals(1.0D, snapped.normalize().dot(slight.normalize()), 1.0E-6D);
    }
}
