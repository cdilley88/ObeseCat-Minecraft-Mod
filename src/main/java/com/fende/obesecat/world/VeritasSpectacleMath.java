package com.fende.obesecat.world;

import net.minecraft.util.Mth;

/**
 * Pure timeline, sanctified-orbit, radiance-pulse, Judgment-dome, flash, and camera-roll math
 * for the Veritas (Paco) holy lightning / sacred fire / Divine Judgment summon spectacle.
 * Shared by server, client, and headless JUnit tests.
 */
public final class VeritasSpectacleMath {
    public static final int DEFAULT_CAST_TICKS = 30;
    public static final int DEFAULT_ATTACK_TICKS = 100;
    public static final int DEFAULT_TOTAL_TICKS = DEFAULT_CAST_TICKS + DEFAULT_ATTACK_TICKS;

    public static final int JUDGMENT_TICK = 78;
    public static final double FULL_EFFECT_DISTANCE = 24.0D;
    public static final double MAX_EFFECT_DISTANCE = 64.0D;
    public static final float MAX_CAMERA_ROLL_DEG = 2.0F;

    private VeritasSpectacleMath() {
    }

    public static float distanceFactor(double distanceBlocks) {
        if (distanceBlocks <= FULL_EFFECT_DISTANCE) {
            return 1.0F;
        }
        if (distanceBlocks >= MAX_EFFECT_DISTANCE) {
            return 0.0F;
        }
        float t = (float) ((distanceBlocks - FULL_EFFECT_DISTANCE) / (MAX_EFFECT_DISTANCE - FULL_EFFECT_DISTANCE));
        return 1.0F - (t * t * (3.0F - 2.0F * t));
    }

    /**
     * Exact figure-eight orbit offset matching VeritasSummonManager.animateSanctifiedOrbit.
     */
    public static float[] veritasOffset(float attackAge) {
        double phase = attackAge * 0.055D;
        float x = (float) (Math.sin(phase) * 1.35D);
        float y = (float) (5.0D + Math.sin(phase * 2.0D) * 0.55D);
        float z = (float) (Math.sin(phase) * Math.cos(phase) * 0.9D);
        return new float[]{x, y, z};
    }

    /**
     * Expanding holy-fire nova dome radius across Divine Judgment (attackAge 78..99).
     * Cubic ease-out from 1.5 -> 15.2 blocks.
     */
    public static float judgmentDomeRadius(float attackAge) {
        if (attackAge < JUDGMENT_TICK) {
            return 0.0F;
        }
        float u = Mth.clamp((attackAge - JUDGMENT_TICK) / 21.0F, 0.0F, 1.0F);
        float eased = 1.0F - (1.0F - u) * (1.0F - u) * (1.0F - u);
        return Mth.lerp(eased, 1.5F, 15.2F);
    }

    /**
     * Radiant golden-ivory vignette pulse across the full summon lifecycle.
     * Peaks on manifest (cast+0), damage pulses (cast+20/+40/+60), and hits 1.0F at cast+78.
     */
    public static float radiancePulse(float elapsed, int castTicks, int attackTicks) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total) {
            return 0.0F;
        }
        if (elapsed < castTicks) {
            float u = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
            return 0.35F * u;
        }
        float attackAge = elapsed - castTicks;
        if (Math.abs(attackAge - JUDGMENT_TICK) < 0.01F) {
            return 1.0F;
        }

        float base;
        if (attackAge < JUDGMENT_TICK) {
            base = Mth.lerp(attackAge / (float) JUDGMENT_TICK, 0.38F, 0.72F);
        } else {
            float remSpan = Math.max(1.0F, attackTicks - JUDGMENT_TICK);
            float u = Mth.clamp((attackAge - JUDGMENT_TICK) / remSpan, 0.0F, 1.0F);
            base = (1.0F - u * u) * 0.78F;
        }

        float pulse = 0.0F;
        // Manifest and 20-tick holy lightning/damage pulses
        for (int beat : new int[]{0, 20, 40, 60}) {
            float d = attackAge - beat;
            if (d >= 0.0F && d <= 12.0F) {
                float u = d / 12.0F;
                pulse = Math.max(pulse, 0.42F * (1.0F - u) * (1.0F - u));
            }
        }
        // Divine Judgment peak at JUDGMENT_TICK (78)
        float jDist = Math.abs(attackAge - JUDGMENT_TICK);
        if (jDist <= 10.0F) {
            if (attackAge < JUDGMENT_TICK) {
                float u = 1.0F - jDist / 4.0F;
                if (u > 0.0F) {
                    pulse = Math.max(pulse, u * 0.35F);
                    base = Math.max(base, 0.72F + u * 0.28F);
                }
            } else {
                float u = 1.0F - jDist / 10.0F;
                pulse = Math.max(pulse, u * u * 0.45F);
                base = Math.max(base, 0.65F + u * u * 0.35F);
            }
        }

        return Mth.clamp(base + pulse * (1.0F - base), 0.0F, 1.0F);
    }

    /**
     * Blinding ivory-gold Divine Judgment flash: ramps 77->78 to 0.72*dist, decays (1-u)^2 across 78->95.
     */
    public static float judgmentFlashAlpha(float attackAge, float distFactor) {
        if (distFactor <= 0.0F || attackAge < JUDGMENT_TICK - 1.0F || attackAge > JUDGMENT_TICK + 17.0F) {
            return 0.0F;
        }
        if (attackAge < JUDGMENT_TICK) {
            float u = attackAge - (JUDGMENT_TICK - 1.0F);
            return Mth.clamp(0.72F * distFactor * u, 0.0F, 0.72F);
        }
        float u = (attackAge - JUDGMENT_TICK) / 17.0F;
        return Mth.clamp(0.72F * distFactor * (1.0F - u) * (1.0F - u), 0.0F, 0.72F);
    }

    /**
     * Reverent harmonic sway + sacred Judgment tremor, strictly clamped to [-MAX_CAMERA_ROLL_DEG, +MAX_CAMERA_ROLL_DEG].
     */
    public static float cameraRollDegrees(float elapsed, int castTicks, int attackTicks, float distFactor) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total || distFactor <= 0.0F) {
            return 0.0F;
        }
        float attackAge = elapsed - castTicks;
        float rad = radiancePulse(elapsed, castTicks, attackTicks);
        float sway = (float) Math.sin(elapsed * 0.19F) * 0.42F * rad;
        float tremor = 0.0F;
        if (attackAge >= JUDGMENT_TICK && attackAge <= JUDGMENT_TICK + 12.0F) {
            float env = 1.0F - (attackAge - JUDGMENT_TICK) / 12.0F;
            tremor = (float) Math.sin(attackAge * 2.5F) * env * 0.92F;
        }
        return Mth.clamp((sway + tremor) * distFactor * MAX_CAMERA_ROLL_DEG, -MAX_CAMERA_ROLL_DEG, MAX_CAMERA_ROLL_DEG);
    }

    public static float hash01(int seed) {
        int h = seed;
        h ^= (h >>> 16);
        h *= 0x7feb352d;
        h ^= (h >>> 15);
        h *= 0x846ca68b;
        h ^= (h >>> 16);
        return (h & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }
}
