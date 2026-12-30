package com.fende.obesecat.client;

import com.fende.obesecat.world.AequitasSpectacleMath;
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
 * Client-side 3D spectacle renderer for the Aequitas (Ember) antimatter summon.
 * Draws the dark singularity event horizon & accretion disc, triad lightning tether web
 * locked onto the 3 circling Ember sprites, relativistic gyro rings, overhead antimatter
 * storm bolts, expanding annihilation blast shell, and gamma-burst god-rays.
 */
public final class AequitasWorldRenderer {
    private static final int SPHERE_RINGS = 12;
    private static final int SPHERE_SECTORS = 24;
    private static final Vector3f[][] UNIT_SPHERE = FireballMesh.unitSphere(SPHERE_RINGS, SPHERE_SECTORS);
    private static final List<ActiveSpectacle> ACTIVE = new ArrayList<>();

    private AequitasWorldRenderer() {
    }

    public static void spawn(BlockPos origin, int castTicks, int attackTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        long startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        long seed = origin.asLong() ^ (startTick * 0x4145515549544153L);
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
        // PASS 1: Event Horizon Sphere, Accretion Disc & Annihilation Blast Shell
        // =========================================================================
        boolean renderedBody = false;
        VertexConsumer bodyConsumer = null;

        for (ActiveSpectacle s : ACTIVE) {
            float elapsed = (float) (gameTime - s.startTick) + partialTick;
            if (elapsed < 0.0F || elapsed >= s.totalTicks()) {
                continue;
            }
            if (!renderedBody) {
                bodyConsumer = bufferSource.getBuffer(RenderType.debugQuads());
                renderedBody = true;
            }

            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y, s.center.z - camPos.z);
            Matrix4f matrix = poseStack.last().pose();

            float singR = AequitasSpectacleMath.singularityRadius(elapsed, s.castTicks, s.attackTicks);
            float attackAge = elapsed - s.castTicks;

            if (singR > 0.02F) {
                renderSphere(bodyConsumer, matrix, 0.0F, AequitasSpectacleMath.SINGULARITY_Y, 0.0F,
                        singR, 5, 1, 14, 240);
                if (attackAge >= 0.0F) {
                    renderAccretionDisc(bodyConsumer, matrix, AequitasSpectacleMath.SINGULARITY_Y,
                            singR * 1.45F, singR * 3.1F, attackAge);
                }
            } else if (attackAge >= AequitasSpectacleMath.DETONATION_TICK) {
                float domeR = AequitasSpectacleMath.annihilationDomeRadius(attackAge);
                float rem = Math.max(0.0F, s.attackTicks - attackAge);
                float fade = Mth.clamp(rem / 18.0F, 0.0F, 1.0F);
                int outerA = Mth.clamp((int) (fade * 175.0F), 0, 200);
                int innerA = Mth.clamp((int) (fade * 145.0F), 0, 175);
                if (domeR > 0.1F && outerA > 4) {
                    renderSphere(bodyConsumer, matrix, 0.0F, 2.2F, 0.0F, domeR, 14, 4, 38, outerA);
                    renderSphere(bodyConsumer, matrix, 0.0F, 2.2F, 0.0F, domeR * 0.88F, 168, 72, 255, innerA);
                }
            }

            poseStack.popPose();
        }
        if (renderedBody) {
            bufferSource.endBatch(RenderType.debugQuads());
        }

        // =========================================================================
        // PASS 2: Containment Circle, Triad Web, Corona, Gyro Rings, Storm Bolts & Detonation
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
            float pulse = AequitasSpectacleMath.pulseIntensity(elapsed, s.castTicks, s.attackTicks);

