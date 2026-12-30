package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.world.PraxisSpectacleMath;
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
 * Full-screen sub-zero blizzard sensory overlay for the Praxis (Domino) summon:
 * creeping glacial frost vignette with crystalline edge teeth, wind-driven snow streaks,
 * FF-style summon banner, diamond-dust shatter flash, and gentle gale camera sway.
 */
public final class PraxisBlizzardOverlay {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "praxis_blizzard_overlay");

    private static long startTick = -1L;
    private static int castTicks = PraxisSpectacleMath.DEFAULT_CAST_TICKS;
    private static int attackTicks = PraxisSpectacleMath.DEFAULT_ATTACK_TICKS;
    private static BlockPos origin = BlockPos.ZERO;
    private static boolean shatterSoundPlayed = false;

    private PraxisBlizzardOverlay() {
    }

    public static void trigger(BlockPos targetOrigin, int castDuration, int attackDuration) {
        Minecraft minecraft = Minecraft.getInstance();
        startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        origin = targetOrigin;
        castTicks = Math.max(1, castDuration);
        attackTicks = Math.max(1, attackDuration);
        shatterSoundPlayed = false;
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            startTick = -1L;
            shatterSoundPlayed = false;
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
        if (!shatterSoundPlayed && attackAge >= PraxisSpectacleMath.SHATTER_TICK) {
            shatterSoundPlayed = true;
            double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
            float distFactor = PraxisSpectacleMath.distanceFactor(dist);
            if (distFactor > 0.05F) {
                float vol = Mth.clamp(0.48F * distFactor, 0.12F, 0.48F);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.25F, vol));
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
        float distFactor = PraxisSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }
        float roll = PraxisSpectacleMath.cameraRollDegrees(elapsed, castTicks, attackTicks, distFactor);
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
        float distFactor = PraxisSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        Font font = minecraft.font;
        float attackAge = elapsed - castTicks;
        float frost = PraxisSpectacleMath.frostIntensity(elapsed, castTicks, attackTicks) * distFactor;

        // 1. Creeping glacial frost vignette & jagged crystalline edge teeth
        if (frost > 0.02F) {
            int bandW = Math.max(12, (int) (width * (0.045F + frost * 0.055F)));
            int bandH = Math.max(10, (int) (height * (0.045F + frost * 0.05F)));
            int rimA = Mth.clamp((int) (frost * 95.0F), 0, 120);
            int iceRim = (rimA << 24) | 0xBCEEFF;
            graphics.fill(0, 0, bandW, height, iceRim);
            graphics.fill(width - bandW, 0, width, height, iceRim);
            graphics.fill(0, 0, width, bandH, iceRim);
            graphics.fill(0, height - bandH, width, height, iceRim);

            int toothA = Mth.clamp((int) (frost * 130.0F), 0, 165);
            int toothCol = (toothA << 24) | 0xE6F9FF;
            for (int i = 0; i < 16; i++) {
                float hSeed = PraxisSpectacleMath.hash01(i * 197 + 13);
                int tx = (int) (hSeed * width);
                int depth = (int) ((6 + PraxisSpectacleMath.hash01(i * 541 + 29) * 20) * frost);
                graphics.fill(tx, 0, tx + 3, depth, toothCol);
                graphics.fill(tx, height - depth, tx + 3, height, toothCol);
            }
        }

        // 2. Wind-driven snow streaks (switching to drifting diamond dust after shatter!)
        boolean postShatter = attackAge >= PraxisSpectacleMath.SHATTER_TICK;
        int flakeA = Mth.clamp((int) (frost * 175.0F), 0, 210);
        if (flakeA > 8) {
            int count = postShatter ? 28 : 36;
            for (int i = 0; i < count; i++) {
                float seedX = PraxisSpectacleMath.hash01(i * 97 + 5);
                float seedY = PraxisSpectacleMath.hash01(i * 211 + 17);
                float speed = (postShatter ? 0.018F : 0.068F) + PraxisSpectacleMath.hash01(i * 313 + 7) * 0.045F;
                int sx = Math.floorMod((int) ((seedX - elapsed * speed * 1.4F) * width), width);
                int sy = Math.floorMod((int) ((seedY + elapsed * speed) * height), height);
                int len = postShatter ? 2 : (6 + Math.floorMod(i, 6));
                int rgb = (i % 3 == 0) ? 0xFFFFFF : 0x9CEBFF;
                graphics.fill(sx, sy, Math.min(width, sx + len), Math.min(height, sy + (postShatter ? 2 : 1)),
                        (flakeA << 24) | rgb);
            }
        }

        // 3. Final Fantasy Summon Banner (attackAge 0..55)
        if (attackAge >= 0.0F && attackAge <= 55.0F) {
            float fadeIn = attackAge < 6.0F ? attackAge / 6.0F : 1.0F;
            float fadeOut = attackAge > 43.0F ? Mth.clamp((55.0F - attackAge) / 12.0F, 0.0F, 1.0F) : 1.0F;
            int ba = Mth.clamp((int) (fadeIn * fadeOut * distFactor * 245.0F), 0, 255);
            if (ba > 12) {
                String title = "« PRAXIS — ABSOLUTE ZERO »";
                int tw = font.width(title);
                int cx = width / 2;
                int y = 26;
                graphics.fill(cx - tw / 2 - 14, y - 5, cx + tw / 2 + 14, y + 14,
                        (Mth.clamp((int) (ba * 0.55F), 0, 150) << 24) | 0x061428);
                graphics.fill(cx - tw / 2 - 14, y + 13, cx + tw / 2 + 14, y + 14, (ba << 24) | 0x7CF2FF);
                graphics.drawString(font, title, cx - tw / 2 + 1, y + 1, ((int) (ba * 0.72F) << 24) | 0x3D8CFF, false);
                graphics.drawString(font, title, cx - tw / 2, y, (ba << 24) | 0xF0FAFF, false);
            }
        }

        // 4. Diamond-dust shatter flash (attackAge 79..95)
        float flashA = PraxisSpectacleMath.shatterFlashAlpha(attackAge, distFactor);
        if (flashA > 0.005F) {
            int a = Mth.clamp((int) (flashA * 255.0F), 0, 210);
            graphics.fill(0, 0, width, height, (a << 24) | 0xE8FAFF);
        }
    }
}
