package com.fende.obesecat.client;

import com.fende.obesecat.world.ParadoxSpectacleMath;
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
 * Client-side 3D spectacle renderer for the Paradox (Dorito) magicite summon.
 * Combines ITS Glitch Lab op-art zebra moiré fields, chromatic sky-rift beams,
 * counter-rotating Zodiac orbital data-rings, shattered reality monoliths,
 * RGB lightning bolts, and climax shatter rays.
 */
public final class ParadoxWorldRenderer {
    private static final int DOME_RINGS = 14;
    private static final int DOME_SECTORS = 36;
    private static final Vector3f[][] UNIT_DOME = buildUnitDome(DOME_RINGS, DOME_SECTORS);
    private static final List<ActiveSpectacle> ACTIVE = new ArrayList<>();

    private ParadoxWorldRenderer() {
    }

    public static void spawn(BlockPos origin, int castTicks, int attackTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        long startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        long seed = origin.asLong() ^ (startTick * 0x9E3779B97F4A7C15L);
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
            return elapsed < -2.0F || elapsed >= s.totalTicks;
        });
        if (ACTIVE.isEmpty()) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();

        // =========================================================================
        // PASS 1: Op-Art Zebra Moiré Shockwave Dome & Fractured Reality Shards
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

            float spike = ParadoxSpectacleMath.glitchSpike(elapsed, s.castTicks, s.attackTicks);
            float env = attackEnvelope(attackAge, s.attackTicks);

            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y, s.center.z - camPos.z);
            Matrix4f matrix = poseStack.last().pose();

            renderZebraMoireDome(bodyConsumer, matrix, attackAge, env, spike);
            renderRealityShards(bodyConsumer, matrix, attackAge, env, spike, s);

            poseStack.popPose();
        }
        if (renderedBody) {
            bufferSource.endBatch(RenderType.debugQuads());
        }

        // =========================================================================
        // PASS 2: Summoning Circle, Chromatic Rift Pillar, Orbital Rings & RGB Arcs
        // =========================================================================
        boolean renderedGlow = false;
        VertexConsumer glowConsumer = null;

        for (ActiveSpectacle s : ACTIVE) {
            float elapsed = (float) (gameTime - s.startTick) + partialTick;
            if (elapsed < 0.0F || elapsed >= s.totalTicks) {
                continue;
            }
            if (!renderedGlow) {
                glowConsumer = bufferSource.getBuffer(RenderType.lightning());
                renderedGlow = true;
            }

            float spike = ParadoxSpectacleMath.glitchSpike(elapsed, s.castTicks, s.attackTicks);

            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y, s.center.z - camPos.z);
            Matrix4f matrix = poseStack.last().pose();

            if (elapsed < s.castTicks) {
                renderSummoningCircle(glowConsumer, matrix, elapsed, s.castTicks, spike);
                renderLockOnBeam(glowConsumer, matrix, elapsed, s.castTicks);
            } else {
                float attackAge = elapsed - s.castTicks;
                float env = attackEnvelope(attackAge, s.attackTicks);

                renderChromaticRiftPillar(glowConsumer, matrix, attackAge, env, spike, s.seed);
                renderOrbitalDataRings(poseStack, glowConsumer, attackAge, env, spike);
                renderGroundPulseRings(glowConsumer, matrix, attackAge, env, spike);
                renderChromaticLightningBolts(glowConsumer, matrix, attackAge, env, s.seed);
            }

            poseStack.popPose();
        }
        if (renderedGlow) {
            bufferSource.endBatch(RenderType.lightning());
        }

        // =========================================================================
        // PASS 3: Manifest & Climax Reality-Shatter God-Rays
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
                rayIntensity = (float) Math.sin((attackAge / 16.0F) * Math.PI);
            } else if (attackAge >= 76.0F && attackAge <= 94.0F) {
                rayIntensity = (float) Math.sin(((attackAge - 76.0F) / 18.0F) * Math.PI);
            }
            if (rayIntensity <= 0.02F) {
                continue;
            }

            if (!renderedRays) {
                rayConsumer = bufferSource.getBuffer(RenderType.dragonRays());
                renderedRays = true;
            }

            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y + 5.5D, s.center.z - camPos.z);
            renderShatterRays(poseStack, rayConsumer, 26.0F + rayIntensity * 14.0F, rayIntensity, attackAge, s.seed);
            poseStack.popPose();
        }
        if (renderedRays) {
            bufferSource.endBatch(RenderType.dragonRays());
        }
    }

    private static float attackEnvelope(float attackAge, int attackTicks) {
        float fadeIn = attackAge < 6.0F ? Mth.clamp(attackAge / 6.0F, 0.0F, 1.0F) : 1.0F;
        float rem = attackTicks - attackAge;
        float fadeOut = rem < 14.0F ? Mth.clamp(rem / 14.0F, 0.0F, 1.0F) : 1.0F;
        return fadeIn * fadeOut;
    }

    private static Vector3f[][] buildUnitDome(int rings, int sectors) {
        Vector3f[][] verts = new Vector3f[rings + 1][sectors + 1];
        double maxPhi = Math.PI * 0.5D + 0.04D;
        for (int r = 0; r <= rings; r++) {
            double phi = (r / (double) rings) * maxPhi;
            float sp = (float) Math.sin(phi);
            float cp = (float) Math.cos(phi);
            for (int s = 0; s <= sectors; s++) {
                double theta = (s / (double) sectors) * Math.PI * 2.0D;
                verts[r][s] = new Vector3f(
                        sp * (float) Math.cos(theta),
                        cp * 0.84F,
                        sp * (float) Math.sin(theta)
                );
            }
        }
        return verts;
    }

    private static void renderZebraMoireDome(
            VertexConsumer consumer,
            Matrix4f matrix,
            float attackAge,
            float env,
            float spike
    ) {
        float grow = 1.0F - (float) Math.exp(-attackAge / 9.0F);
        float radius = 2.5F + grow * 10.5F + spike * 0.9F;
        int alpha = Mth.clamp((int) (env * (56.0F + spike * 62.0F)), 0, 140);
        if (alpha <= 4) {
            return;
        }

        for (int r = 0; r < DOME_RINGS; r++) {
            float band = (float) Math.sin(r * 1.45F - attackAge * 0.34F);
            boolean highBand = band > 0.15F;
            for (int s = 0; s < DOME_SECTORS; s++) {
                float moire = (float) Math.sin(s * 0.85F + attackAge * 0.22F + r * 0.65F);
                int cr, cg, cb, ca;
                if (highBand && moire > 0.0F) {
                    cr = 0; cg = 245; cb = 255; ca = alpha;
                } else if (highBand) {
                    cr = 255; cg = 43; cb = 214; ca = alpha;
                } else if (moire > 0.45F) {
                    cr = 57; cg = 255; cb = 136; ca = (int) (alpha * 0.65F);
                } else {
                    cr = 8; cg = 4; cb = 20; ca = (int) (alpha * 0.72F);
                }

                Vector3f v00 = UNIT_DOME[r][s];
                Vector3f v10 = UNIT_DOME[r + 1][s];
                Vector3f v11 = UNIT_DOME[r + 1][s + 1];
                Vector3f v01 = UNIT_DOME[r][s + 1];

                consumer.addVertex(matrix, v00.x * radius, v00.y * radius, v00.z * radius).setColor(cr, cg, cb, ca);
                consumer.addVertex(matrix, v10.x * radius, v10.y * radius, v10.z * radius).setColor(cr, cg, cb, ca);
                consumer.addVertex(matrix, v11.x * radius, v11.y * radius, v11.z * radius).setColor(cr, cg, cb, ca);
                consumer.addVertex(matrix, v01.x * radius, v01.y * radius, v01.z * radius).setColor(cr, cg, cb, ca);

                consumer.addVertex(matrix, v01.x * radius, v01.y * radius, v01.z * radius).setColor(cr, cg, cb, ca);
                consumer.addVertex(matrix, v11.x * radius, v11.y * radius, v11.z * radius).setColor(cr, cg, cb, ca);
                consumer.addVertex(matrix, v10.x * radius, v10.y * radius, v10.z * radius).setColor(cr, cg, cb, ca);
                consumer.addVertex(matrix, v00.x * radius, v00.y * radius, v00.z * radius).setColor(cr, cg, cb, ca);
            }
        }
    }

    private static void renderRealityShards(
            VertexConsumer consumer,
            Matrix4f matrix,
            float attackAge,
            float env,
            float spike,
            ActiveSpectacle s
    ) {
        int a = Mth.clamp((int) (env * 225.0F), 0, 235);
        if (a <= 6) {
            return;
        }
        for (RealityShard sh : s.shards) {
            float y = ((sh.phase + attackAge * sh.riseSpeed) % 1.0F) * 22.0F - 1.0F;
            float angle = sh.angle + attackAge * sh.orbitSpeed;
            float r = sh.radius + (spike > 0.65F ? (float) Math.sin(attackAge * 2.1F + sh.phase * 12.0F) * 1.1F : 0.0F);
            float cx = (float) Math.cos(angle) * r;
            float cz = (float) Math.sin(angle) * r;

            float yaw = attackAge * sh.spinSpeed + sh.phase * 6.28F;
            float dx = (float) Math.cos(yaw) * sh.width;
            float dz = (float) Math.sin(yaw) * sh.width;
            float hh = sh.height * (0.8F + spike * 0.45F);

            int cr = sh.colorIdx == 0 ? 14 : (sh.colorIdx == 1 ? 255 : 0);
            int cg = sh.colorIdx == 0 ? 8 : (sh.colorIdx == 1 ? 28 : 245);
            int cb = sh.colorIdx == 0 ? 32 : (sh.colorIdx == 1 ? 200 : 255);

            // Double-sided tumbling glitch monolith shard
            consumer.addVertex(matrix, cx - dx, y - hh, cz - dz).setColor(cr, cg, cb, a);
            consumer.addVertex(matrix, cx + dx, y - hh * 0.6F, cz + dz).setColor(cr, cg, cb, a);
            consumer.addVertex(matrix, cx + dx * 0.7F, y + hh, cz + dz * 0.7F).setColor(cr, cg, cb, (int) (a * 0.55F));
            consumer.addVertex(matrix, cx - dx * 0.5F, y + hh * 0.85F, cz - dz * 0.5F).setColor(cr, cg, cb, (int) (a * 0.55F));

            consumer.addVertex(matrix, cx - dx * 0.5F, y + hh * 0.85F, cz - dz * 0.5F).setColor(cr, cg, cb, (int) (a * 0.55F));
            consumer.addVertex(matrix, cx + dx * 0.7F, y + hh, cz + dz * 0.7F).setColor(cr, cg, cb, (int) (a * 0.55F));
            consumer.addVertex(matrix, cx + dx, y - hh * 0.6F, cz + dz).setColor(cr, cg, cb, a);
            consumer.addVertex(matrix, cx - dx, y - hh, cz - dz).setColor(cr, cg, cb, a);
        }
    }

    private static void renderSummoningCircle(
            VertexConsumer consumer,
            Matrix4f matrix,
            float elapsed,
            int castTicks,
            float spike
    ) {
        float progress = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
        float radius = 2.0F + 10.0F * (1.0F - (1.0F - progress) * (1.0F - progress));
        int alpha = Mth.clamp((int) (progress * 235.0F), 0, 245);
        float y = 0.14F;

        emitRing(consumer, matrix, radius, 0.34F + spike * 0.25F, y, 48, 0, 245, 255, alpha);
        emitRing(consumer, matrix, radius * 0.78F, 0.20F, y + 0.03F, 40, 255, 43, 214, (int) (alpha * 0.9F));
        emitRing(consumer, matrix, radius * 0.42F, 0.16F, y + 0.06F, 28, 57, 255, 136, (int) (alpha * 0.95F));

        // Counter-rotating inscribed FF-style hexagram triangles
        float rotA = elapsed * 0.14F;
        float rotB = -elapsed * 0.19F + 1.0472F;
        emitPolygonEdges(consumer, matrix, radius * 0.76F, y + 0.08F, 3, rotA, 0.24F, 0, 245, 255, alpha);
        emitPolygonEdges(consumer, matrix, radius * 0.76F, y + 0.10F, 3, rotB, 0.24F, 255, 43, 214, alpha);
        emitPolygonEdges(consumer, matrix, radius * 0.98F, y + 0.05F, 6, elapsed * 0.08F, 0.16F, 255, 242, 0, (int) (alpha * 0.75F));
    }

    private static void renderLockOnBeam(VertexConsumer consumer, Matrix4f matrix, float elapsed, int castTicks) {
        float progress = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
        float halfW = 0.18F + progress * 0.48F;
        int alpha = Mth.clamp((int) (progress * 175.0F), 0, 190);
        emitVerticalPrism(consumer, matrix, 0.0F, 0.0F, halfW, 0.0F, 85.0F, 0, 245, 255, alpha);
    }

    private static void renderChromaticRiftPillar(
            VertexConsumer consumer,
            Matrix4f matrix,
            float attackAge,
            float env,
            float spike,
            long seed
    ) {
        int baseAlpha = Mth.clamp((int) (env * (155.0F + spike * 85.0F)), 0, 240);
        if (baseAlpha <= 6) {
            return;
        }
        int slices = 14;
        float totalH = 105.0F;
        float sliceH = totalH / slices;
        float coreW = 0.95F + spike * 0.65F;

        for (int i = 0; i < slices; i++) {
            float y0 = i * sliceH;
            float y1 = y0 + sliceH;
            float shearSeed = ParadoxSpectacleMath.hash01((int) (seed ^ (i * 197 + ((int) attackAge / 2) * 31337)));
            float tear = shearSeed > 0.72F ? (shearSeed - 0.86F) * 14.0F * (0.4F + spike) : 0.0F;
            float driftX = (float) Math.sin(attackAge * 0.45F + i * 0.8F) * 0.35F + tear;
            float driftZ = (float) Math.cos(attackAge * 0.37F + i * 1.1F) * 0.35F - tear * 0.45F;

            float chromaOffset = 0.48F + spike * 1.15F;
            int chanAlpha = (int) (baseAlpha * 0.62F);

            // 3 offset RGB channels + white-hot core
            emitVerticalPrism(consumer, matrix, driftX - chromaOffset, driftZ, coreW * 1.05F, y0, y1, 0, 245, 255, chanAlpha);
            emitVerticalPrism(consumer, matrix, driftX + chromaOffset, driftZ, coreW * 1.05F, y0, y1, 255, 0, 85, chanAlpha);
            emitVerticalPrism(consumer, matrix, driftX, driftZ + chromaOffset * 0.85F, coreW * 0.92F, y0, y1, 57, 255, 136, (int) (chanAlpha * 0.8F));
            emitVerticalPrism(consumer, matrix, driftX, driftZ, coreW * 0.58F, y0, y1, 245, 252, 255, baseAlpha);
        }
    }

    private static void renderOrbitalDataRings(
            PoseStack poseStack,
            VertexConsumer consumer,
            float attackAge,
            float env,
            float spike
    ) {
        int a = Mth.clamp((int) (env * (185.0F + spike * 65.0F)), 0, 245);
        if (a <= 6) {
            return;
        }
        float[] radii = {5.5F, 7.2F, 9.0F};
        float[] tiltX = {0.42F, -0.58F, 0.25F};
        float[] tiltZ = {0.28F, 0.46F, -0.52F};
        float[] spin = {0.14F, -0.11F, 0.085F};
        int[][] cols = {
                {0, 245, 255},
                {255, 43, 214},
                {57, 255, 136}
        };

        for (int i = 0; i < 3; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 5.5F, 0.0F);
            Quaternionf q = new Quaternionf().rotationXYZ(
                    tiltX[i] + (float) Math.sin(attackAge * 0.05F + i) * 0.16F,
                    attackAge * spin[i],
                    tiltZ[i]
            );
            poseStack.mulPose(q);
            Matrix4f rm = poseStack.last().pose();
            emitSegmentedRing(consumer, rm, radii[i], 0.26F + spike * 0.14F, 0.0F, 36, i == 1 ? 2 : 1,
                    cols[i][0], cols[i][1], cols[i][2], a);
            poseStack.popPose();
        }
    }

    private static void renderGroundPulseRings(
            VertexConsumer consumer,
            Matrix4f matrix,
            float attackAge,
            float env,
            float spike
    ) {
        float phase = attackAge % 20.0F;
        float frac = phase / 20.0F;
        float r = 1.5F + frac * 13.5F;
        int alpha = Mth.clamp((int) ((1.0F - frac) * env * 240.0F), 0, 245);
        if (alpha > 6) {
            emitRing(consumer, matrix, r, 0.45F + spike * 0.35F, 0.12F, 48, 0, 245, 255, alpha);
            emitRing(consumer, matrix, r * 0.92F, 0.28F, 0.16F, 48, 255, 43, 214, (int) (alpha * 0.85F));
        }
        // Constant subtle boundary telemetry ring
        emitRing(consumer, matrix, 12.0F, 0.16F, 0.10F, 52, 57, 255, 136, Mth.clamp((int) (env * 120.0F), 0, 140));
    }

    private static void renderChromaticLightningBolts(
            VertexConsumer consumer,
            Matrix4f matrix,
            float attackAge,
            float env,
            long seed
    ) {
        float beatAge = attackAge % 20.0F;
        if (beatAge > 8.0F) {
            return;
        }
        float boltAlphaF = (1.0F - beatAge / 8.0F) * env;
        int a = Mth.clamp((int) (boltAlphaF * 245.0F), 0, 255);
        if (a <= 8) {
            return;
        }
        int pulseIndex = (int) (attackAge / 20.0F);
        RandomSource rng = RandomSource.create(seed ^ (pulseIndex * 0x51A7F00DL) ^ ((int) beatAge / 2));

        int boltCount = 5;
        for (int b = 0; b < boltCount; b++) {
            float angle = rng.nextFloat() * (float) (Math.PI * 2.0D);
            float dist = 5.8F + rng.nextFloat() * 6.2F;
            float endX = (float) Math.cos(angle) * dist;
            float endZ = (float) Math.sin(angle) * dist;
            float startY = 18.0F + rng.nextFloat() * 6.0F;

            int segs = 7;
            float px = endX * 0.22F;
            float py = startY;
            float pz = endZ * 0.22F;

            int[] col = (b % 3 == 0) ? new int[]{0, 245, 255}
                    : (b % 3 == 1) ? new int[]{255, 43, 214}
                    : new int[]{57, 255, 136};

            for (int s = 1; s <= segs; s++) {
                float f = s / (float) segs;
                float nx = Mth.lerp(f, endX * 0.22F, endX) + (s == segs ? 0.0F : (rng.nextFloat() - 0.5F) * 2.2F);
                float ny = Mth.lerp(f, startY, 0.1F);
                float nz = Mth.lerp(f, endZ * 0.22F, endZ) + (s == segs ? 0.0F : (rng.nextFloat() - 0.5F) * 2.2F);

                emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz, 0.24F, col[0], col[1], col[2], a);
                emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz, 0.10F, 245, 252, 255, a);
                px = nx; py = ny; pz = nz;
            }
        }
    }

    private static void renderShatterRays(
            PoseStack poseStack,
            VertexConsumer consumer,
            float rayLength,
            float intensity,
            float attackAge,
            long seed
    ) {
        int alpha = Mth.clamp((int) (intensity * 215.0F), 0, 255);
        if (alpha <= 4) {
            return;
        }
        poseStack.pushPose();
        RandomSource rng = RandomSource.create(seed ^ 0xD0B170L);
        Quaternionf rot = new Quaternionf();
        for (int i = 0; i < 20; i++) {
            rot.rotationXYZ(
                    rng.nextFloat() * 6.28318F,
                    rng.nextFloat() * 6.28318F + attackAge * 0.025F,
                    rng.nextFloat() * 6.28318F
            );
            poseStack.mulPose(rot);
            Matrix4f m = poseStack.last().pose();
            float len = rayLength * (0.72F + rng.nextFloat() * 0.55F);
            float w = 1.8F + rng.nextFloat() * 2.4F;
            boolean mag = (i & 1) == 0;
            int tr = mag ? 255 : 0;
            int tg = mag ? 43 : 245;
            int tb = mag ? 214 : 255;

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(245, 253, 255, alpha);
            consumer.addVertex(m, -w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, w, len, w).setColor(tr, tg, tb, 0);

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(245, 253, 255, alpha);
            consumer.addVertex(m, w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, -w, len, w).setColor(tr, tg, tb, 0);
        }
        poseStack.popPose();
    }

    private static void emitRing(
            VertexConsumer consumer, Matrix4f matrix,
            float radius, float halfWidth, float y, int segs,
            int r, int g, int b, int a
    ) {
        emitSegmentedRing(consumer, matrix, radius, halfWidth, y, segs, 0, r, g, b, a);
    }

    private static void emitSegmentedRing(
            VertexConsumer consumer, Matrix4f matrix,
            float radius, float halfWidth, float y, int segs, int gapEvery,
            int r, int g, int b, int a
    ) {
        float inner = Math.max(0.05F, radius - halfWidth);
        float outer = radius + halfWidth;
        for (int i = 0; i < segs; i++) {
            if (gapEvery > 0 && (i % (gapEvery + 2) == 0)) continue;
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

    private static void emitPolygonEdges(
            VertexConsumer consumer, Matrix4f matrix,
            float radius, float y, int sides, float rot, float halfWidth,
            int r, int g, int b, int a
    ) {
        for (int i = 0; i < sides; i++) {
            double a0 = rot + (i / (double) sides) * Math.PI * 2.0D;
            double a1 = rot + ((i + 1) / (double) sides) * Math.PI * 2.0D;
            emitBeamSegment(consumer, matrix,
                    (float) Math.cos(a0) * radius, y, (float) Math.sin(a0) * radius,
                    (float) Math.cos(a1) * radius, y, (float) Math.sin(a1) * radius,
                    halfWidth, r, g, b, a);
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

    private record RealityShard(
            float radius, float angle, float riseSpeed, float orbitSpeed,
            float spinSpeed, float width, float height, float phase, int colorIdx
    ) {}

    private static final class ActiveSpectacle {
        final Vec3 center;
        final long startTick;
        final int castTicks;
        final int attackTicks;
        final int totalTicks;
        final long seed;
        final RealityShard[] shards;

        ActiveSpectacle(Vec3 center, long startTick, int castTicks, int attackTicks, long seed) {
            this.center = center;
            this.startTick = startTick;
            this.castTicks = castTicks;
            this.attackTicks = attackTicks;
            this.totalTicks = castTicks + attackTicks;
            this.seed = seed;

            RandomSource rng = RandomSource.create(seed);
            this.shards = new RealityShard[24];
            for (int i = 0; i < shards.length; i++) {
                shards[i] = new RealityShard(
                        4.2F + rng.nextFloat() * 8.2F,
                        rng.nextFloat() * (float) (Math.PI * 2.0D),
                        0.022F + rng.nextFloat() * 0.036F,
                        (rng.nextFloat() - 0.5F) * 0.095F,
                        (rng.nextFloat() - 0.5F) * 0.24F,
                        0.32F + rng.nextFloat() * 0.62F,
                        0.85F + rng.nextFloat() * 1.9F,
                        rng.nextFloat(),
                        i % 3
                );
            }
        }
    }
}
