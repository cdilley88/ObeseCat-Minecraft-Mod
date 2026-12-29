package com.fende.obesecat.world;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;

/**
 * Pure, bootstrap-free lock-on state machine and projectile steering math
 * for the Scanner Dorito and Omni Visor targeting computer.
 */
public final class ScannerLockState {
    public static final int LOCK_REQUIRED_TICKS = 40; // 2.0 seconds
    public static final double MAX_LOCK_RANGE = 64.0D;
    public static final int ACQUIRE_GRACE_TICKS = 10; // 0.5 seconds
    public static final int LOCKED_LOS_GRACE_TICKS = 30; // 1.5 seconds
    public static final int SWITCH_TARGET_TICKS = 12; // 0.6 seconds
    public static final int ACQUIRE_SWITCH_GRACE_TICKS = 6;

    public static final String PERSISTENT_LOCK_UUID_KEY = "obesecat_scanner_lock_uuid";
    public static final String PERSISTENT_LOCK_TICK_KEY = "obesecat_scanner_lock_tick";
    public static final long PERSISTENT_LOCK_MAX_STALENESS_TICKS = 4L;

    private ScannerLockState() {
    }

    /**
     * Rotates {@code currentVel} toward {@code toTarget} by at most {@code maxTurnRadians},
     * preserving the projectile's original speed.
     */
    public static Vec3 steerVelocity(Vec3 currentVel, Vec3 toTarget, double maxTurnRadians) {
        double speed = currentVel.length();
        if (speed < 1.0E-4D || toTarget.lengthSqr() < 1.0E-6D || maxTurnRadians <= 0.0D) {
            return currentVel;
        }

        Vec3 currentDir = currentVel.scale(1.0D / speed);
        Vec3 desiredDir = toTarget.normalize();
        double dot = Math.max(-1.0D, Math.min(1.0D, currentDir.dot(desiredDir)));
        double angle = Math.acos(dot);
        if (angle <= maxTurnRadians) {
            return desiredDir.scale(speed);
        }

        if (dot <= -0.9999D) {
            // Nearly opposite direction: nudge orthogonally so cross product isn't degenerate
            Vec3 fallbackAxis = Math.abs(currentDir.y) > 0.9D
                    ? new Vec3(1.0D, 0.0D, 0.0D)
                    : new Vec3(0.0D, 1.0D, 0.0D);
            Vec3 perp = currentDir.cross(fallbackAxis).normalize();
            return currentDir.scale(Math.cos(maxTurnRadians))
                    .add(perp.scale(Math.sin(maxTurnRadians)))
                    .normalize()
                    .scale(speed);
        }

        double t = maxTurnRadians / angle;
        double sinAngle = Math.sin(angle);
        double wA = Math.sin((1.0D - t) * angle) / sinAngle;
        double wB = Math.sin(t * angle) / sinAngle;
        return currentDir.scale(wA).add(desiredDir.scale(wB)).normalize().scale(speed);
    }

    public static final class Tracker {
        @Nullable
        private UUID targetId;
        private int lockTicks;
        private boolean locked;
        private int graceTicks;
        private int losMissTicks;
        @Nullable
        private UUID switchCandidateId;
        private int switchTicks;

        public void step(
                @Nullable UUID crosshairCandidate,
                boolean currentTargetValidAndInStickyCone,
                boolean currentTargetHasLos
        ) {
            if (locked) {
                if (targetId == null || !currentTargetValidAndInStickyCone || !currentTargetHasLos) {
                    losMissTicks++;
                    if (losMissTicks > LOCKED_LOS_GRACE_TICKS) {
                        reset();
                        return;
                    }
                } else {
                    losMissTicks = 0;
                }

                if (crosshairCandidate != null && !crosshairCandidate.equals(targetId)) {
                    if (crosshairCandidate.equals(switchCandidateId)) {
                        switchTicks++;
                    } else {
                        switchCandidateId = crosshairCandidate;
                        switchTicks = 1;
                    }
                    if (switchTicks >= SWITCH_TARGET_TICKS) {
                        targetId = crosshairCandidate;
                        lockTicks = 1;
                        locked = false;
                        graceTicks = 0;
                        losMissTicks = 0;
                        switchCandidateId = null;
                        switchTicks = 0;
                    }
                } else {
                    switchCandidateId = null;
                    switchTicks = 0;
                }
                return;
            }

            // Acquiring / idle state
            if (crosshairCandidate != null) {
                if (crosshairCandidate.equals(targetId)) {
                    graceTicks = 0;
                    lockTicks = Math.min(LOCK_REQUIRED_TICKS, lockTicks + 1);
                    if (lockTicks >= LOCK_REQUIRED_TICKS) {
                        locked = true;
                        losMissTicks = 0;
                    }
                } else if (targetId == null) {
                    targetId = crosshairCandidate;
                    lockTicks = 1;
                    graceTicks = 0;
                } else {
                    graceTicks++;
                    if (graceTicks >= ACQUIRE_SWITCH_GRACE_TICKS) {
                        targetId = crosshairCandidate;
                        lockTicks = 1;
                        graceTicks = 0;
                    }
                }
            } else if (targetId != null) {
                graceTicks++;
                if (graceTicks > ACQUIRE_GRACE_TICKS) {
                    reset();
                }
            }
        }

        public void reset() {
            targetId = null;
            lockTicks = 0;
            locked = false;
            graceTicks = 0;
            losMissTicks = 0;
            switchCandidateId = null;
            switchTicks = 0;
        }

        @Nullable
        public UUID targetId() {
            return targetId;
        }

        public int lockTicks() {
            return lockTicks;
        }

        public boolean isLocked() {
            return locked;
        }

        public int graceTicks() {
            return graceTicks;
        }

        public int losMissTicks() {
            return losMissTicks;
        }

        public int switchTicks() {
            return switchTicks;
        }
    }
}
