package com.fende.obesecat.world;

import net.minecraft.util.Mth;

/**
 * Pure timeline, glitch-beat, distance-attenuation, and popup envelope math for the
 * Paradox (Dorito) summon spectacle. Shared by server, client, and headless JUnit tests.
 */
public final class ParadoxSpectacleMath {
    public static final int STAGE_BREACH = 0;
    public static final int STAGE_TAKEOVER = 1;
    public static final int STAGE_COLLAPSE = 2;
    public static final int STAGE_RESTORING = 3;

    public static final int DEFAULT_CAST_TICKS = 30;
    public static final int DEFAULT_ATTACK_TICKS = 100;
    public static final int DEFAULT_TOTAL_TICKS = DEFAULT_CAST_TICKS + DEFAULT_ATTACK_TICKS;

    public static final int TOASTY_START_OFFSET = 34;
    public static final int TOASTY_END_OFFSET = 64;
    public static final int CLIMAX_OFFSET = 82;

    public static final double FULL_EFFECT_DISTANCE = 24.0D;
    public static final double MAX_EFFECT_DISTANCE = 64.0D;
    public static final float MAX_CAMERA_ROLL_DEG = 3.8F;

    public static final String ASCII_GLYPHS = "@#▓▒░*+=-:.01X/\\$!?";

    private ParadoxSpectacleMath() {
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

    public static int stageForTick(float elapsed, int castTicks, int attackTicks) {
        if (elapsed < castTicks) {
            return STAGE_BREACH;
        }
        float attackElapsed = elapsed - castTicks;
        if (attackElapsed < attackTicks * 0.56F) {
            return STAGE_TAKEOVER;
        }
        if (attackElapsed < attackTicks * 0.84F) {
            return STAGE_COLLAPSE;
        }
        return STAGE_RESTORING;
    }

    /**
     * Beat-driven glitch surge curve in [0.0, 1.0], peaking on cast start, manifest,
     * every 20-tick damage pulse, climax, and deterministic micro-surges.
     */
    public static float glitchSpike(float elapsed, int castTicks, int attackTicks) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total) {
            return 0.0F;
        }

        float spike = 0.0F;
        spike = Math.max(spike, decayPulse(elapsed, 0.0F, 4.5F, 0.65F));
        spike = Math.max(spike, decayPulse(elapsed, castTicks, 3.8F, 1.0F));

        for (int offset = 20; offset < attackTicks; offset += 20) {
            spike = Math.max(spike, decayPulse(elapsed, castTicks + offset, 4.2F, 0.92F));
        }
        spike = Math.max(spike, decayPulse(elapsed, castTicks + CLIMAX_OFFSET, 3.4F, 1.0F));

        // Deterministic micro-surges mimicking CarlsonGlitchSaver autonomous slice bursts
        int tickBucket = (int) Math.floor(elapsed);
        float hash = hash01(tickBucket * 7919 + 104729);
        if (elapsed >= castTicks && elapsed < castTicks + attackTicks - 8 && hash > 0.78F) {
            float microPeak = 0.42F + (hash - 0.78F) * 2.1F;
            spike = Math.max(spike, microPeak);
        }

        // Smooth ramp-down during final restoring phase
        float remaining = total - elapsed;
        if (remaining < 10.0F) {
            spike *= Mth.clamp(remaining / 10.0F, 0.0F, 1.0F);
        }
        return Mth.clamp(spike, 0.0F, 1.0F);
    }

    /**
     * Envelope for the Mortal Kombat-style "MEOWSTY!!" Dorito popup:
     * fast ease-out pop-in (6t), cheeky hold (18t), snappy ease-in retract (6t).
     */
    public static float toastyProgress(float elapsed, int castTicks) {
        float start = castTicks + TOASTY_START_OFFSET;
        float end = castTicks + TOASTY_END_OFFSET;
        if (elapsed < start || elapsed >= end) {
            return 0.0F;
        }
        float local = elapsed - start;
        float span = end - start;
        if (local < 6.0F) {
            float u = local / 6.0F;
            return 1.0F - (1.0F - u) * (1.0F - u) * (1.0F - u);
        }
        if (local <= span - 6.0F) {
            return 1.0F;
        }
        float u = (local - (span - 6.0F)) / 6.0F;
        return 1.0F - (u * u);
    }

    /**
     * Reality-snap flash alpha at climax (attackAge == CLIMAX_OFFSET).
     */
    public static float climaxFlashAlpha(float elapsed, int castTicks, float distFactor) {
        if (distFactor <= 0.0F) {
            return 0.0F;
        }
        float peak = castTicks + CLIMAX_OFFSET;
        if (elapsed < peak - 2.0F || elapsed > peak + 14.0F) {
            return 0.0F;
        }
        float timeEnv;
        if (elapsed < peak) {
            timeEnv = (elapsed - (peak - 2.0F)) / 2.0F;
        } else {
            float u = (elapsed - peak) / 14.0F;
            timeEnv = (1.0F - u) * (1.0F - u);
        }
        return Mth.clamp(0.62F * distFactor * timeEnv, 0.0F, 0.62F);
    }

    /**
     * Beat-driven camera roll tilt strictly clamped within [-MAX_CAMERA_ROLL_DEG, +MAX_CAMERA_ROLL_DEG].
     */
    public static float cameraRollDegrees(float elapsed, int castTicks, int attackTicks, float distFactor) {
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total || distFactor <= 0.0F) {
            return 0.0F;
        }
        float spike = glitchSpike(elapsed, castTicks, attackTicks);
        float sway = (float) Math.sin(elapsed * 0.63F) * 0.65F + (float) Math.sin(elapsed * 1.91F) * 0.35F;
        float weight = elapsed < castTicks ? 0.32F : 1.0F;
        float roll = sway * spike * weight * distFactor * MAX_CAMERA_ROLL_DEG;
        return Mth.clamp(roll, -MAX_CAMERA_ROLL_DEG, MAX_CAMERA_ROLL_DEG);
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

    private static float decayPulse(float elapsed, float beatTick, float rate, float amplitude) {
        float dt = elapsed - beatTick;
        if (dt < 0.0F || dt > 16.0F) {
            return 0.0F;
        }
        return amplitude * (float) Math.exp(-dt / rate);
    }
}
