package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.world.AequitasSpectacleMath;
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
 * Full-screen antimatter sensory overlay for the Aequitas (Ember) summon:
 * gravitational edge vignette, electric-blue/violet pulse strobes, summon title banner,
 * dramatic pre-detonation void-blink, ultraviolet-white annihilation flash, and camera jolt.
 */
public final class AequitasAntimatterOverlay {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "aequitas_antimatter_overlay");

    private static long startTick = -1L;
    private static int castTicks = AequitasSpectacleMath.DEFAULT_CAST_TICKS;
    private static int attackTicks = AequitasSpectacleMath.DEFAULT_ATTACK_TICKS;
    private static BlockPos origin = BlockPos.ZERO;
    private static boolean detonationSoundPlayed = false;

    private AequitasAntimatterOverlay() {
    }

    public static void trigger(BlockPos targetOrigin, int castDuration, int attackDuration) {
        Minecraft minecraft = Minecraft.getInstance();
        startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        origin = targetOrigin;
        castTicks = Math.max(1, castDuration);
        attackTicks = Math.max(1, attackDuration);
        detonationSoundPlayed = false;
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            startTick = -1L;
            detonationSoundPlayed = false;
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
        long now = minecraft.level.getGameTime();
        float elapsed = now - startTick;
        if (elapsed >= castTicks + attackTicks) {
            startTick = -1L;
            return;
        }
        float attackAge = elapsed - castTicks;
        if (!detonationSoundPlayed && attackAge >= AequitasSpectacleMath.DETONATION_TICK) {
            detonationSoundPlayed = true;
            double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
            float distFactor = AequitasSpectacleMath.distanceFactor(dist);
            if (distFactor > 0.05F) {
                float vol = Mth.clamp(0.55F * distFactor, 0.12F, 0.55F);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_SONIC_BOOM, 0.78F, vol));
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
        float distFactor = AequitasSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }
        float roll = AequitasSpectacleMath.cameraRollDegrees(elapsed, castTicks, attackTicks, distFactor);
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
        float distFactor = AequitasSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        Font font = minecraft.font;
        float attackAge = elapsed - castTicks;
        float pulse = AequitasSpectacleMath.pulseIntensity(elapsed, castTicks, attackTicks);

        // 1. Gravitational dark-violet edge vignette tightening toward implosion
        float chargeRatio = attackAge >= 0.0F && attackAge < AequitasSpectacleMath.DETONATION_TICK
                ? attackAge / (float) AequitasSpectacleMath.DETONATION_TICK
                : 0.0F;
        int edgeW = Math.max(12, (int) (width * (0.04F + chargeRatio * 0.03F + pulse * 0.02F)));
        int edgeH = Math.max(8, (int) (height * (0.035F + chargeRatio * 0.02F)));
        int edgeA = Mth.clamp((int) ((32.0F + chargeRatio * 34.0F + pulse * 52.0F) * distFactor), 0, 128);
        if (edgeA > 2) {
            int vigColor = (edgeA << 24) | (pulse > 0.55F ? 0x6A2BFF : 0x0A0218);
            graphics.fill(0, 0, edgeW, height, vigColor);
            graphics.fill(width - edgeW, 0, width, height, vigColor);
            graphics.fill(0, 0, width, edgeH, vigColor);
            graphics.fill(0, height - edgeH, width, height, vigColor);
        }

        // 2. Crisp electric-blue / violet corner strobe bars on lightning pulses
        if (pulse > 0.45F) {
            int sa = Mth.clamp((int) ((pulse - 0.45F) * 145.0F * distFactor), 0, 88);
            int stripeRgb = ((int) elapsed & 1) == 0 ? 0x42C8FF : 0xA64DFF;
            graphics.fill(0, 0, width, 2, (sa << 24) | stripeRgb);
            graphics.fill(0, height - 2, width, height, (sa << 24) | stripeRgb);
            graphics.fill(0, 0, 2, height, (sa << 24) | stripeRgb);
            graphics.fill(width - 2, 0, width, height, (sa << 24) | stripeRgb);
        }

        // 3. Final Fantasy Summon Banner (attackAge 0..55)
        if (attackAge >= 0.0F && attackAge <= 55.0F) {
            float fadeIn = attackAge < 6.0F ? attackAge / 6.0F : 1.0F;
            float fadeOut = attackAge > 43.0F ? Mth.clamp((55.0F - attackAge) / 12.0F, 0.0F, 1.0F) : 1.0F;
            int ba = Mth.clamp((int) (fadeIn * fadeOut * distFactor * 245.0F), 0, 255);
            if (ba > 12) {
                String title = "« AEQUITAS — ANTIMATTER JUDGMENT »";
                int tw = font.width(title);
                int cx = width / 2;
                int y = 26;
                graphics.fill(cx - tw / 2 - 14, y - 5, cx + tw / 2 + 14, y + 14,
                        (Mth.clamp((int) (ba * 0.55F), 0, 150) << 24) | 0x0A0218);
                graphics.fill(cx - tw / 2 - 14, y + 13, cx + tw / 2 + 14, y + 14, (ba << 24) | 0x42C8FF);
                graphics.drawString(font, title, cx - tw / 2 + 1, y + 1, ((int) (ba * 0.72F) << 24) | 0x8F4DFF, false);
                graphics.drawString(font, title, cx - tw / 2, y, (ba << 24) | 0xF2ECFF, false);
            }
        }

        // 4. Dramatic pre-detonation void-blink (attackAge 73.5..77.0)
        float darkA = AequitasSpectacleMath.implosionDarknessAlpha(attackAge, distFactor);
        if (darkA > 0.005F) {
            graphics.fill(0, 0, width, height, (Mth.clamp((int) (darkA * 255.0F), 0, 160) << 24) | 0x070112);
        }

        // 5. Blazing ultraviolet-white annihilation flash (attackAge 77..93)
        float flashA = AequitasSpectacleMath.annihilationFlashAlpha(attackAge, distFactor);
        if (flashA > 0.005F) {
            float decay = Mth.clamp((attackAge - AequitasSpectacleMath.DETONATION_TICK) / 16.0F, 0.0F, 1.0F);
            int r = Mth.clamp((int) Mth.lerp(decay, 0xF2, 0x8F), 0, 255);
            int g = Mth.clamp((int) Mth.lerp(decay, 0xEC, 0x4D), 0, 255);
            int b = 0xFF;
            int a = Mth.clamp((int) (flashA * 255.0F), 0, 210);
            graphics.fill(0, 0, width, height, (a << 24) | (r << 16) | (g << 8) | b);
        }
    }
}
