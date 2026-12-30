package com.fende.obesecat.world;

import net.minecraft.util.Mth;

/**
 * Pure timeline, frozen-descent, spire-growth, frost-vignette, and shatter-flash math
 * for the Praxis (Domino) sub-zero blizzard summon spectacle.
 * Shared by server, client, and headless JUnit tests.
 */
public final class PraxisSpectacleMath {
    public static final int DEFAULT_CAST_TICKS = 30;
    public static final int DEFAULT_ATTACK_TICKS = 100;
    public static final int DEFAULT_TOTAL_TICKS = DEFAULT_CAST_TICKS + DEFAULT_ATTACK_TICKS;

    public static final int SHATTER_TICK = 80;
    public static final double FULL_EFFECT_DISTANCE = 24.0D;
    public static final double MAX_EFFECT_DISTANCE = 64.0D;
    public static final float MAX_CAMERA_ROLL_DEG = 2.2F;

    private PraxisSpectacleMath() {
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
     * Exact descent height matching PraxisSummonManager.animateFrozenDescent.
     */
    public static float praxisY(float attackAge) {
        double descent = Math.min(1.0D, Math.max(0.0D, attackAge) / 35.0D);
        double settledY = 5.0D + Math.sin(attackAge * 0.045D) * 0.22D;
        return (float) (8.5D + (settledY - 8.5D) * (1.0D - Math.pow(1.0D - descent, 3.0D)));
    }

    /**
     * Growth multiplier for the 12 glacial crystal spires around the perimeter.
     * Rapidly erupts across 0..16, holds solid through SHATTER_TICK (80), then shatters to 0.
     */
    public static float spireGrowth(float attackAge) {
        if (attackAge < 0.0F || attackAge >= SHATTER_TICK) {
            return 0.0F;
        }
        if (attackAge < 16.0F) {
            float u = attackAge / 16.0F;
            return 1.0F - (1.0F - u) * (1.0F - u) * (1.0F - u);
        }
        return 1.0F;
    }

    /**
     * Screen frost vignette intensity across the full summon lifecycle.
     */
    public static float frostIntensity(float elapsed, int castTicks, int attackTicks) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total) {
            return 0.0F;
        }
        if (elapsed < castTicks) {
            return 0.45F * Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
        }
        float attackAge = elapsed - castTicks;
        if (attackAge < SHATTER_TICK) {
            float u = attackAge / (float) SHATTER_TICK;
            return Mth.lerp(u, 0.45F, 1.0F);
        }
        float meltSpan = Math.max(1.0F, attackTicks - SHATTER_TICK);
        float u = Mth.clamp((attackAge - SHATTER_TICK) / meltSpan, 0.0F, 1.0F);
        return 1.0F - (u * u);
    }

    /**
     * Blinding crystalline diamond-dust shatter flash peaking at SHATTER_TICK (80).
     */
    public static float shatterFlashAlpha(float attackAge, float distFactor) {
        if (distFactor <= 0.0F || attackAge < SHATTER_TICK - 1.0F || attackAge > SHATTER_TICK + 15.0F) {
            return 0.0F;
        }
        if (attackAge < SHATTER_TICK) {
            float u = attackAge - (SHATTER_TICK - 1.0F);
            return Mth.clamp(0.68F * distFactor * u, 0.0F, 0.68F);
        }
        float u = (attackAge - SHATTER_TICK) / 15.0F;
        return Mth.clamp(0.68F * distFactor * (1.0F - u) * (1.0F - u), 0.0F, 0.68F);
    }

    /**
     * Gentle gale sway + crisp shatter shiver strictly clamped to [-MAX_CAMERA_ROLL_DEG, +MAX_CAMERA_ROLL_DEG].
     */
    public static float cameraRollDegrees(float elapsed, int castTicks, int attackTicks, float distFactor) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total || distFactor <= 0.0F) {
            return 0.0F;
        }
        float attackAge = elapsed - castTicks;
        float frost = frostIntensity(elapsed, castTicks, attackTicks);
        float sway = (float) Math.sin(elapsed * 0.24F) * 0.55F * frost;
        float shiver = 0.0F;
        if (attackAge >= SHATTER_TICK && attackAge <= SHATTER_TICK + 10.0F) {
            float sEnv = 1.0F - (attackAge - SHATTER_TICK) / 10.0F;
            shiver = (float) Math.sin(attackAge * 2.8F) * sEnv * 0.9F;
        }
        return Mth.clamp((sway + shiver) * distFactor * MAX_CAMERA_ROLL_DEG, -MAX_CAMERA_ROLL_DEG, MAX_CAMERA_ROLL_DEG);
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
