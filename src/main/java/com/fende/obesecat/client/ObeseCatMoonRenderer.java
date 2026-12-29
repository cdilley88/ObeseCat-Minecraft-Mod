package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.registry.ModItems;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Easter egg: replaces the moon with ObeseCat (with matching phases) while scoped through Sniper Paco. */
public final class ObeseCatMoonRenderer {
    private static final ResourceLocation OBESE_CAT_MOON =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "textures/environment/obese_cat_moon_phases.png");

    private static final float OCCLUDER_INNER = 6.2F;
    private static final float OCCLUDER_OUTER = 9.5F;
    private static final float OCCLUDER_DISTANCE = 99.8F;
    private static final float MOON_DISTANCE = 99.5F;
    private static final float MOON_HALF_SIZE = 7.2F;

    private static volatile boolean stellarViewUnavailable = false;
    private static volatile StellarViewHandles stellarViewHandles = null;

    private ObeseCatMoonRenderer() {}

    static boolean shouldRenderMoon(boolean isFirstPerson, boolean isUsingSniperPaco, boolean normalSky) {
        return isFirstPerson && isUsingSniperPaco && normalSky;
    }

    static int mapMoonPhaseToSpriteIndex(int moonPhase) {
        // Vanilla LevelRenderer renders moon_phases.png with horizontally flipped UVs,
        // while this billboard stays upright/un-mirrored. Negating mod 8 swaps waxing/waning
        // (1<->7, 2<->6, 3<->5) while keeping Full (0) and New (4) unchanged.
        return Math.floorMod(-moonPhase, 8);
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (mc.player == null || level == null) {
            return;
        }

        boolean isFirstPerson = mc.options.getCameraType().isFirstPerson();
        boolean isUsingSniper = mc.player.isUsingItem() && mc.player.getUseItem().is(ModItems.SNIPER_PACO.get());
        boolean normalSky = level.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL;
        if (!shouldRenderMoon(isFirstPerson, isUsingSniper, normalSky)) {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float moonAlpha = 1.0F - level.getRainLevel(partialTick);
        if (moonAlpha <= 0.01F) {
            return;
        }

        Camera camera = event.getCamera();
        Vector3f forward = resolveMoonDirection(level, camera, partialTick);
        Vector3f up = new Vector3f(camera.getUpVector());
        up.fma(-up.dot(forward), forward);
        if (up.lengthSquared() < 1.0E-4F) {
            up.set(0.0F, 0.0F, 1.0F);
            up.fma(-up.dot(forward), forward);
        }
        up.normalize();
        Vector3f right = new Vector3f(forward).cross(up).normalize();

        Matrix4f viewMatrix = new Matrix4f(event.getModelViewMatrix());

        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        FogRenderer.setupNoFog();

        try {
            renderSkyOccluder(viewMatrix, forward, right, up, level, camera.getPosition(), partialTick);
            renderCatMoonBillboard(viewMatrix, forward, right, up, level.getMoonPhase(), moonAlpha);
        } finally {
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
        }
    }

    private static Vector3f resolveMoonDirection(ClientLevel level, Camera camera, float partialTick) {
        Vector3f stellarDir = resolveStellarViewMoonDirection(level, camera, partialTick);
        if (stellarDir != null) {
            return stellarDir;
        }

        float timeOfDayDegrees = level.getTimeOfDay(partialTick) * 360.0F;
        Matrix4f worldMoonRot = new Matrix4f()
                .rotate(Axis.YP.rotationDegrees(-90.0F))
                .rotate(Axis.XP.rotationDegrees(timeOfDayDegrees));
        return worldMoonRot.transformDirection(new Vector3f(0.0F, -1.0F, 0.0F)).normalize();
    }

    private static void renderSkyOccluder(
            Matrix4f viewMatrix,
            Vector3f forward,
            Vector3f right,
            Vector3f up,
            ClientLevel level,
            Vec3 camPos,
            float partialTick
    ) {
        Vec3 sky = level.getSkyColor(camPos, partialTick);
        float r = Mth.clamp((float) sky.x, 0.0F, 1.0F);
        float g = Mth.clamp((float) sky.y, 0.0F, 1.0F);
        float b = Mth.clamp((float) sky.z, 0.0F, 1.0F);

        Vector3f center = new Vector3f(forward).mul(OCCLUDER_DISTANCE);
        Vector3f innerTL = billboardCorner(center, right, up, -OCCLUDER_INNER, OCCLUDER_INNER);
        Vector3f innerTR = billboardCorner(center, right, up, OCCLUDER_INNER, OCCLUDER_INNER);
        Vector3f innerBR = billboardCorner(center, right, up, OCCLUDER_INNER, -OCCLUDER_INNER);
        Vector3f innerBL = billboardCorner(center, right, up, -OCCLUDER_INNER, -OCCLUDER_INNER);

        Vector3f outerTL = billboardCorner(center, right, up, -OCCLUDER_OUTER, OCCLUDER_OUTER);
        Vector3f outerTR = billboardCorner(center, right, up, OCCLUDER_OUTER, OCCLUDER_OUTER);
        Vector3f outerBR = billboardCorner(center, right, up, OCCLUDER_OUTER, -OCCLUDER_OUTER);
        Vector3f outerBL = billboardCorner(center, right, up, -OCCLUDER_OUTER, -OCCLUDER_OUTER);

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        // Solid inner square covering the rendered moon
        addColoredVertex(buffer, viewMatrix, innerBL, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, innerBR, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, innerTR, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, innerTL, r, g, b, 1.0F);

        // Feathered outer skirts fading smoothly into the surrounding sky
        // Top
        addColoredVertex(buffer, viewMatrix, outerTL, r, g, b, 0.0F);
        addColoredVertex(buffer, viewMatrix, outerTR, r, g, b, 0.0F);
        addColoredVertex(buffer, viewMatrix, innerTR, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, innerTL, r, g, b, 1.0F);
        // Bottom
        addColoredVertex(buffer, viewMatrix, innerBL, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, innerBR, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, outerBR, r, g, b, 0.0F);
        addColoredVertex(buffer, viewMatrix, outerBL, r, g, b, 0.0F);
        // Left
        addColoredVertex(buffer, viewMatrix, outerBL, r, g, b, 0.0F);
        addColoredVertex(buffer, viewMatrix, innerBL, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, innerTL, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, outerTL, r, g, b, 0.0F);
        // Right
        addColoredVertex(buffer, viewMatrix, innerBR, r, g, b, 1.0F);
        addColoredVertex(buffer, viewMatrix, outerBR, r, g, b, 0.0F);
        addColoredVertex(buffer, viewMatrix, outerTR, r, g, b, 0.0F);
        addColoredVertex(buffer, viewMatrix, innerTR, r, g, b, 1.0F);

        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private static void renderCatMoonBillboard(
            Matrix4f viewMatrix,
            Vector3f forward,
            Vector3f right,
            Vector3f up,
            int moonPhase,
            float moonAlpha
    ) {
        Vector3f center = new Vector3f(forward).mul(MOON_DISTANCE);
        Vector3f tl = billboardCorner(center, right, up, -MOON_HALF_SIZE, MOON_HALF_SIZE);
        Vector3f bl = billboardCorner(center, right, up, -MOON_HALF_SIZE, -MOON_HALF_SIZE);
        Vector3f br = billboardCorner(center, right, up, MOON_HALF_SIZE, -MOON_HALF_SIZE);
        Vector3f tr = billboardCorner(center, right, up, MOON_HALF_SIZE, MOON_HALF_SIZE);

        int phase = mapMoonPhaseToSpriteIndex(moonPhase);
        int col = phase % 4;
        int row = phase / 4;
        float u0 = col / 4.0F;
        float u1 = (col + 1) / 4.0F;
        float v0 = row / 2.0F;
        float v1 = (row + 1) / 2.0F;

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, OBESE_CAT_MOON);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, moonAlpha);

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(viewMatrix, tl.x, tl.y, tl.z).setUv(u0, v0);
        buffer.addVertex(viewMatrix, bl.x, bl.y, bl.z).setUv(u0, v1);
        buffer.addVertex(viewMatrix, br.x, br.y, br.z).setUv(u1, v1);
        buffer.addVertex(viewMatrix, tr.x, tr.y, tr.z).setUv(u1, v0);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private static Vector3f billboardCorner(Vector3f center, Vector3f right, Vector3f up, float rx, float uy) {
        return new Vector3f(center).fma(rx, right).fma(uy, up);
    }

    private static void addColoredVertex(
            BufferBuilder buffer,
            Matrix4f matrix,
            Vector3f pos,
            float r,
            float g,
            float b,
            float a
    ) {
        buffer.addVertex(matrix, pos.x, pos.y, pos.z).setColor(r, g, b, a);
    }

    @Nullable
    private static Vector3f resolveStellarViewMoonDirection(ClientLevel level, Camera camera, float partialTick) {
        if (stellarViewUnavailable || !ModList.get().isLoaded("stellarview")) {
            return null;
        }

        try {
            StellarViewHandles h = stellarViewHandles;
            if (h == null) {
                h = StellarViewHandles.load();
                stellarViewHandles = h;
            }

            Object viewCenter = h.getViewCenter.invoke(null, level);
            if (viewCenter == null) {
                return null;
            }

            Object viewObject = h.viewObjectField.get(viewCenter);
            if (viewObject == null) {
                return null;
            }

            Object moonRenderer = findMoonRenderer(viewObject, h);
            if (moonRenderer == null) {
                return null;
            }

            Object sphericalCoords = h.sphericalCoordsField.get(moonRenderer);
            if (sphericalCoords == null) {
                return null;
            }

            Vector3f localDir = (Vector3f) h.toCartesianF.invoke(sphericalCoords);
            if (localDir == null || localDir.lengthSquared() < 1.0E-6F) {
                return null;
            }
            localDir = new Vector3f(localDir).normalize();

            Object disableRotOpt = h.disableViewCenterRotationField.get(null);
            boolean disableRotation = disableRotOpt != null && (Boolean) h.booleanConfigGet.invoke(disableRotOpt);
            if (!disableRotation) {
                float svTimeOfDay = (Float) h.getTimeOfDay.invoke(viewCenter, partialTick);
                double rotY = (Math.PI * 2.0D) * svTimeOfDay + Math.PI;

                Object orbitInfo = h.orbitInfo.invoke(viewObject);
                if (orbitInfo != null) {
                    long ticks = (Long) h.vcTicks.invoke(viewCenter);
                    long tickDiff = (Long) h.vcTickDifference.invoke(viewCenter);
                    Object period = h.orbitalPeriod.invoke(orbitInfo);
                    long periodTicks = period != null ? (Long) h.periodTicks.invoke(period) : 0L;
                    if (periodTicks > 0L) {
                        rotY -= (Double) h.meanAnomaly.invoke(orbitInfo, ticks % periodTicks, (float) tickDiff * partialTick);
                    }
                }

                Object axis = h.getAxisRotation.invoke(viewCenter);
                double ax = (Double) h.axisX.invoke(axis);
                double ay = (Double) h.axisY.invoke(axis);
                double az = (Double) h.axisZ.invoke(axis);
                double zRot = (Double) h.getZRotation.invoke(viewCenter, level, camera, partialTick);

                Matrix4f svRot = new Matrix4f()
                        .rotate(Axis.YP.rotation((float) ay))
                        .rotate(Axis.ZP.rotation((float) az))
                        .rotate(Axis.XP.rotation((float) ax))
                        .rotate(Axis.YP.rotation((float) rotY))
                        .rotate(Axis.ZP.rotation((float) zRot));
                svRot.transformDirection(localDir).normalize();
            }

            return localDir;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            stellarViewUnavailable = true;
            return null;
        }
    }

    @Nullable
    private static Object findMoonRenderer(Object root, StellarViewHandles h) throws ReflectiveOperationException {
        Deque<Object> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Object node = queue.poll();
            if (h.moonRendererClass.isInstance(node)) {
                return node;
            }
            Object childrenObj = h.childrenMethod.invoke(node);
            if (childrenObj instanceof List<?> children) {
                for (Object child : children) {
                    if (child != null) {
                        queue.add(child);
                    }
                }
            }
        }
        return null;
    }

    private record StellarViewHandles(
            Method getViewCenter,
            Field viewObjectField,
            Method getTimeOfDay,
            Method vcTicks,
            Method vcTickDifference,
            Method getAxisRotation,
            Method getZRotation,
            Method childrenMethod,
            Method orbitInfo,
            Method orbitalPeriod,
            Method meanAnomaly,
            Method periodTicks,
            Method axisX,
            Method axisY,
            Method axisZ,
            Class<?> moonRendererClass,
            Field sphericalCoordsField,
            Method toCartesianF,
            Field disableViewCenterRotationField,
            Method booleanConfigGet
    ) {
        static StellarViewHandles load() throws ReflectiveOperationException {
            Class<?> viewCentersClass = Class.forName("net.povstalec.stellarview.client.render.ViewCenters");
            Class<?> viewCenterClass = Class.forName("net.povstalec.stellarview.client.resourcepack.ViewCenter");
            Class<?> spaceObjectRendererClass = Class.forName("net.povstalec.stellarview.client.render.space_objects.SpaceObjectRenderer");
            Class<?> orbitingObjectRendererClass = Class.forName("net.povstalec.stellarview.client.render.space_objects.OrbitingObjectRenderer");
            Class<?> texturedObjectRendererClass = Class.forName("net.povstalec.stellarview.client.render.space_objects.TexturedObjectRenderer");
            Class<?> moonRendererClass = Class.forName("net.povstalec.stellarview.client.render.space_objects.resourcepack.MoonRenderer");
            Class<?> orbitInfoClass = Class.forName("net.povstalec.stellarview.api.common.space_objects.OrbitingObject$OrbitInfo");
            Class<?> orbitalPeriodClass = Class.forName("net.povstalec.stellarview.api.common.space_objects.OrbitingObject$OrbitalPeriod");
            Class<?> axisRotationClass = Class.forName("net.povstalec.stellarview.common.util.AxisRotation");
            Class<?> sphericalCoordsClass = Class.forName("net.povstalec.stellarview.common.util.SphericalCoords");
            Class<?> generalConfigClass = Class.forName("net.povstalec.stellarview.common.config.GeneralConfig");
            Class<?> booleanValueClass = Class.forName("net.povstalec.stellarview.common.config.StellarViewConfigValue$BooleanValue");

            Field viewObjectField = viewCenterClass.getDeclaredField("viewObject");
            viewObjectField.setAccessible(true);
            Method getTimeOfDay = viewCenterClass.getDeclaredMethod("getTimeOfDay", float.class);
            getTimeOfDay.setAccessible(true);
            Field sphericalCoordsField = texturedObjectRendererClass.getDeclaredField("sphericalCoords");
            sphericalCoordsField.setAccessible(true);

            return new StellarViewHandles(
                    viewCentersClass.getMethod("getViewCenter", ClientLevel.class),
                    viewObjectField,
                    getTimeOfDay,
                    viewCenterClass.getMethod("ticks"),
                    viewCenterClass.getMethod("tickDifference"),
                    viewCenterClass.getMethod("getAxisRotation"),
                    viewCenterClass.getMethod("getZRotation", ClientLevel.class, Camera.class, float.class),
                    spaceObjectRendererClass.getMethod("children"),
                    orbitingObjectRendererClass.getMethod("orbitInfo"),
                    orbitInfoClass.getMethod("orbitalPeriod"),
                    orbitInfoClass.getMethod("meanAnomaly", long.class, float.class),
                    orbitalPeriodClass.getMethod("ticks"),
                    axisRotationClass.getMethod("xAxis"),
                    axisRotationClass.getMethod("yAxis"),
                    axisRotationClass.getMethod("zAxis"),
                    moonRendererClass,
                    sphericalCoordsField,
                    sphericalCoordsClass.getMethod("toCartesianF"),
                    generalConfigClass.getField("disable_view_center_rotation"),
                    booleanValueClass.getMethod("get")
            );
        }
    }
}
