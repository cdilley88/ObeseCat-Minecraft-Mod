package com.fende.obesecat.client;

import com.fende.obesecat.world.PraxisSpectacleMath;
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

/**
 * Client-side 3D spectacle renderer for the Praxis (Domino) sub-zero blizzard summon:
 * frozen hexagonal ice sheet, 12 perimeter glacial crystal spires shattering into 48
 * flying shards, swirling snow-squall funnel walls, 6-pointed snowflake magicite sigil
 * & halo, polar aurora borealis curtain, helical gale ribbons, and diamond-dust rays.
 */
public final class PraxisWorldRenderer {
    private static final List<ActiveSpectacle> ACTIVE = new ArrayList<>();

    private PraxisWorldRenderer() {
    }

    public static void spawn(BlockPos origin, int castTicks, int attackTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        long startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        long seed = origin.asLong() ^ (startTick * 0x505241584953L);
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
        // PASS 1: Frozen Ice Sheet, Glacial Crystal Spires, Vortex Funnel & Shards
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

            renderFrozenIceSheet(bodyConsumer, matrix, attackAge, env);
            renderBlizzardFunnel(bodyConsumer, matrix, attackAge, env);

            float growth = PraxisSpectacleMath.spireGrowth(attackAge);
            if (growth > 0.01F) {
                renderGlacialSpires(bodyConsumer, matrix, growth, env, s.spires);
            } else if (attackAge >= PraxisSpectacleMath.SHATTER_TICK) {
                renderShatteredShards(bodyConsumer, matrix, attackAge, s.attackTicks, s.shards);
            }

            poseStack.popPose();
        }
        if (renderedBody) {
            bufferSource.endBatch(RenderType.debugQuads());
        }