            if (elapsed < s.castTicks) {
                renderContainmentCircle(glowConsumer, matrix, elapsed, s.castTicks);
            } else {
                float attackAge = elapsed - s.castTicks;
                float env = attackEnvelope(attackAge, s.attackTicks);
                float singR = AequitasSpectacleMath.singularityRadius(elapsed, s.castTicks, s.attackTicks);

                if (singR > 0.02F) {
                    // Blazing corona around the event horizon (intensifies as it pinches!)
                    float implosionBoost = attackAge >= AequitasSpectacleMath.IMPLOSION_START_TICK
                            ? 1.0F + ((attackAge - AequitasSpectacleMath.IMPLOSION_START_TICK) / 5.0F) * 0.9F
                            : 1.0F;
                    int coronaA = Mth.clamp((int) (env * (155.0F + pulse * 80.0F) * implosionBoost), 0, 250);
                    renderSphere(glowConsumer, matrix, 0.0F, AequitasSpectacleMath.SINGULARITY_Y, 0.0F,
                            singR * 1.18F, 178, 92, 255, coronaA);
                    renderSphere(glowConsumer, matrix, 0.0F, AequitasSpectacleMath.SINGULARITY_Y, 0.0F,
                            singR * 1.32F, 56, 182, 255, (int) (coronaA * 0.55F));

                    // Triad lightning tether web linking the 3 circling Ember sprites + singularity!
                    renderTriadLightningWeb(glowConsumer, matrix, attackAge, env, pulse, s.seed);

                    // 2 Relativistic gyro containment rings
                    renderGyroRings(poseStack, glowConsumer, attackAge, env, pulse, singR);
                }

                // Overhead jagged antimatter storm bolts
                renderAntimatterStormBolts(glowConsumer, matrix, attackAge, env, s.seed);

                // Expanding annihilation ground Mach ring & sky spire after detonation
                if (attackAge >= AequitasSpectacleMath.DETONATION_TICK) {
                    renderAnnihilationBlastRingsAndSpire(glowConsumer, matrix, attackAge, s.attackTicks);
                } else {
                    // Subtle perimeter boundary ring during storm
                    emitRing(glowConsumer, matrix, 12.0F, 0.16F + pulse * 0.18F, 0.12F, 48,
                            110, 88, 255, Mth.clamp((int) (env * (95.0F + pulse * 85.0F)), 0, 210));
                }
            }

