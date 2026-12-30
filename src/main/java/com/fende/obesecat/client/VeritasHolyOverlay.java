package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.world.VeritasSpectacleMath;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Full-screen divine radiance overlay for the Veritas (Paco) holy summon:
 * warm golden-ivory vignette breathing with radiancePulse, 28 ascending golden-white
 * light motes along the outer ~18% margins, FF-style summon banner, blinding ivory-gold
 * Divine Judgment flash, subtle resonant bell accent, and reverent camera tremor.
 */
public final class VeritasHolyOverlay {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "veritas_holy_overlay");

    private static long startTick = -1L;
    private static int castTicks = VeritasSpectacleMath.DEFAULT_CAST_TICKS;
    private static int attackTicks = VeritasSpectacleMath.DEFAULT_ATTACK_TICKS;
    private static BlockPos origin = BlockPos.ZERO;
    private static boolean bellPlayed = false;

    private VeritasHolyOverlay() {
    }

    public static void trigger(BlockPos targetOrigin, int castDuration, int attackDuration) {
        Minecraft minecraft = Minecraft.getInstance();
        startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        origin = targetOrigin;
        castTicks = Math.max(1, castDuration);
        attackTicks = Math.max(1, attackDuration);
        bellPlayed = false;
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            startTick = -1L;
            bellPlayed = false;
        }
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        if (startTick < 0L) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        float elapsed = minecraft.level.getGameTime() - startTick;
        if (elapsed >= castTicks + attackTicks) {
            startTick = -1L;
            return;
        }
        float attackAge = elapsed - castTicks;
        if (!bellPlayed && attackAge >= VeritasSpectacleMath.JUDGMENT_TICK) {
            bellPlayed = true;
            double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
            float distFactor = VeritasSpectacleMath.distanceFactor(dist);
            if (distFactor > 0.05F) {
                float vol = Mth.clamp(0.45F * distFactor, 0.10F, 0.45F);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BELL_RESONATE, 1.2F, vol));
            }
        }
    }

    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (startTick < 0L) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        float elapsed = (float) (minecraft.level.getGameTime() - startTick) + (float) event.getPartialTick();
        if (elapsed < 0.0F || elapsed >= castTicks + attackTicks) {
            return;
        }
        double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
        float distFactor = VeritasSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }
        float roll = VeritasSpectacleMath.cameraRollDegrees(elapsed, castTicks, attackTicks, distFactor);
        event.setRoll(event.getRoll() + roll);
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (startTick < 0L) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        float elapsed = (float) (minecraft.level.getGameTime() - startTick)
                + deltaTracker.getGameTimeDeltaPartialTick(true);
        if (elapsed < 0.0F || elapsed >= castTicks + attackTicks) {
            return;
        }
        double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
        float distFactor = VeritasSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        Font font = minecraft.font;
        float attackAge = elapsed - castTicks;
        float radiance = VeritasSpectacleMath.radiancePulse(elapsed, castTicks, attackTicks) * distFactor;

        // 1. Warm golden-ivory consecrated vignette
        if (radiance > 0.02F) {
            int bandW = Math.max(12, (int) (width * (0.042F + radiance * 0.052F)));
            int bandH = Math.max(10, (int) (height * (0.040F + radiance * 0.046F)));
            int rimA = Mth.clamp((int) (radiance * 88.0F), 0, 115);
            int goldRim = (rimA << 24) | 0xFFE699;
            graphics.fill(0, 0, bandW, height, goldRim);
            graphics.fill(width - bandW, 0, width, height, goldRim);
            graphics.fill(0, 0, width, bandH, goldRim);
            graphics.fill(0, height - bandH, width, height, goldRim);

            int innerA = Mth.clamp((int) (radiance * 42.0F), 0, 60);
            int ivoryLine = (innerA << 24) | 0xFFFBE6;
            graphics.fill(bandW - 2, 0, bandW, height, ivoryLine);
            graphics.fill(width - bandW, 0, width - bandW + 2, height, ivoryLine);
        }

        // 2. 28 ascending golden-white light motes along outer ~18% left/right margins
        int moteA = Mth.clamp((int) (radiance * 185.0F), 0, 220);
        if (moteA > 8) {
            int marginW = Math.max(18, (int) (width * 0.18F));
            for (int i = 0; i < 28; i++) {
                boolean rightSide = (i & 1) == 1;
                float seedX = VeritasSpectacleMath.hash01(i * 151 + 11);
                float seedY = VeritasSpectacleMath.hash01(i * 263 + 23);
                float speed = 0.012F + VeritasSpectacleMath.hash01(i * 389 + 31) * 0.018F;
                float drift = (float) Math.sin(elapsed * 0.08F + i * 1.1F) * 5.0F;
                int mx = rightSide
                        ? Mth.clamp((int) (width - seedX * marginW + drift), width - marginW, width - 2)
                        : Mth.clamp((int) (seedX * marginW + drift), 2, marginW);
                int my = Math.floorMod((int) ((seedY - elapsed * speed) * height), height);
                int size = (i % 4 == 0) ? 3 : 2;
                int rgb = (i % 3 == 0) ? 0xFFFBE6 : (i % 3 == 1 ? 0xFFD84D : 0xFF9E2C);
                graphics.fill(mx, my, Math.min(width, mx + size), Math.min(height, my + size),
                        (moteA << 24) | rgb);
            }
        }

        // 3. Final Fantasy Summon Banner (attackAge 0..55)
        if (attackAge >= 0.0F && attackAge <= 55.0F) {
            float fadeIn = attackAge < 6.0F ? attackAge / 6.0F : 1.0F;
            float fadeOut = attackAge > 43.0F ? Mth.clamp((55.0F - attackAge) / 12.0F, 0.0F, 1.0F) : 1.0F;
            int ba = Mth.clamp((int) (fadeIn * fadeOut * distFactor * 245.0F), 0, 255);
            if (ba > 12) {
                String title = "« VERITAS — DIVINE JUDGMENT »";
                int tw = font.width(title);
                int cx = width / 2;
                int y = 26;
                graphics.fill(cx - tw / 2 - 14, y - 5, cx + tw / 2 + 14, y + 14,
                        (Mth.clamp((int) (ba * 0.58F), 0, 156) << 24) | 0x241604);
                graphics.fill(cx - tw / 2 - 14, y + 13, cx + tw / 2 + 14, y + 14, (ba << 24) | 0xFFD84D);
                graphics.drawString(font, title, cx - tw / 2 + 1, y + 1, ((int) (ba * 0.72F) << 24) | 0xB86A08, false);
                graphics.drawString(font, title, cx - tw / 2, y, (ba << 24) | 0xFFFBE6, false);
            }
        }

        // 4. Blinding ivory-gold Divine Judgment flash (attackAge 77..95)
        float flashA = VeritasSpectacleMath.judgmentFlashAlpha(attackAge, distFactor);
        if (flashA > 0.005F) {
            int a = Mth.clamp((int) (flashA * 255.0F), 0, 215);
            graphics.fill(0, 0, width, height, (a << 24) | 0xFFFBE6);
        }
    }
}