        // =========================================================================
        // PASS 2: Snowflake Sigil, Polar Aurora Curtain, Crystal Halo, Gale Ribbons & Shockwave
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
                renderSnowflakeSigil(glowConsumer, matrix, elapsed, s.castTicks);
            } else {
                float attackAge = elapsed - s.castTicks;
                float env = attackEnvelope(attackAge, s.attackTicks);
                float py = PraxisSpectacleMath.praxisY(attackAge);

                renderAuroraCurtain(glowConsumer, matrix, attackAge, env);
                renderCrystalHalo(poseStack, glowConsumer, py, attackAge, env);
                renderGaleRibbons(glowConsumer, matrix, attackAge, env);

                if (attackAge >= PraxisSpectacleMath.SHATTER_TICK) {
                    renderShatterShockwaveRing(glowConsumer, matrix, attackAge, s.attackTicks);
                } else {
                    emitRing(glowConsumer, matrix, 12.0F, 0.22F, 0.14F, 48,
                            140, 228, 255, Mth.clamp((int) (env * 145.0F), 0, 180));
                }
            }

            poseStack.popPose();
        }
        if (renderedGlow) {
            bufferSource.endBatch(RenderType.lightning());
        }

        // =========================================================================
        // PASS 3: Prismatic Diamond-Dust God-Rays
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
                rayIntensity = (float) Math.sin((attackAge / 14.0F) * Math.PI) * 0.65F;
            } else if (attackAge >= 78.0F && attackAge <= 96.0F) {
                rayIntensity = (float) Math.sin(((attackAge - 78.0F) / 18.0F) * Math.PI);
            }
            if (rayIntensity <= 0.02F) {
                continue;
            }
            if (!renderedRays) {
                rayConsumer = bufferSource.getBuffer(RenderType.dragonRays());
                renderedRays = true;
            }

            float py = PraxisSpectacleMath.praxisY(attackAge);
            poseStack.pushPose();
            poseStack.translate(s.center.x - camPos.x, s.center.y - camPos.y + py, s.center.z - camPos.z);
            renderDiamondDustRays(poseStack, rayConsumer, 22.0F + rayIntensity * 18.0F, rayIntensity, attackAge, s.seed);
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

    private static void renderFrozenIceSheet(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        float grow = 1.0F - (float) Math.exp(-attackAge / 10.0F);
        float radius = 2.0F + grow * 10.2F;
        int alpha = Mth.clamp((int) (env * 120.0F), 0, 150);
        if (alpha <= 4) {
            return;
        }
        int sides = 6;
        float y = 0.06F;
        for (int i = 0; i < sides; i++) {
            double a0 = (i / (double) sides) * Math.PI * 2.0D;
            double a1 = ((i + 1) / (double) sides) * Math.PI * 2.0D;
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;

            consumer.addVertex(matrix, 0.0F, y, 0.0F).setColor(190, 240, 255, alpha);
            consumer.addVertex(matrix, x0, y, z0).setColor(74, 165, 255, (int) (alpha * 0.45F));
            consumer.addVertex(matrix, x1, y, z1).setColor(74, 165, 255, (int) (alpha * 0.45F));
            consumer.addVertex(matrix, 0.0F, y, 0.0F).setColor(190, 240, 255, alpha);
        }
    }

    private static void renderBlizzardFunnel(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        int baseA = Mth.clamp((int) (env * 42.0F), 0, 62);
        if (baseA <= 3) {
            return;
        }
        int segs = 28;
        float[] radii = {11.4F, 13.0F};
        float height = 17.0F;
        for (int layer = 0; layer < 2; layer++) {
            float spin = attackAge * (layer == 0 ? 0.14F : -0.095F);
            float rBot = radii[layer] * 0.85F;
            float rTop = radii[layer] * 1.12F;
            int cr = layer == 0 ? 195 : 130;
            int cg = layer == 0 ? 238 : 212;
            int cb = 255;
            for (int i = 0; i < segs; i++) {
                double a0 = spin + (i / (double) segs) * Math.PI * 2.0D;
                double a1 = spin + ((i + 1) / (double) segs) * Math.PI * 2.0D;
                float streak = (float) (0.45D + 0.55D * Math.sin(i * 1.7D + attackAge * 0.3D + layer * 2.0D));
                int a = Mth.clamp((int) (baseA * streak), 0, 70);
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

                consumer.addVertex(matrix, c0 * rBot, 0.0F, s0 * rBot).setColor(cr, cg, cb, a);
                consumer.addVertex(matrix, c1 * rBot, 0.0F, s1 * rBot).setColor(cr, cg, cb, a);
                consumer.addVertex(matrix, c1 * rTop, height, s1 * rTop).setColor(cr, cg, cb, 0);
                consumer.addVertex(matrix, c0 * rTop, height, s0 * rTop).setColor(cr, cg, cb, 0);

                consumer.addVertex(matrix, c0 * rTop, height, s0 * rTop).setColor(cr, cg, cb, 0);
                consumer.addVertex(matrix, c1 * rTop, height, s1 * rTop).setColor(cr, cg, cb, 0);
                consumer.addVertex(matrix, c1 * rBot, 0.0F, s1 * rBot).setColor(cr, cg, cb, a);
                consumer.addVertex(matrix, c0 * rBot, 0.0F, s0 * rBot).setColor(cr, cg, cb, a);
            }
        }
    }

    private static void renderGlacialSpires(
            VertexConsumer consumer, Matrix4f matrix, float growth, float env, IceSpire[] spires
    ) {
        int a = Mth.clamp((int) (env * 210.0F), 0, 225);
        if (a <= 5) {
            return;
        }
        for (IceSpire sp : spires) {
            float bx = (float) Math.cos(sp.angle) * sp.radius;
            float bz = (float) Math.sin(sp.angle) * sp.radius;
            float tipX = bx - (float) Math.cos(sp.angle) * sp.inwardTilt * growth;
            float tipZ = bz - (float) Math.sin(sp.angle) * sp.inwardTilt * growth;
            float tipY = sp.height * growth;
            float w = sp.baseWidth;

            // 4-sided faceted ice crystal pyramid
            float[][] ring = {
                    {bx - w, bz}, {bx, bz + w}, {bx + w, bz}, {bx, bz - w}
            };
            for (int f = 0; f < 4; f++) {
                float[] v0 = ring[f];
                float[] v1 = ring[(f + 1) % 4];
                boolean lit = (f & 1) == 0;
                int br = lit ? 112 : 68;
                int bg = lit ? 218 : 162;
                int bb = 255;

                consumer.addVertex(matrix, v0[0], 0.0F, v0[1]).setColor(br, bg, bb, a);
                consumer.addVertex(matrix, v1[0], 0.0F, v1[1]).setColor(br, bg, bb, a);
                consumer.addVertex(matrix, tipX, tipY, tipZ).setColor(236, 250, 255, a);
                consumer.addVertex(matrix, v0[0], 0.0F, v0[1]).setColor(br, bg, bb, a);

                consumer.addVertex(matrix, v0[0], 0.0F, v0[1]).setColor(br, bg, bb, a);
                consumer.addVertex(matrix, tipX, tipY, tipZ).setColor(236, 250, 255, a);
                consumer.addVertex(matrix, v1[0], 0.0F, v1[1]).setColor(br, bg, bb, a);
                consumer.addVertex(matrix, v0[0], 0.0F, v0[1]).setColor(br, bg, bb, a);
            }
        }
    }

    private static void renderShatteredShards(
            VertexConsumer consumer, Matrix4f matrix, float attackAge, int attackTicks, IceShard[] shards
    ) {
        float dt = attackAge - PraxisSpectacleMath.SHATTER_TICK;
        float span = Math.max(1.0F, attackTicks - PraxisSpectacleMath.SHATTER_TICK);
        float u = Mth.clamp(dt / span, 0.0F, 1.0F);
        int a = Mth.clamp((int) ((1.0F - u) * 235.0F), 0, 240);
        if (a <= 5) {
            return;
        }
        for (IceShard sh : shards) {
            float x = sh.startX + sh.vx * dt;
            float y = Math.max(0.15F, sh.startY + sh.vy * dt - 0.024F * dt * dt);
            float z = sh.startZ + sh.vz * dt;
            float yaw = sh.phase + dt * sh.spin;
            float dx = (float) Math.cos(yaw) * sh.size;
            float dz = (float) Math.sin(yaw) * sh.size;
            float dy = sh.size * 1.4F;

            consumer.addVertex(matrix, x - dx, y - dy, z - dz).setColor(150, 232, 255, a);
            consumer.addVertex(matrix, x + dx, y, z + dz).setColor(240, 252, 255, a);
            consumer.addVertex(matrix, x + dx * 0.5F, y + dy, z + dz * 0.5F).setColor(200, 245, 255, (int) (a * 0.7F));
            consumer.addVertex(matrix, x - dx * 0.6F, y + dy * 0.4F, z - dz * 0.6F).setColor(95, 195, 255, a);
        }
    }

    private static void renderSnowflakeSigil(VertexConsumer consumer, Matrix4f matrix, float elapsed, int castTicks) {
        float progress = Mth.clamp(elapsed / (float) Math.max(1, castTicks), 0.0F, 1.0F);
        float r = 2.0F + 10.0F * (1.0F - (1.0F - progress) * (1.0F - progress));
        int a = Mth.clamp((int) (progress * 235.0F), 0, 245);
        float y = 0.14F;

        emitRing(consumer, matrix, r, 0.28F, y, 6, 155, 236, 255, a);
        emitRing(consumer, matrix, r * 0.55F, 0.18F, y + 0.04F, 6, 85, 200, 255, (int) (a * 0.9F));

        // 6-pointed rotating crystalline snowflake arms
        float spin = elapsed * 0.11F;
        for (int i = 0; i < 6; i++) {
            double ang = spin + i * (Math.PI / 3.0D);
            float ex = (float) Math.cos(ang) * r;
            float ez = (float) Math.sin(ang) * r;
            emitBeamSegment(consumer, matrix, 0.0F, y + 0.03F, 0.0F, ex, y + 0.03F, ez, 0.18F, 215, 248, 255, a);

            // Side chevron barbs at 62% along each arm
            float bx = ex * 0.62F;
            float bz = ez * 0.62F;
            for (int side : new int[]{-1, 1}) {
                double bang = ang + side * 0.85D;
                float tx = bx + (float) Math.cos(bang) * (r * 0.28F);
                float tz = bz + (float) Math.sin(bang) * (r * 0.28F);
                emitBeamSegment(consumer, matrix, bx, y + 0.04F, bz, tx, y + 0.04F, tz, 0.12F, 110, 224, 255, a);
            }
        }
    }

    private static void renderAuroraCurtain(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        int a = Mth.clamp((int) (env * 135.0F), 0, 160);
        if (a <= 4) {
            return;
        }
        int segs = 30;
        for (int ribbon = 0; ribbon < 2; ribbon++) {
            float yBot = 18.0F + ribbon * 2.5F;
            float baseR = 11.5F + ribbon * 3.8F;
            for (int i = 0; i < segs; i++) {
                double t0 = (i / (double) segs) * Math.PI * 2.0D;
                double t1 = ((i + 1) / (double) segs) * Math.PI * 2.0D;
                float w0 = (float) Math.sin(t0 * 3.0D + attackAge * 0.09D + ribbon * 1.4D) * 1.9F;
                float w1 = (float) Math.sin(t1 * 3.0D + attackAge * 0.09D + ribbon * 1.4D) * 1.9F;
                float x0 = (float) Math.cos(t0) * (baseR + w0), z0 = (float) Math.sin(t0) * (baseR + w0);
                float x1 = (float) Math.cos(t1) * (baseR + w1), z1 = (float) Math.sin(t1) * (baseR + w1);

                boolean mint = (i % 4 < 2) ^ (ribbon == 1);
                int cr = mint ? 85 : 102;
                int cg = mint ? 255 : 210;
                int cb = mint ? 212 : 255;

                consumer.addVertex(matrix, x0, yBot, z0).setColor(cr, cg, cb, a);
                consumer.addVertex(matrix, x1, yBot, z1).setColor(cr, cg, cb, a);
                consumer.addVertex(matrix, x1, yBot + 6.5F + w1 * 0.5F, z1).setColor(61, 140, 255, 0);
                consumer.addVertex(matrix, x0, yBot + 6.5F + w0 * 0.5F, z0).setColor(61, 140, 255, 0);

                consumer.addVertex(matrix, x0, yBot + 6.5F + w0 * 0.5F, z0).setColor(61, 140, 255, 0);
                consumer.addVertex(matrix, x1, yBot + 6.5F + w1 * 0.5F, z1).setColor(61, 140, 255, 0);
                consumer.addVertex(matrix, x1, yBot, z1).setColor(cr, cg, cb, a);
                consumer.addVertex(matrix, x0, yBot, z0).setColor(cr, cg, cb, a);
            }
        }
    }

    private static void renderCrystalHalo(
            PoseStack poseStack, VertexConsumer consumer, float py, float attackAge, float env
    ) {
        int a = Mth.clamp((int) (env * 195.0F), 0, 225);
        poseStack.pushPose();
        poseStack.translate(0.0F, py, 0.0F);
        poseStack.mulPose(new Quaternionf().rotationXYZ(1.5708F, 0.0F, attackAge * 0.06F));
        Matrix4f m = poseStack.last().pose();
        emitRing(consumer, m, 5.2F, 0.22F, 0.0F, 6, 200, 244, 255, a);
        for (int i = 0; i < 6; i++) {
            double ang = i * (Math.PI / 3.0D);
            emitBeamSegment(consumer, m, 0.0F, 0.0F, 0.0F,
                    (float) Math.cos(ang) * 5.8F, 0.0F, (float) Math.sin(ang) * 5.8F,
                    0.12F, 120, 225, 255, (int) (a * 0.72F));
        }
        poseStack.popPose();
    }

    private static void renderGaleRibbons(VertexConsumer consumer, Matrix4f matrix, float attackAge, float env) {
        int a = Mth.clamp((int) (env * 165.0F), 0, 200);
        int segs = 12;
        for (int r = 0; r < 6; r++) {
            double baseAng = attackAge * 0.22D + r * (Math.PI / 3.0D);
            float rad = 7.6F + (r % 2) * 2.4F;
            float px = 0.0F, py = 0.0F, pz = 0.0F;
            for (int s = 0; s <= segs; s++) {
                float f = s / (float) segs;
                double ang = baseAng + f * 2.4D;
                float nx = (float) Math.cos(ang) * (rad * (0.85F + f * 0.35F));
                float ny = 0.4F + f * 14.0F;
                float nz = (float) Math.sin(ang) * (rad * (0.85F + f * 0.35F));
                if (s > 0) {
                    emitBeamSegment(consumer, matrix, px, py, pz, nx, ny, nz,
                            0.18F, 195, 244, 255, (int) (a * Math.sin(f * Math.PI)));
                }
                px = nx; py = ny; pz = nz;
            }
        }
    }

    private static void renderShatterShockwaveRing(VertexConsumer consumer, Matrix4f matrix, float attackAge, int attackTicks) {
        float dt = attackAge - PraxisSpectacleMath.SHATTER_TICK;
        float span = Math.max(1.0F, attackTicks - PraxisSpectacleMath.SHATTER_TICK);
        float u = Mth.clamp(dt / span, 0.0F, 1.0F);
        int a = Mth.clamp((int) ((1.0F - u) * 245.0F), 0, 255);
        if (a <= 4) {
            return;
        }
        float r = 1.5F + u * 15.0F;
        emitRing(consumer, matrix, r, 0.72F + (1.0F - u) * 0.65F, 0.18F, 52, 232, 250, 255, a);
        emitRing(consumer, matrix, r * 0.88F, 0.42F, 0.24F, 48, 86, 188, 255, (int) (a * 0.85F));
    }

    private static void renderDiamondDustRays(
            PoseStack poseStack, VertexConsumer consumer,
            float rayLength, float intensity, float attackAge, long seed
    ) {
        int a = Mth.clamp((int) (intensity * 210.0F), 0, 255);
        if (a <= 4) {
            return;
        }
        poseStack.pushPose();
        RandomSource rng = RandomSource.create(seed ^ 0x99F1CE5L);
        Quaternionf rot = new Quaternionf();
        for (int i = 0; i < 18; i++) {
            rot.rotationXYZ(rng.nextFloat() * 6.28318F, rng.nextFloat() * 6.28318F + attackAge * 0.018F, rng.nextFloat() * 6.28318F);
            poseStack.mulPose(rot);
            Matrix4f m = poseStack.last().pose();
            float len = rayLength * (0.72F + rng.nextFloat() * 0.55F);
            float w = 1.5F + rng.nextFloat() * 2.2F;
            boolean mint = (i % 3 == 0);
            int tr = mint ? 85 : 102;
            int tg = mint ? 255 : 210;
            int tb = 255;

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(240, 252, 255, a);
            consumer.addVertex(m, -w, len, -w).setColor(tr, tg, tb, 0);
            consumer.addVertex(m, w, len, w).setColor(tr, tg, tb, 0);

            consumer.addVertex(m, 0.0F, 0.0F, 0.0F).setColor(240, 252, 255, a);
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

    private record IceSpire(float angle, float radius, float height, float baseWidth, float inwardTilt) {}
    private record IceShard(float startX, float startY, float startZ, float vx, float vy, float vz, float size, float spin, float phase) {}

    private static final class ActiveSpectacle {
        final Vec3 center;
        final long startTick;
        final int castTicks;
        final int attackTicks;
        final long seed;
        final IceSpire[] spires;
        final IceShard[] shards;

        ActiveSpectacle(Vec3 center, long startTick, int castTicks, int attackTicks, long seed) {
            this.center = center;
            this.startTick = startTick;
            this.castTicks = castTicks;
            this.attackTicks = attackTicks;
            this.seed = seed;

            RandomSource rng = RandomSource.create(seed);
            this.spires = new IceSpire[12];
            this.shards = new IceShard[48];
            for (int i = 0; i < spires.length; i++) {
                float angle = (float) (i * (Math.PI * 2.0D / spires.length)) + (rng.nextFloat() - 0.5F) * 0.25F;
                float radius = 8.8F + rng.nextFloat() * 3.4F;
                float height = 6.5F + rng.nextFloat() * 6.5F;
                float baseWidth = 0.72F + rng.nextFloat() * 0.55F;
                float inwardTilt = 1.1F + rng.nextFloat() * 1.4F;
                spires[i] = new IceSpire(angle, radius, height, baseWidth, inwardTilt);

                float bx = (float) Math.cos(angle) * radius;
                float bz = (float) Math.sin(angle) * radius;
                for (int k = 0; k < 4; k++) {
                    float dirA = angle + (rng.nextFloat() - 0.5F) * 1.3F;
                    float spd = 0.28F + rng.nextFloat() * 0.52F;
                    shards[i * 4 + k] = new IceShard(
                            bx, 1.0F + rng.nextFloat() * (height * 0.85F), bz,
                            (float) Math.cos(dirA) * spd,
                            0.18F + rng.nextFloat() * 0.42F,
                            (float) Math.sin(dirA) * spd,
                            0.28F + rng.nextFloat() * 0.48F,
                            (rng.nextFloat() - 0.5F) * 0.45F,
                            rng.nextFloat() * 6.28318F
                    );
                }
            }
        }

        int totalTicks() {
            return castTicks + attackTicks;
        }
    }
}