            poseStack.popPose();
        }
        if (renderedGlow) {
            bufferSource.endBatch(RenderType.lightning());
        }

        // =========================================================================
        // PASS 3: Manifest & Annihilation Gamma-Burst Rays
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
            if (attackAge <= 14.0F) {
                rayIntensity = (float) Math.sin((attackAge / 14.0F) * Math.PI) * 0.72F;
            } else if (attackAge >= 74.0F && attackAge <= 96.0F) {
                rayIntensity = (float) Math.sin(((attackAge - 74.0F) / 22.0F) * Math.PI);
            }
            if (rayIntensity <= 0.02F) {
                continue;
            }
            if (!renderedRays) {
                rayConsumer = bufferSource.getBuffer(RenderType.dragonRays());
                renderedRays = true;
            }

            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x,
                    s.center.y - camPos.y + AequitasSpectacleMath.SINGULARITY_Y,
                    s.center.z - camPos.z);
            renderGammaRays(poseStack, rayConsumer, 24.0F + rayIntensity * 22.0F, rayIntensity, attackAge, s.seed);
            poseStack.popPose();
        }
        if (renderedRays) {
            bufferSource.endBatch(RenderType.dragonRays());
        }
    }

    private static float attackEnvelope(float attackAge, int attackTicks) {
        float fadeIn = attackAge < 5.0F ? Mth.clamp(attackAge / 5.0F, 0.0F, 1.0F) : 1.0F;
        float rem = attackTicks - attackAge;
        float fadeOut = rem < 12.0F ? Mth.clamp(rem / 12.0F, 0.0F, 1.0F) : 1.0F;
        return fadeIn * fadeOut;
    }

    private static void renderSphere(
            VertexConsumer consumer, Matrix4f matrix,
            float cx, float cy, float cz, float radius,
            int r, int g, int b, int a
    ) {
        if (a <= 3 || radius <= 0.01F) {
            return;
        }
        for (int ri = 0; ri < SPHERE_RINGS; ri++) {
            for (int si = 0; si < SPHERE_SECTORS; si++) {
                Vector3f v00 = UNIT_SPHERE[ri][si];
                Vector3f v10 = UNIT_SPHERE[ri + 1][si];
                Vector3f v11 = UNIT_SPHERE[ri + 1][si + 1];
                Vector3f v01 = UNIT_SPHERE[ri][si + 1];

                consumer.addVertex(matrix, cx + v00.x * radius, cy + v00.y * radius, cz + v00.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v10.x * radius, cy + v10.y * radius, cz + v10.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v11.x * radius, cy + v11.y * radius, cz + v11.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v01.x * radius, cy + v01.y * radius, cz + v01.z * radius).setColor(r, g, b, a);

                consumer.addVertex(matrix, cx + v01.x * radius, cy + v01.y * radius, cz + v01.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v11.x * radius, cy + v11.y * radius, cz + v11.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v10.x * radius, cy + v10.y * radius, cz + v10.z * radius).setColor(r, g, b, a);
                consumer.addVertex(matrix, cx + v00.x * radius, cy + v00.y * radius, cz + v00.z * radius).setColor(r, g, b, a);
            }
        }
    }

    private static void renderAccretionDisc(
            VertexConsumer consumer, Matrix4f matrix,
            float cy, float innerR, float outerR, float attackAge
    ) {
        int segs = 36;
        float spin = attackAge * 0.24F;
        for (int i = 0; i < segs; i++) {
            double a0 = spin + (i / (double) segs) * Math.PI * 2.0D;
            double a1 = spin + ((i + 1) / (double) segs) * Math.PI * 2.0D;
            float w0 = (float) Math.sin(a0 * 3.0D + attackAge * 0.4D) * 0.14F;
            float w1 = (float) Math.sin(a1 * 3.0D + attackAge * 0.4D) * 0.14F;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            consumer.addVertex(matrix, c0 * innerR, cy + w0, s0 * innerR).setColor(156, 62, 255, 200);
            consumer.addVertex(matrix, c0 * outerR, cy + w0 * 1.4F, s0 * outerR).setColor(18, 6, 48, 0);
            consumer.addVertex(matrix, c1 * outerR, cy + w1 * 1.4F, s1 * outerR).setColor(18, 6, 48, 0);
            consumer.addVertex(matrix, c1 * innerR, cy + w1, s1 * innerR).setColor(156, 62, 255, 200);

            consumer.addVertex(matrix, c1 * innerR, cy + w1, s1 * innerR).setColor(156, 62, 255, 200);
            consumer.addVertex(matrix, c1 * outerR, cy + w1 * 1.4F, s1 * outerR).setColor(18, 6, 48, 0);
            consumer.addVertex(matrix, c0 * outerR, cy + w0 * 1.4F, s0 * outerR).setColor(18, 6, 48, 0);
            consumer.addVertex(matrix, c0 * innerR, cy + w0, s0 * innerR).setColor(156, 62, 255, 200);
        }
    }

    private static void renderContainmentCircle(
            VertexConsumer consumer, Matrix4f matrix, float elapsed, int castTicks
    ) {
        float progress = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
        float r = 2.0F + 10.0F * (1.0F - (1.0F - progress) * (1.0F - progress));
        int a = Mth.clamp((int) (progress * 230.0F), 0, 240);
        emitRing(consumer, matrix, r, 0.28F, 0.14F, 48, 56, 182, 255, a);
        emitRing(consumer, matrix, r * 0.68F, 0.20F, 0.18F, 36, 176, 77, 255, (int) (a * 0.9F));

        // 3 converging containment filaments feeding the swelling singularity
        float spin = elapsed * 0.16F;
        for (int i = 0; i < 3; i++) {
            double ang = spin + i * (Math.PI * 2.0D / 3.0D);
            float gx = (float) Math.cos(ang) * r;
            float gz = (float) Math.sin(ang) * r;
            emitBeamSegment(consumer, matrix, gx, 0.2F, gz, 0.0F, AequitasSpectacleMath.SINGULARITY_Y, 0.0F,
                    0.16F, 165, 92, 255, a);
        }
    }

    private static void renderTriadLightningWeb(
            VertexConsumer consumer, Matrix4f matrix,
            float attackAge, float env, float pulse, long seed
    ) {
        float[][] pts = new float[3][3];
        for (int i = 0; i < 3; i++) {
            pts[i] = AequitasSpectacleMath.triadOffset(attackAge, i, 3);
        }
        int a = Mth.clamp((int) (env * (185.0F + pulse * 65.0F)), 0, 250);
        RandomSource rng = RandomSource.create(seed ^ ((int) (attackAge * 1.5F) * 0x9E3779B9L));

        // Connect the 3 circling sprites in a glowing ultraviolet triangle + feed central singularity
        for (int i = 0; i < 3; i++) {
            float[] p0 = pts[i];
            float[] p1 = pts[(i + 1) % 3];
            emitJaggedArc(consumer, matrix, p0[0], p0[1], p0[2], p1[0], p1[1], p1[2],
                    5, 0.52F, 0.17F, 178, 82, 255, a, rng);
            emitJaggedArc(consumer, matrix, p0[0], p0[1], p0[2],
                    0.0F, AequitasSpectacleMath.SINGULARITY_Y, 0.0F,
                    4, 0.42F, 0.19F, 56, 198, 255, a, rng);
        }
    }

    private static void renderGyroRings(
            PoseStack poseStack, VertexConsumer consumer,
            float attackAge, float env, float pulse, float singR
    ) {
        int a = Mth.clamp((int) (env * (175.0F + pulse * 70.0F)), 0, 245);
        float[] radii = {Math.max(2.6F, singR * 1.9F), Math.max(3.6F, singR * 2.55F)};
        int[][] colors = {{56, 182, 255}, {176, 77, 255}};
        float[] speeds = {0.19F, -0.14F};

        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0F, AequitasSpectacleMath.SINGULARITY_Y, 0.0F);
            Quaternionf q = new Quaternionf().rotationXYZ(
                    i == 0 ? 0.55F : -0.62F,
                    attackAge * speeds[i],
                    i == 0 ? 0.25F : 0.45F
            );
            poseStack.mulPose(q);
            emitRing(consumer, poseStack.last().pose(), radii[i], 0.18F + pulse * 0.10F, 0.0F,
                    36, colors[i][0], colors[i][1], colors[i][2], a);
            poseStack.popPose();
        }
    }

    private static void renderAntimatterStormBolts(
            VertexConsumer consumer, Matrix4f matrix,
            float attackAge, float env, long seed
    ) {
        int slot = (int) (attackAge / 6.0F);
        float local = attackAge % 6.0F;
        boolean pulseBarrage = (attackAge % 20.0F) < 7.0F;
        int boltCount = pulseBarrage ? 6 : 3;
        float alphaScale = pulseBarrage ? (1.0F - (attackAge % 20.0F) / 7.0F) : (1.0F - local / 6.0F);
        int a = Mth.clamp((int) (alphaScale * env * 245.0F), 0, 255);
        if (a <= 10) {
            return;
        }
        RandomSource rng = RandomSource.create(seed ^ (slot * 0x51A7F00DL) ^ (pulseBarrage ? 777L : 11L));
        for (int b = 0; b < boltCount; b++) {
            float angle = rng.nextFloat() * (float) (Math.PI * 2.0D);
            float dist = 1.8F + rng.nextFloat() * 10.2F;
            float gx = (float) Math.cos(angle) * dist;
            float gz = (float) Math.sin(angle) * dist;
            float topY = 22.0F + rng.nextFloat() * 6.0F;
            boolean cyan = (b & 1) == 0;
            emitJaggedArc(consumer, matrix, gx * 0.78F, topY, gz * 0.78F, gx, 0.1F, gz,
                    7, 0.95F, 0.22F, cyan ? 56 : 178, cyan ? 198 : 82, 255, a, rng);
        }
    }

    private static void renderAnnihilationBlastRingsAndSpire(
            VertexConsumer consumer, Matrix4f matrix, float attackAge, int attackTicks
    ) {
        float dt = attackAge - AequitasSpectacleMath.DETONATION_TICK;
        float span = Math.max(1.0F, attackTicks - AequitasSpectacleMath.DETONATION_TICK);
        float u = Mth.clamp(dt / span, 0.0F, 1.0F);
        int a = Mth.clamp((int) ((1.0F - u) * 245.0F), 0, 255);
        if (a <= 4) {
            return;
        }
        float machR = 2.0F + u * 16.5F;
        emitRing(consumer, matrix, machR, 0.75F + (1.0F - u) * 0.85F, 0.22F, 56, 235, 224, 255, a);
        emitRing(consumer, matrix, machR * 0.86F, 0.48F, 0.28F, 48, 168, 72, 255, (int) (a * 0.85F));

        // Vertical antimatter annihilation discharge spire
        float hw = Math.max(0.25F, (1.0F - u) * 2.8F);
        emitVerticalPrism(consumer, matrix, 0.0F, 0.0F, hw, 0.0F, 95.0F, 168, 72, 255, (int) (a * 0.65F));
        emitVerticalPrism(consumer, matrix, 0.0F, 0.0F, hw * 0.52F, 0.0F, 95.0F, 240, 236, 255, a);
    }

    private static void renderGammaRays(
            PoseStack poseStack, VertexConsumer consumer,
            float rayLength, float intensity, float attackAge, long seed
    ) {
        int a = Mth.clamp((int) (intensity * 225.0F), 0, 255);
        if (a <= 4) {
            return;
        }
        poseStack.pushPose();
        RandomSource rng = RandomSource.create(seed ^ 0xAE017A5L);
        Quaternionf rot = new Quaternionf();
        for (int i = 0; i < 20; i++) {
            rot.rotationXYZ(rng.nextFloat() * 6.28318F, rng.nextFloat() * 6.28318F + attackAge * 0.02F, rng.nextFloat() * 6.28318F);
            poseStack.mulPose(rot);
            Matrix4f m = poseStack.last().pose();
            float len = rayLength * (0.72F + rng.nextFloat() * 0.55F);
            float w = 1.8F + rng.nextFloat() * 2.6F;
            boolean cyan = (i & 1) == 0;
            int tr = cyan ? 56 : 178;
            int tg = cyan ? 198 : 72;
            int tb = 255;

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(242, 236, 255, a);
            consumer.addVertex(m, -w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, w, len, w).setColor(tr, tg, tb, 0);

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(242, 236, 255, a);
            consumer.addVertex(m, w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, -w, len, w).setColor(tr, tg, tb, 0);
        }
        poseStack.popPose();
    }

    private static void emitJaggedArc(
            VertexConsumer consumer, Matrix4f matrix,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            int segs, float jitter, float halfWidth,
            int r, int g, int b, int a, RandomSource rng
    ) {
        float px = x0, py = y0, pz = z0;
        for (int i = 1; i <= segs; i++) {
            float f = i / (float) segs;
            float nx = Mth.lerp(f, x0, x1) + (i == segs ? 0.0F : (rng.nextFloat() - 0.5F) * 2.0F * jitter);
            float ny = Mth.lerp(f, y0, y1) + (i == segs ? 0.0F : (rng.nextFloat() - 0.5F) * jitter);
            float nz = Mth.lerp(f, z0, z1) + (i == segs ? 0.0F : (rng.nextFloat() - 0.5F) * 2.0F * jitter);
            emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz, halfWidth, r, g, b, a);
            emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz, halfWidth * 0.45F, 244, 240, 255, a);
            px = nx; py = ny; pz = nz;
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

    private static void emitVerticalPrism(
            VertexConsumer consumer, Matrix4f matrix,
            float cx, float cz, float hw, float y0, float y1,
            int r, int g, int b, int a
    ) {
        consumer.addVertex(matrix, cx - hw, y0, cz - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx + hw, y0, cz - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx + hw, y1, cz - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx - hw, y1, cz - hw).setColor(r, g, b, a);

        consumer.addVertex(matrix, cx + hw, y0, cz - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx + hw, y0, cz + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx + hw, y1, cz + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx + hw, y1, cz - hw).setColor(r, g, b, a);

        consumer.addVertex(matrix, cx + hw, y0, cz + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx - hw, y0, cz + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx - hw, y1, cz + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx + hw, y1, cz + hw).setColor(r, g, b, a);

        consumer.addVertex(matrix, cx - hw, y0, cz + hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx - hw, y0, cz - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx - hw, y1, cz - hw).setColor(r, g, b, a);
        consumer.addVertex(matrix, cx - hw, y1, cz + hw).setColor(r, g, b, a);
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

    private record ActiveSpectacle(Vec3 center, long startTick, int castTicks, int attackTicks, long seed) {
        int totalTicks() {
            return castTicks + attackTicks;
        }
    }
}
