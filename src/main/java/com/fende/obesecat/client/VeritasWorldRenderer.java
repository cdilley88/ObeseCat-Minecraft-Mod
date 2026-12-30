package com.fende.obesecat.client;

import com.fende.obesecat.world.VeritasSpectacleMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Client-side 3D spectacle renderer for the Veritas (Paco) Divine Judgment summon:
 * consecrated golden-ivory sanctuary floor, overhead heavenly aperture halo,
 * double-layered holy-fire nova dome, 8-pointed Celestial Sunburst Magicite Sigil,
 * colossal Pillar of Heaven, 6 radiant seraphic wings & twin angelic halos locked to
 * Veritas's figure-eight orbit, jagged golden-white holy lightning bolts, rising
 * sacred fire vortex ribbons, Mach shockwave ring, and cathedral god-rays.
 */
public final class VeritasWorldRenderer {
    private static final int SPHERE_RINGS = 12;
    private static final int SPHERE_SECTORS = 24;
    private static final Vector3f[][] UNIT_SPHERE = FireballMesh.unitSphere(SPHERE_RINGS, SPHERE_SECTORS);
    private static final List<ActiveSpectacle> ACTIVE = new ArrayList<>();

    private VeritasWorldRenderer() {
    }

    public static void spawn(BlockPos origin, int castTicks, int attackTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        long startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        long seed = origin.asLong() ^ (startTick * 0x564552495441534CL);
        ACTIVE.add(new ActiveSpectacle(Vec3.atCenterOf(origin), startTick, castTicks, attackTicks, seed));
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ACTIVE.clear();
        }
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ACTIVE.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        long gameTime = minecraft.level.getGameTime();
        DeltaTracker deltaTracker = event.getPartialTick();
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);

        ACTIVE.removeIf(s -> {
            float elapsed = (float) (gameTime - s.startTick) + partialTick;
            return elapsed < -2.0F || elapsed >= s.totalTicks();
        });
        if (ACTIVE.isEmpty()) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();

        // =========================================================================
        // PASS 1: Consecrated Sanctuary Floor, Heavenly Aperture & Holy-Fire Nova Dome
        // =========================================================================
        boolean renderedBody = false;
        VertexConsumer bodyConsumer = null;

        for (ActiveSpectacle s : ACTIVE) {
            float elapsed = (float) (gameTime - s.startTick) + partialTick;
            float attackAge = elapsed - s.castTicks;
            if (attackAge < 0.0F || attackAge >= s.attackTicks) {
                continue;
            }
            if (!renderedBody) {
                bodyConsumer = bufferSource.getBuffer(RenderType.debugQuads());
                renderedBody = true;
            }

            float env = attackEnvelope(attackAge, s.attackTicks);
            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y, s.center.z - camPos.z);
            Matrix4f matrix = poseStack.last().pose();

            renderSanctuaryFloor(bodyConsumer, matrix, attackAge, env);
            renderHeavenlyAperture(bodyConsumer, matrix, attackAge, env);

            if (attackAge >= VeritasSpectacleMath.JUDGMENT_TICK) {
                float domeR = VeritasSpectacleMath.judgmentDomeRadius(attackAge);
                float rem = Math.max(0.0F, s.attackTicks - attackAge);
                float fade = Mth.clamp(rem / 20.0F, 0.0F, 1.0F);
                int outerA = Mth.clamp((int) (fade * 150.0F), 0, 175);
                int innerA = Mth.clamp((int) (fade * 185.0F), 0, 210);
                if (domeR > 0.1F && outerA > 4) {
                    renderSphere(bodyConsumer, matrix, 0.0F, 1.8F, 0.0F, domeR, 255, 178, 48, outerA);
                    renderSphere(bodyConsumer, matrix, 0.0F, 1.8F, 0.0F, domeR * 0.84F, 255, 250, 224, innerA);
                }
            }

            poseStack.popPose();
        }
        if (renderedBody) {
            bufferSource.endBatch(RenderType.debugQuads());
        }

        // =========================================================================
        // PASS 2: Sunburst Sigil, Pillar of Heaven, Seraphic Wings, Halos, Lightning & Ribbons
        // =========================================================================
        boolean renderedGlow = false;
        VertexConsumer glowConsumer = null;

        for (ActiveSpectacle s : ACTIVE) {
            float elapsed = (float) (gameTime - s.startTick) + partialTick;
            if (elapsed < 0.0F || elapsed >= s.totalTicks()) {
                continue;
            }
            if (!renderedGlow) {
                glowConsumer = bufferSource.getBuffer(RenderType.lightning());
                renderedGlow = true;
            }

            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y, s.center.z - camPos.z);
            Matrix4f matrix = poseStack.last().pose();

            if (elapsed < s.castTicks) {
                renderSunburstSigil(glowConsumer, matrix, elapsed, s.castTicks);
            } else {
                float attackAge = elapsed - s.castTicks;
                float env = attackEnvelope(attackAge, s.attackTicks);
                float[] off = VeritasSpectacleMath.veritasOffset(attackAge);
                float pulse = VeritasSpectacleMath.radiancePulse(elapsed, s.castTicks, s.attackTicks);

                renderPillarOfHeaven(glowConsumer, matrix, attackAge, env, pulse);
                renderSeraphicWingsAndHalos(poseStack, glowConsumer, off[0], off[1], off[2], attackAge, env);
                renderHolyLightningBolts(glowConsumer, matrix, attackAge, env, s.seed);
                renderSacredFireRibbons(glowConsumer, matrix, attackAge, env);

                if (attackAge >= VeritasSpectacleMath.JUDGMENT_TICK) {
                    renderJudgmentShockwaveRing(glowConsumer, matrix, attackAge, s.attackTicks);
                } else {
                    emitRing(glowConsumer, matrix, 12.0F, 0.24F, 0.14F, 48,
                            255, 224, 118, Mth.clamp((int) (env * 165.0F), 0, 200));
                }
            }

            poseStack.popPose();
        }
        if (renderedGlow) {
            bufferSource.endBatch(RenderType.lightning());
        }

        // =========================================================================
        // PASS 3: Golden-White Cathedral God-Rays (manifest 0..16t & Judgment 74..98t)
        // =========================================================================
        boolean renderedRays = false;
        VertexConsumer rayConsumer = null;

        for (ActiveSpectacle s : ACTIVE) {
            float elapsed = (float) (gameTime - s.startTick) + partialTick;
            float attackAge = elapsed - s.castTicks;
            if (attackAge < 0.0F || attackAge >= s.attackTicks) {
                continue;
            }
            float rayIntensity = 0.0F;
            if (attackAge <= 16.0F) {
                rayIntensity = (float) Math.sin((attackAge / 16.0F) * Math.PI) * 0.78F;
            } else if (attackAge >= 74.0F && attackAge <= 98.0F) {
                rayIntensity = (float) Math.sin(((attackAge - 74.0F) / 24.0F) * Math.PI);
            }
            if (rayIntensity <= 0.02F) {
                continue;
            }
            if (!renderedRays) {
                rayConsumer = bufferSource.getBuffer(RenderType.dragonRays());
                renderedRays = true;
            }

            float[] off = VeritasSpectacleMath.veritasOffset(attackAge);
            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x + off[0], s.center.y - camPos.y + off[1], s.center.z - camPos.z + off[2]);
            renderCathedralRays(poseStack, rayConsumer, 24.0F + rayIntensity * 22.0F, rayIntensity, attackAge, s.seed);
            poseStack.popPose();
        }
        if (renderedRays) {
            bufferSource.endBatch(RenderType.dragonRays());
        }
    }

    private static float attackEnvelope(float attackAge, int attackTicks) {
        float fadeIn = attackAge < 6.0F ? Mth.clamp(attackAge / 6.0F, 0.0F, 1.0F) : 1.0F;
        float rem = attackTicks - attackAge;
        float fadeOut = rem < 12.0F ? Mth.clamp(rem / 12.0F, 0.0F, 1.0F) : 1.0F;
        return fadeIn * fadeOut;
    }

    private static void renderSanctuaryFloor(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        float grow = 1.0F - (float) Math.exp(-attackAge / 9.0F);
        float radius = 2.0F + grow * 10.0F;
        int alpha = Mth.clamp((int) (env * 122.0F), 0, 155);
        if (alpha <= 4) {
            return;
        }
        int segs = 24;
        float y = 0.06F;
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0D;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0D;
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;

            consumer.addVertex(matrix, 0.0F, y, 0.0F).setColor(255, 251, 224, alpha);
            consumer.addVertex(matrix, x0, y, z0).setColor(255, 198, 72, (int) (alpha * 0.42F));
            consumer.addVertex(matrix, x1, y, z1).setColor(255, 198, 72, (int) (alpha * 0.42F));
            consumer.addVertex(matrix, 0.0F, y, 0.0F).setColor(255, 251, 224, alpha);
        }
    }

    private static void renderHeavenlyAperture(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        int a = Mth.clamp((int) (env * 155.0F), 0, 185);
        if (a <= 4) {
            return;
        }
        float pulse = 1.0F + 0.08F * (float) Math.sin(attackAge * 0.16F);
        float y = 26.0F;
        float innerR = 6.5F * pulse;
        float outerR = 14.5F * pulse;
        int segs = 24;
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0D;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0D;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            // Facing downward so players below see the glowing portal in heaven
            consumer.addVertex(matrix, c0 * innerR, y, s0 * innerR).setColor(255, 252, 232, a);
            consumer.addVertex(matrix, c1 * innerR, y, s1 * innerR).setColor(255, 252, 232, a);
            consumer.addVertex(matrix, c1 * outerR, y, s1 * outerR).setColor(255, 188, 62, 0);
            consumer.addVertex(matrix, c0 * outerR, y, s0 * outerR).setColor(255, 188, 62, 0);

            consumer.addVertex(matrix, c0 * outerR, y, s0 * outerR).setColor(255, 188, 62, 0);
            consumer.addVertex(matrix, c1 * outerR, y, s1 * outerR).setColor(255, 188, 62, 0);
            consumer.addVertex(matrix, c1 * innerR, y, s1 * innerR).setColor(255, 252, 232, a);
            consumer.addVertex(matrix, c0 * innerR, y, s0 * innerR).setColor(255, 252, 232, a);
        }
    }

    private static void renderSunburstSigil(VertexConsumer consumer, Matrix4f matrix, float elapsed, int castTicks) {
        float progress = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        float r = 2.0F + 10.0F * eased;
        int a = Mth.clamp((int) (progress * 238.0F), 0, 248);
        float y = 0.14F;

        emitRing(consumer, matrix, r, 0.28F, y, 32, 255, 218, 92, a);
        emitRing(consumer, matrix, r * 0.68F, 0.20F, y + 0.04F, 24, 255, 251, 224, (int) (a * 0.92F));

        // 8-pointed rotating Celestial Sunburst
        float spin = elapsed * 0.095F;
        for (int i = 0; i < 8; i++) {
            double ang = spin + i * (Math.PI / 4.0D);
            float rayLen = (i % 2 == 0) ? r * 1.12F : r * 0.82F;
            float ex = (float) Math.cos(ang) * rayLen;
            float ez = (float) Math.sin(ang) * rayLen;
            emitBeamSegment(consumer, matrix, 0.0F, y + 0.03F, 0.0F, ex, y + 0.03F, ez,
                    (i % 2 == 0) ? 0.20F : 0.13F, 255, 244, 194, a);
        }

        // Rising golden sanctification beam previewing the Pillar of Heaven
        float beamR = 0.35F + progress * 1.15F;
        int beamA = Mth.clamp((int) (progress * 115.0F), 0, 140);
        emitCylinderBeam(consumer, matrix, beamR, 0.0F, 65.0F, 12, 255, 232, 142, beamA);
    }

    private static void renderPillarOfHeaven(
            VertexConsumer consumer, Matrix4f matrix, float attackAge, float env, float pulse
    ) {
        float judgmentBoost = attackAge >= VeritasSpectacleMath.JUDGMENT_TICK
                ? 1.0F + Math.max(0.0F, 1.0F - (attackAge - VeritasSpectacleMath.JUDGMENT_TICK) / 14.0F) * 1.25F
                : 1.0F;
        float coreR = (1.55F + pulse * 0.55F) * judgmentBoost;
        float outerR = (3.4F + pulse * 1.0F) * judgmentBoost;
        int coreA = Mth.clamp((int) (env * (165.0F + pulse * 60.0F)), 0, 235);
        int outerA = Mth.clamp((int) (env * (76.0F + pulse * 48.0F)), 0, 155);

        emitCylinderBeam(consumer, matrix, coreR, 0.0F, 110.0F, 16, 255, 252, 230, coreA);
        emitCylinderBeam(consumer, matrix, outerR, 0.0F, 110.0F, 18, 255, 196, 68, outerA);
    }

    private static void renderSeraphicWingsAndHalos(
            PoseStack poseStack, VertexConsumer consumer,
            float ox, float oy, float oz, float attackAge, float env
    ) {
        int a = Mth.clamp((int) (env * 215.0F), 0, 240);
        if (a <= 5) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);

        // Twin counter-rotating angelic halos tilted around Veritas
        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf().rotationXYZ(0.35F, attackAge * 0.075F, 0.25F));
        emitRing(consumer, poseStack.last().pose(), 5.4F, 0.22F, 0.0F, 32, 255, 236, 152, a);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf().rotationXYZ(-0.55F, -attackAge * 0.09F, -0.30F));
        emitRing(consumer, poseStack.last().pose(), 4.2F, 0.16F, 0.0F, 28, 255, 251, 224, (int) (a * 0.9F));
        poseStack.popPose();

        // 6 radiant seraphic golden wings (3 left, 3 right), gently flapping
        float flap = (float) Math.sin(attackAge * 0.13F) * 0.18F;
        Matrix4f m = poseStack.last().pose();
        for (int pair = 0; pair < 3; pair++) {
            float yOff = 1.6F - pair * 1.45F;
            float span = 7.4F - pair * 1.1F;
            float lift = 2.6F - pair * 1.1F + flap * (3.0F - pair);
            float zOff = -0.7F - pair * 0.35F;

            for (int side : new int[]{-1, 1}) {
                float sx = side * 1.0F;
                float mx = side * span * 0.58F;
                float tx = side * span;
                float my = yOff + lift * 0.72F;
                float ty = yOff + lift;

                int r1 = 255, g1 = 248, b1 = 212;
                int r2 = 255, g2 = 178, b2 = 52;
                // Double-sided wing feather quad
                consumer.addVertex(m, sx, yOff + 0.45F, zOff).setColor(r1, g1, b1, a);
                consumer.addVertex(m, mx, my + 0.95F, zOff - 0.55F).setColor(r1, g1, b1, (int) (a * 0.85F));
                consumer.addVertex(m, tx, ty, zOff - 1.1F).setColor(r2, g2, b2, 0);
                consumer.addVertex(m, mx * 0.82F, yOff - 0.65F, zOff - 0.35F).setColor(r2, g2, b2, (int) (a * 0.55F));

                consumer.addVertex(m, mx * 0.82F, yOff - 0.65F, zOff - 0.35F).setColor(r2, g2, b2, (int) (a * 0.55F));
                consumer.addVertex(m, tx, ty, zOff - 1.1F).setColor(r2, g2, b2, 0);
                consumer.addVertex(m, mx, my + 0.95F, zOff - 0.55F).setColor(r1, g1, b1, (int) (a * 0.85F));
                consumer.addVertex(m, sx, yOff + 0.45F, zOff).setColor(r1, g1, b1, a);
            }
        }

        poseStack.popPose();
    }

    private static void renderHolyLightningBolts(
            VertexConsumer consumer, Matrix4f matrix, float attackAge, float env, long seed
    ) {
        int tickInt = (int) Math.floor(attackAge);
        boolean isVolley = (tickInt % 20 <= 3) || (tickInt >= VeritasSpectacleMath.JUDGMENT_TICK - 1 && tickInt <= VeritasSpectacleMath.JUDGMENT_TICK + 6);
        int window = tickInt / 6;
        int boltCount = isVolley ? 6 : 3;
        int a = Mth.clamp((int) (env * (isVolley ? 245.0F : 205.0F)), 0, 255);
        if (a <= 5) {
            return;
        }
        RandomSource rng = RandomSource.create(seed ^ (window * 0x484F4C59L) ^ (isVolley ? 0x1337L : 0L));
        int segs = 10;
        for (int b = 0; b < boltCount; b++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double rad = 2.0D + rng.nextDouble() * 9.5D;
            float gx = (float) (Math.cos(ang) * rad);
            float gz = (float) (Math.sin(ang) * rad);
            float tx = gx * 0.42F;
            float tz = gz * 0.42F;
            float px = tx, py = 26.0F, pz = tz;
            for (int s = 1; s <= segs; s++) {
                float f = s / (float) segs;
                float jitter = (s == segs) ? 0.0F : 1.15F;
                float nx = Mth.lerp(f, tx, gx) + (rng.nextFloat() - 0.5F) * 2.0F * jitter;
                float ny = Mth.lerp(f, 26.0F, 0.1F);
                float nz = Mth.lerp(f, tz, gz) + (rng.nextFloat() - 0.5F) * 2.0F * jitter;
                // Outer golden aura + inner ivory-white core
                emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz, 0.24F, 255, 204, 64, (int) (a * 0.65F));
                emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz, 0.10F, 255, 254, 238, a);
                px = nx; py = ny; pz = nz;
            }
        }
    }

    private static void renderSacredFireRibbons(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        int a = Mth.clamp((int) (env * 175.0F), 0, 210);
        int segs = 12;
        for (int r = 0; r < 6; r++) {
            double baseAng = attackAge * 0.19D + r * (Math.PI / 3.0D);
            float rad = 6.2F + (r % 2) * 2.8F;
            float px = 0.0F, py = 0.0F, pz = 0.0F;
            boolean amber = (r % 2 == 1);
            int cr = 255, cg = amber ? 158 : 228, cb = amber ? 44 : 112;
            for (int s = 0; s <= segs; s++) {
                float f = s / (float) segs;
                double ang = baseAng + f * 2.5D;
                float nx = (float) Math.cos(ang) * (rad * (0.95F - f * 0.22F));
                float ny = 0.25F + f * 17.5F;
                float nz = (float) Math.sin(ang) * (rad * (0.95F - f * 0.22F));
                if (s > 0) {
                    emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz,
                            0.20F, cr, cg, cb, (int) (a * Math.sin(f * Math.PI)));
                }
                px = nx; py = ny; pz = nz;
            }
        }
    }

    private static void renderJudgmentShockwaveRing(
            VertexConsumer consumer, Matrix4f matrix, float attackAge, int attackTicks
    ) {
        float dt = attackAge - VeritasSpectacleMath.JUDGMENT_TICK;
        float span = Math.max(1.0F, attackTicks - VeritasSpectacleMath.JUDGMENT_TICK);
        float u = Mth.clamp(dt / span, 0.0F, 1.0F);
        int a = Mth.clamp((int) ((1.0F - u) * 250.0F), 0, 255);
        if (a <= 4) {
            return;
        }
        float r = 2.0F + u * 15.0F;
        emitRing(consumer, matrix, r, 0.85F + (1.0F - u) * 0.7F, 0.20F, 56, 255, 250, 224, a);
        emitRing(consumer, matrix, r * 0.86F, 0.48F, 0.28F, 52, 255, 182, 54, (int) (a * 0.88F));
    }

    private static void renderCathedralRays(
            PoseStack poseStack, VertexConsumer consumer,
            float rayLength, float intensity, float attackAge, long seed
    ) {
        int a = Mth.clamp((int) (intensity * 215.0F), 0, 255);
        if (a <= 4) {
            return;
        }
        poseStack.pushPose();
        RandomSource rng = RandomSource.create(seed ^ 0x77D1F14EL);
        Quaternionf rot = new Quaternionf();
        for (int i = 0; i < 18; i++) {
            rot.rotationXYZ(rng.nextFloat() * 6.28318F, rng.nextFloat() * 6.28318F + attackAge * 0.015F, rng.nextFloat() * 6.28318F);
            poseStack.mulPose(rot);
            Matrix4f m = poseStack.last().pose();
            float len = rayLength * (0.72F + rng.nextFloat() * 0.58F);
            float w = 1.6F + rng.nextFloat() * 2.4F;
            boolean amber = (i % 3 == 0);
            int tr = 255, tg = amber ? 158 : 220, tb = amber ? 44 : 96;

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(255, 252, 232, a);
            consumer.addVertex(m, -w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, w, len, w).setColor(tr, tg, tb, 0);

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(255, 252, 232, a);
            consumer.addVertex(m, w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, -w, len, w).setColor(tr, tg, tb, 0);
        }
        poseStack.popPose();
    }

    private static void emitCylinderBeam(
            VertexConsumer consumer, Matrix4f matrix,
            float radius, float y0, float y1, int segs,
            int r, int g, int b, int a
    ) {
        if (a <= 3) {
            return;
        }
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0D;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0D;
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;

            consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
            consumer.addVertex(matrix, x1, y0, z1).setColor(r, g, b, a);
            consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, 0);
            consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, 0);

            consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, 0);
            consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, 0);
            consumer.addVertex(matrix, x1, y0, z1).setColor(r, g, b, a);
            consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
        }
    }

    private static void renderSphere(
            VertexConsumer consumer, Matrix4f matrix,
            float cx, float cy, float cz, float radius,
            int r, int g, int b, int a
    ) {
        for (int ri = 0; ri < SPHERE_RINGS; ri++) {
            for (int si = 0; si < SPHERE_SECTORS; si++) {
                Vector3f v00 = UNIT_SPHERE[ri][si];
                Vector3f v01 = UNIT_SPHERE[ri][si + 1];
                Vector3f v11 = UNIT_SPHERE[ri + 1][si + 1];
                Vector3f v10 = UNIT_SPHERE[ri + 1][si];

                consumer.addVertex(matrix, cx + v00.x * radius, cy + v00.y * radius, cz + v00.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v01.x * radius, cy + v01.y * radius, cz + v01.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v11.x * radius, cy + v11.y * radius, cz + v11.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v10.x * radius, cy + v10.y * radius, cz + v10.z * radius).setColor(r, g, b, a);

                consumer.addVertex(matrix, cx + v10.x * radius, cy + v10.y * radius, cz + v10.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v11.x * radius, cy + v11.y * radius, cz + v11.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v01.x * radius, cy + v01.y * radius, cz + v01.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v00.x * radius, cy + v00.y * radius, cz + v00.z * radius).setColor(r, g, b, a);
            }
        }
    }

    private static void emitRing(
            VertexConsumer consumer, Matrix4f matrix,
            float radius, float halfWidth, float y, int segs,
            int r, int g, int b, int a
    ) {
        float inner = Math.max(0.05F, radius - halfWidth);
        float outer = radius + halfWidth;
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0D;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0D;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            consumer.addVertex(matrix, c0 * inner, y, s0 * inner).setColor(r, g, b, a);
            consumer.addVertex(matrix, c0 * outer, y, s0 * outer).setColor(r, g, b, 0);
            consumer.addVertex(matrix, c1 * outer, y, s1 * outer).setColor(r, g, b, 0);
            consumer.addVertex(matrix, c1 * inner, y, s1 * inner).setColor(r, g, b, a);

            consumer.addVertex(matrix, c1 * inner, y, s1 * inner).setColor(r, g, b, a);
            consumer.addVertex(matrix, c1 * outer, y, s1 * outer).setColor(r, g, b, 0);
            consumer.addVertex(matrix, c0 * outer, y, s0 * outer).setColor(r, g, b, 0);
            consumer.addVertex(matrix, c0 * inner, y, s0 * inner).setColor(r, g, b, a);
        }
    }

    private static void emitBeamSegment(
            VertexConsumer consumer, Matrix4f matrix,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float hw, int r, int g, int b, int a
    ) {
        consumer.addVertex(matrix, x0 - hw, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0 + hw, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1 + hw, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1 - hw, y1, z1).setColor(r, g, b, a);

        consumer.addVertex(matrix, x0, y0, z0 - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y0, z0 + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1 + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1 - hw).setColor(r, g, b, a);
    }

    private static final class ActiveSpectacle {
        final Vec3 center;
        final long startTick;
        final int castTicks;
        final int attackTicks;
        final long seed;

        ActiveSpectacle(Vec3 center, long startTick, int castTicks, int attackTicks, long seed) {
            this.center = center;
            this.startTick = startTick;
            this.castTicks = castTicks;
            this.attackTicks = attackTicks;
            this.seed = seed;
        }

        int totalTicks() {
            return castTicks + attackTicks;
        }
    }
}
