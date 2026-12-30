package com.fende.obesecat.world;

import net.minecraft.util.Mth;

/**
 * Pure timeline, triad-orbit, singularity-implosion, annihilation-dome, and sensory
 * envelope math for the Aequitas (Ember) antimatter summon spectacle.
 * Shared by server, client, and headless JUnit tests.
 */
public final class AequitasSpectacleMath {
    public static final int DEFAULT_CAST_TICKS = 30;
    public static final int DEFAULT_ATTACK_TICKS = 100;
    public static final int DEFAULT_TOTAL_TICKS = DEFAULT_CAST_TICKS + DEFAULT_ATTACK_TICKS;

    public static final int IMPLOSION_START_TICK = 72;
    public static final int DETONATION_TICK = 77;
    public static final float SINGULARITY_Y = 5.2F;

    public static final double FULL_EFFECT_DISTANCE = 24.0D;
    public static final double MAX_EFFECT_DISTANCE = 64.0D;
    public static final float MAX_CAMERA_ROLL_DEG = 2.8F;

    private AequitasSpectacleMath() {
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
     * Exact orbital position matching AequitasSummonManager.animateStormTriad so the
     * client-side lightning tether web locks precisely onto the 3 circling sprites.
     */
    public static float[] triadOffset(float attackAge, int index, int count) {
        int safeCount = Math.max(1, count);
        double phase = attackAge * 0.13D;
        double charge = 0.5D + 0.5D * Math.sin(attackAge * 0.085D);
        double radius = 0.65D + charge * 3.2D;
        double angle = phase + index * Math.PI * 2.0D / safeCount;
        double x = Math.cos(angle) * radius;
        double y = 5.0D + Math.sin(phase * 2.0D + index * Math.PI * 2.0D / 3.0D) * 0.8D;
        double z = Math.sin(angle) * radius;
        return new float[]{(float) x, (float) y, (float) z};
    }

    /**
     * Radius of the dark antimatter event horizon sphere before detonation.
     * Swells during cast, pulses during storm, pinches violently during implosion (72..77),
     * then drops to 0.0 at detonation (replaced by the expanding annihilation dome).
     */
    public static float singularityRadius(float elapsed, int castTicks, int attackTicks) {
        if (elapsed < 0.0F) {
            return 0.0F;
        }
        if (elapsed < castTicks) {
            float u = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
            float eased = u * u * (3.0F - 2.0F * u);
            return Mth.lerp(eased, 0.35F, 1.85F);
        }
        float attackAge = elapsed - castTicks;
        if (attackAge < IMPLOSION_START_TICK) {
            float charge = 0.5F + 0.5F * (float) Math.sin(attackAge * 0.14F);
            return 1.45F + charge * 0.80F;
        }
        if (attackAge < DETONATION_TICK) {
            float u = Mth.clamp((attackAge - IMPLOSION_START_TICK) / (float) (DETONATION_TICK - IMPLOSION_START_TICK), 0.0F, 1.0F);
            float pinch = u * u;
            return Mth.lerp(pinch, 2.1F, 0.25F);
        }
        return 0.0F;
    }

    /**
     * Expanding annihilation shockwave shell starting at DETONATION_TICK (77..99).
     */
    public static float annihilationDomeRadius(float attackAge) {
        if (attackAge < DETONATION_TICK) {
            return 0.0F;
        }
        float u = Mth.clamp((attackAge - DETONATION_TICK) / 22.0F, 0.0F, 1.0F);
        float eased = 1.0F - (1.0F - u) * (1.0F - u) * (1.0F - u);
        return Mth.lerp(eased, 1.2F, 14.8F);
    }

    /**
     * Beat-driven intensity in [0.0, 1.0] peaking on manifest, every 20-tick pulse,
     * and the antimatter detonation at castTicks + DETONATION_TICK.
     */
    public static float pulseIntensity(float elapsed, int castTicks, int attackTicks) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total) {
            return 0.0F;
        }
        float peak = 0.0F;
        peak = Math.max(peak, decayPulse(elapsed, castTicks, 4.0F, 0.90F));
        for (int offset = 20; offset < IMPLOSION_START_TICK; offset += 20) {
            peak = Math.max(peak, decayPulse(elapsed, castTicks + offset, 3.8F, 0.82F));
        }
        peak = Math.max(peak, decayPulse(elapsed, castTicks + DETONATION_TICK, 5.2F, 1.0F));
        return Mth.clamp(peak, 0.0F, 1.0F);
    }

    /**
     * Dramatic dark void-blink right as the singularity pinches to zero (73.5..77.0).
     */
    public static float implosionDarknessAlpha(float attackAge, float distFactor) {
        if (distFactor <= 0.0F || attackAge < 73.5F || attackAge >= DETONATION_TICK) {
            return 0.0F;
        }
        float u = Mth.clamp((attackAge - 73.5F) / (DETONATION_TICK - 73.5F), 0.0F, 1.0F);
        float env = u * u * (3.0F - 2.0F * u);
        return Mth.clamp(0.55F * distFactor * env, 0.0F, 0.55F);
    }

    /**
     * Blazing ultraviolet-white flash starting at DETONATION_TICK (77..93).
     */
    public static float annihilationFlashAlpha(float attackAge, float distFactor) {
        if (distFactor <= 0.0F || attackAge < DETONATION_TICK || attackAge > 93.0F) {
            return 0.0F;
        }
        float u = (attackAge - DETONATION_TICK) / 16.0F;
        float env = (1.0F - u) * (1.0F - u);
        return Mth.clamp(0.72F * distFactor * env, 0.0F, 0.72F);
    }

    /**
     * Subtle electromagnetic roll during pulses + crisp detonation jolt, clamped to ±MAX_CAMERA_ROLL_DEG.
     */
    public static float cameraRollDegrees(float elapsed, int castTicks, int attackTicks, float distFactor) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total || distFactor <= 0.0F) {
            return 0.0F;
        }
        float pulse = pulseIntensity(elapsed, castTicks, attackTicks);
        float osc = (float) Math.sin(elapsed * 0.71F) * 0.7F + (float) Math.sin(elapsed * 2.13F) * 0.3F;
        float attackAge = elapsed - castTicks;
        float weight = attackAge >= DETONATION_TICK && attackAge <= 90.0F ? 1.0F
                : (elapsed < castTicks ? 0.25F : 0.62F);
        float roll = osc * pulse * weight * distFactor * MAX_CAMERA_ROLL_DEG;
        return Mth.clamp(roll, -MAX_CAMERA_ROLL_DEG, MAX_CAMERA_ROLL_DEG);
    }

    private static float decayPulse(float elapsed, float beatTick, float rate, float amplitude) {
        float dt = elapsed - beatTick;
        if (dt < 0.0F || dt > 18.0F) {
            return 0.0F;
        }
        return amplitude * (float) Math.exp(-dt / rate);
    }
}
