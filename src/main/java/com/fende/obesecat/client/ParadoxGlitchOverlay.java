package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.world.ParadoxSpectacleMath;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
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
 * Full-screen player sensory glitch overlay for the Paradox (Dorito) magicite summon.
 * Draws chromatic edge splits, CRT scanlines, decaying trail-burn shred bars,
 * side-edge cascading ASCII matrix streams, the Konami Virus [ KERNEL PANIC // ITS.SYS ]
 * terminal, an FF-style chromatic summon banner, the Mortal Kombat-inspired "MEOWSTY!!"
 * Dorito corner popup, climax flash, and beat-driven camera roll tilt.
 */
public final class ParadoxGlitchOverlay {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "paradox_glitch_overlay");
    private static final ResourceLocation PARADOX_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "textures/item/paradox_gfx.png");

    private static final String[] HEX_TOKENS = {"0xD0R1T0", "0xFF0055", "CRC_ERR", "NaN_Y", "0x00F5FF", "PTR_BAD"};
    private static final int MAX_TRAIL_BARS = 14;
    private static final List<TrailBar> TRAIL_BARS = new ArrayList<>();

    private static long startTick = -1L;
    private static int castTicks = ParadoxSpectacleMath.DEFAULT_CAST_TICKS;
    private static int attackTicks = ParadoxSpectacleMath.DEFAULT_ATTACK_TICKS;
    private static BlockPos origin = BlockPos.ZERO;
    private static boolean toastySoundPlayed = false;
    private static long lastTrailSpawnTick = -1L;

    private ParadoxGlitchOverlay() {
    }

    public static void trigger(BlockPos targetOrigin, int castDuration, int attackDuration) {
        Minecraft minecraft = Minecraft.getInstance();
        startTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        origin = targetOrigin;
        castTicks = Math.max(1, castDuration);
        attackTicks = Math.max(1, attackDuration);
        toastySoundPlayed = false;
        lastTrailSpawnTick = -1L;
        TRAIL_BARS.clear();
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            startTick = -1L;
            TRAIL_BARS.clear();
            toastySoundPlayed = false;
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
        int total = castTicks + attackTicks;
        if (elapsed >= total) {
            startTick = -1L;
            TRAIL_BARS.clear();
            return;
        }

        double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
        float distFactor = ParadoxSpectacleMath.distanceFactor(dist);

        // Decay existing phosphor trail-burn bars
        TRAIL_BARS.removeIf(bar -> --bar.life <= 0);

        // Spawn fresh slice-tear trail-burn bars on glitch spikes
        float spike = ParadoxSpectacleMath.glitchSpike(elapsed, castTicks, attackTicks);
        if (distFactor > 0.05F && spike > 0.35F && now != lastTrailSpawnTick) {
            lastTrailSpawnTick = now;
            int spawnCount = spike > 0.72F ? 3 : 1;
            for (int i = 0; i < spawnCount && TRAIL_BARS.size() < MAX_TRAIL_BARS; i++) {
                int seed = (int) (now * 7919L + i * 104729L);
                float yFrac = ParadoxSpectacleMath.hash01(seed);
                float hFrac = 0.010F + ParadoxSpectacleMath.hash01(seed + 17) * 0.048F;
                float xFrac = ParadoxSpectacleMath.hash01(seed + 43) * 0.35F;
                float wFrac = 0.35F + ParadoxSpectacleMath.hash01(seed + 91) * 0.65F;
                int rgb = switch (Math.floorMod(seed, 4)) {
                    case 0 -> 0x00F5FF;
                    case 1 -> 0xFF0055;
                    case 2 -> 0x39FF88;
                    default -> 0xFF9E3D; // solarized Remanence burn tint
                };
                int maxLife = 8 + Math.floorMod(seed, 6);
                TRAIL_BARS.add(new TrailBar(yFrac, hFrac, xFrac, wFrac, rgb, maxLife, maxLife));
            }
        }

        // Play crisp arcade chime + pitched cat chirp once when "MEOWSTY!!" pops up
        float toasty = ParadoxSpectacleMath.toastyProgress(elapsed, castTicks);
        if (!toastySoundPlayed && toasty > 0.05F && distFactor > 0.05F) {
            toastySoundPlayed = true;
            float vol = Mth.clamp(0.42F * distFactor, 0.12F, 0.45F);
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.55F, vol));
            minecraft.getSoundManager().playDelayed(SimpleSoundInstance.forUI(SoundEvents.CAT_AMBIENT, 1.52F, vol * 0.9F), 2);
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
        float partialTick = (float) event.getPartialTick();
        float elapsed = (float) (minecraft.level.getGameTime() - startTick) + partialTick;
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total) {
            return;
        }

        double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
        float distFactor = ParadoxSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }

        float roll = ParadoxSpectacleMath.cameraRollDegrees(elapsed, castTicks, attackTicks, distFactor);
        event.setRoll(event.getRoll() + roll);

        // Subtle high-impact beat micro-jitter on peak spikes only
        float spike = ParadoxSpectacleMath.glitchSpike(elapsed, castTicks, attackTicks);
        if (spike > 0.72F && elapsed >= castTicks) {
            float amt = (spike - 0.72F) * 3.1F * distFactor;
            int seed = (int) Math.floor(elapsed * 4.0F);
            float yawJ = (ParadoxSpectacleMath.hash01(seed * 313 + 7) - 0.5F) * 2.0F * amt;
            float pitchJ = (ParadoxSpectacleMath.hash01(seed * 977 + 19) - 0.5F) * 1.4F * amt;
            event.setYaw(event.getYaw() + yawJ);
            event.setPitch(event.getPitch() + pitchJ);
        }
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (startTick < 0L) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float elapsed = (float) (minecraft.level.getGameTime() - startTick) + partialTick;
        int total = castTicks + attackTicks;
        if (elapsed < 0.0F || elapsed >= total) {
            return;
        }

        double dist = minecraft.player.position().distanceTo(Vec3.atCenterOf(origin));
        float distFactor = ParadoxSpectacleMath.distanceFactor(dist);
        if (distFactor <= 0.01F) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        Font font = minecraft.font;
        float spike = ParadoxSpectacleMath.glitchSpike(elapsed, castTicks, attackTicks);
        int stage = ParadoxSpectacleMath.stageForTick(elapsed, castTicks, attackTicks);
        float attackAge = elapsed - castTicks;

        // 1. Chromatic edge split vignette & CRT scanlines
        renderChromaticVignetteAndScanlines(graphics, width, height, elapsed, spike, distFactor);

        // 2. Decaying trail-burn shred bars (Remanence + Home.jsx inspired)
        renderTrailBurnBars(graphics, width, height, spike, distFactor);

        // 3. Cascading ASCII matrix streams on left/right margins (center ~64% clear!)
        renderAsciiMargins(graphics, font, width, height, elapsed, spike, distFactor);

        // 4. Konami Virus [ KERNEL PANIC // ITS.SYS ] terminal & FF Summon Title Banner
        renderKernelPanicTerminal(graphics, font, stage, elapsed, spike, distFactor);
        if (attackAge >= 0.0F && attackAge <= 56.0F) {
            renderSummonTitleBanner(graphics, font, width, attackAge, spike, distFactor);
        }

        // 5. Mortal Kombat-style "MEOWSTY!!" Dorito corner popup with RGB trail-burn ghosts
        float toasty = ParadoxSpectacleMath.toastyProgress(elapsed, castTicks);
        if (toasty > 0.01F) {
            renderMeowstyPopup(graphics, font, width, height, elapsed, toasty, distFactor);
        }

        // 6. Brief cyan-white reality-snap flash at climax (attackAge == 82)
        float flashAlpha = ParadoxSpectacleMath.climaxFlashAlpha(elapsed, castTicks, distFactor);
        if (flashAlpha > 0.005F) {
            int a = Mth.clamp((int) (flashAlpha * 255.0F), 0, 220);
            graphics.fill(0, 0, width, height, (a << 24) | 0xE6FCFF);
        }
    }

    private static void renderChromaticVignetteAndScanlines(
            GuiGraphics graphics, int width, int height, float elapsed, float spike, float distFactor
    ) {
        int edgeW = Math.max(14, (int) (width * (0.045F + spike * 0.045F)));
        int edgeA = Mth.clamp((int) ((28.0F + spike * 68.0F) * distFactor), 0, 120);
        if (edgeA > 2) {
            graphics.fill(0, 0, edgeW, height, (edgeA << 24) | 0xFF0055);
            graphics.fill(width - edgeW, 0, width, height, (edgeA << 24) | 0x00F0FF);
            int topH = Math.max(4, height / 28);
            graphics.fill(0, 0, width, topH, ((edgeA / 2) << 24) | 0x1A002A);
            graphics.fill(0, height - topH, width, height, ((edgeA / 2) << 24) | 0x001E28);
        }

        // Subtle CRT horizontal scanlines
        int scanA = Mth.clamp((int) ((10.0F + spike * 26.0F) * distFactor), 0, 46);
        if (scanA > 2) {
            int step = spike > 0.65F ? 3 : 5;
            int offset = ((int) (elapsed * 1.5F)) % step;
            int scanColor = (scanA << 24) | 0x000000;
            for (int y = offset; y < height; y += step) {
                graphics.fill(0, y, width, y + 1, scanColor);
            }
        }
    }

    private static void renderTrailBurnBars(
            GuiGraphics graphics, int width, int height, float spike, float distFactor
    ) {
        for (TrailBar bar : TRAIL_BARS) {
            float lifeFrac = bar.life / (float) bar.maxLife;
            int a = Mth.clamp((int) (lifeFrac * (52.0F + spike * 42.0F) * distFactor), 0, 105);
            if (a <= 2) {
                continue;
            }
            int x0 = (int) (bar.xFrac * width);
            int x1 = Math.min(width, (int) ((bar.xFrac + bar.wFrac) * width));
            int y0 = (int) (bar.yFrac * height);
            int y1 = Math.min(height, y0 + Math.max(1, (int) (bar.hFrac * height)));
            graphics.fill(x0, y0, x1, y1, (a << 24) | bar.rgb);
        }
    }

    private static void renderAsciiMargins(
            GuiGraphics graphics, Font font, int width, int height, float elapsed, float spike, float distFactor
    ) {
        int marginW = Math.max(48, (int) (width * 0.175F));
        int colStep = 14;
        int rowStep = 11;
        int maxRows = Math.min(28, height / rowStep);
        String glyphs = ParadoxSpectacleMath.ASCII_GLYPHS;
        int glyphLen = glyphs.length();

        for (int side = 0; side < 2; side++) {
            int startX = side == 0 ? 6 : width - marginW + 4;
            int cols = Math.max(2, marginW / colStep);
            for (int c = 0; c < cols; c++) {
                int x = startX + c * colStep;
                if (side == 0 && x > marginW - 10) continue;
                if (side == 1 && x < width - marginW) continue;

                int laneSeed = (side * 31 + c * 17) + 11;
                float speed = 0.65F + ParadoxSpectacleMath.hash01(laneSeed * 97) * 1.15F;
                int headRow = Math.floorMod((int) (elapsed * speed + laneSeed * 3), Math.max(1, maxRows + 8)) - 4;

                // Occasional hex token burst at the head on glitch spikes
                if (spike > 0.55F && c == 1 && headRow >= 2 && headRow < maxRows - 1) {
                    String token = HEX_TOKENS[Math.floorMod((int) elapsed + side * 3, HEX_TOKENS.length)];
                    int ta = Mth.clamp((int) (175.0F * distFactor), 0, 220);
                    int tx = side == 0 ? 8 : Math.max(4, width - font.width(token) - 8);
                    graphics.drawString(font, token, tx, headRow * rowStep, (ta << 24) | 0xFF2BD6, false);
                }

                for (int trail = 0; trail < 6; trail++) {
                    int row = headRow - trail;
                    if (row < 0 || row >= maxRows) continue;
                    float fade = (1.0F - trail / 6.0F);
                    int a = Mth.clamp((int) (fade * (92.0F + spike * 95.0F) * distFactor), 0, 225);
                    if (a <= 12) continue;

                    int gIdx = Math.floorMod((int) (elapsed * 0.9F) + row * 7 + laneSeed * 13, glyphLen);
                    String ch = String.valueOf(glyphs.charAt(gIdx));
                    int rgb = trail == 0 ? 0xEAFCFF
                            : (side == 0 ? (c % 2 == 0 ? 0x39FF88 : 0x00F5FF) : (c % 2 == 0 ? 0x00F5FF : 0xFF2BD6));
                    graphics.drawString(font, ch, x, row * rowStep, (a << 24) | rgb, false);
                }
            }
        }
    }

    private static void renderKernelPanicTerminal(
            GuiGraphics graphics, Font font, int stage, float elapsed, float spike, float distFactor
    ) {
        String status;
        String line2;
        String line3;
        int accentRgb;

        switch (stage) {
            case ParadoxSpectacleMath.STAGE_BREACH -> {
                status = "UNAUTHORIZED INPUT ACCEPTED";
                line2 = "> hooking reality.jar";
                line3 = "> loading dorito.exe";
                accentRgb = 0x00F5FF;
            }
            case ParadoxSpectacleMath.STAGE_TAKEOVER -> {
                status = "ITS_ROOT OVERRIDDEN // PARADOX ONLINE";
                line2 = "> deleting terrain.normals";
                line3 = "> reality checksum mismatch";
                accentRgb = 0xFF2BD6;
            }
            case ParadoxSpectacleMath.STAGE_COLLAPSE -> {
                status = "STRUCTURAL INTEGRITY: 03%";
                line2 = "> CHROMA OVERFLOW // 0xD0R1T0";
                line3 = "> FATAL: GOOD BOY IN CONTROL";
                accentRgb = 0xFF2A55;
            }
            default -> {
                status = "PURGING ANOMALY // REBUILDING WORLD";
                line2 = "> checksum restored [OK]";
                line3 = "> closing rift...";
                accentRgb = 0x39FF88;
            }
        }

        int jx = spike > 0.78F ? (Math.floorMod((int) (elapsed * 7), 5) - 2) : 0;
        int jy = spike > 0.85F ? (Math.floorMod((int) (elapsed * 11), 3) - 1) : 0;
        int x = 10 + jx;
        int y = 10 + jy;
        int w = 216;
        int h = 48;

        int bgA = Mth.clamp((int) (145.0F * distFactor), 0, 175);
        int txtA = Mth.clamp((int) (235.0F * distFactor), 0, 255);
        if (txtA <= 16) {
            return;
        }

        graphics.fill(x, y, x + w, y + h, (bgA << 24) | 0x070411);
        graphics.fill(x, y, x + w, y + 1, (txtA << 24) | accentRgb);
        graphics.fill(x, y + h - 1, x + w, y + h, (txtA << 24) | accentRgb);
        graphics.fill(x, y, x + 2, y + h, (txtA << 24) | accentRgb);

        graphics.drawString(font, "[ KERNEL PANIC // ITS.SYS ]", x + 7, y + 5, (txtA << 24) | accentRgb, false);
        graphics.drawString(font, status, x + 7, y + 16, (txtA << 24) | 0xFFFFFF, false);
        graphics.drawString(font, line2, x + 7, y + 27, ((int) (txtA * 0.85F) << 24) | 0x9FF5FF, false);
        graphics.drawString(font, line3, x + 7, y + 36, ((int) (txtA * 0.78F) << 24) | 0x39FF88, false);
    }

    private static void renderSummonTitleBanner(
            GuiGraphics graphics, Font font, int width, float attackAge, float spike, float distFactor
    ) {
        float fadeIn = attackAge < 6.0F ? attackAge / 6.0F : 1.0F;
        float fadeOut = attackAge > 44.0F ? Mth.clamp((56.0F - attackAge) / 12.0F, 0.0F, 1.0F) : 1.0F;
        float env = fadeIn * fadeOut * distFactor;
        int alpha = Mth.clamp((int) (env * 245.0F), 0, 255);
        if (alpha <= 12) {
            return;
        }

        String title = "« PARADOX — REALITY BREACH »";
        int tw = font.width(title);
        int cx = width / 2;
        int y = 26;
        int split = 1 + (spike > 0.6F ? 2 : 0);

        graphics.fill(cx - tw / 2 - 14, y - 5, cx + tw / 2 + 14, y + 14, (Mth.clamp((int) (alpha * 0.55F), 0, 150) << 24) | 0x090315);
        graphics.fill(cx - tw / 2 - 14, y + 13, cx + tw / 2 + 14, y + 14, (alpha << 24) | 0x00F5FF);

        // 3-pass RGB chromatic text split
        graphics.drawString(font, title, cx - tw / 2 - split, y, ((int) (alpha * 0.72F) << 24) | 0x00F5FF, false);
        graphics.drawString(font, title, cx - tw / 2 + split, y, ((int) (alpha * 0.72F) << 24) | 0xFF0055, false);
        graphics.drawString(font, title, cx - tw / 2, y, (alpha << 24) | 0xFFFFFF, false);
    }

    private static void renderMeowstyPopup(
            GuiGraphics graphics, Font font, int width, int height, float elapsed, float toasty, float distFactor
    ) {
        int size = Mth.clamp((int) (height * 0.30F), 64, 108);
        float slideOffset = (1.0F - toasty) * (size + 36.0F);
        float cx = width - size * 0.52F + slideOffset * 0.85F;
        float cy = height - size * 0.48F + slideOffset * 0.65F;
        float bounceAngle = -14.0F + (float) Math.sin(elapsed * 0.85F) * 2.8F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 2 RGB chromatic trail-burn ghosts behind Dorito
        float ghostA = Mth.clamp(0.45F * toasty * distFactor, 0.0F, 0.55F);
        drawRotatedTexture(graphics, cx - 10.0F, cy + 4.0F, size, bounceAngle - 4.0F, 0.0F, 0.96F, 1.0F, ghostA);
        drawRotatedTexture(graphics, cx + 9.0F, cy - 3.0F, size, bounceAngle + 4.0F, 1.0F, 0.08F, 0.82F, ghostA);

        // Full-color unhinged cartoon Dorito!
        float mainA = Mth.clamp(toasty * distFactor * 1.15F, 0.0F, 1.0F);
        drawRotatedTexture(graphics, cx, cy, size, bounceAngle, 1.0F, 1.0F, 1.0F, mainA);

        // CRITICAL: Always restore shader color so HUD elements remain untinted!
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        // Arcade callout badge above Dorito's head
        String callout = "MEOWSTY!!";
        int cw = font.width(callout);
        int bx = Mth.clamp((int) (cx - cw * 0.5F - 6), 4, width - cw - 8);
        int by = Mth.clamp((int) (cy - size * 0.56F - 14), 4, height - 20);
        int ba = Mth.clamp((int) (toasty * distFactor * 255.0F), 0, 255);
        if (ba > 16) {
            graphics.fill(bx - 4, by - 3, bx + cw + 4, by + 11, ((int) (ba * 0.85F) << 24) | 0x160322);
            graphics.fill(bx - 4, by - 3, bx + cw + 4, by - 2, (ba << 24) | 0xFFE600);
            graphics.drawString(font, callout, bx - 1, by, ((int) (ba * 0.85F) << 24) | 0x00F5FF, false);
            graphics.drawString(font, callout, bx + 1, by, ((int) (ba * 0.85F) << 24) | 0xFF0055, false);
            graphics.drawString(font, callout, bx, by, (ba << 24) | 0xFFE838, false);
        }
    }

    private static void drawRotatedTexture(
            GuiGraphics graphics, float cx, float cy, int size, float angleDeg,
            float r, float g, float b, float a
    ) {
        RenderSystem.setShaderColor(r, g, b, a);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, cy, 0.0F);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(angleDeg));
        graphics.blit(PARADOX_TEXTURE, -size / 2, -size / 2, 0.0F, 0.0F, size, size, size, size);
        graphics.pose().popPose();
    }

    private static final class TrailBar {
        final float yFrac;
        final float hFrac;
        final float xFrac;
        final float wFrac;
        final int rgb;
        final int maxLife;
        int life;

        TrailBar(float yFrac, float hFrac, float xFrac, float wFrac, int rgb, int life, int maxLife) {
            this.yFrac = yFrac;
            this.hFrac = hFrac;
            this.xFrac = xFrac;
            this.wFrac = wFrac;
            this.rgb = rgb;
            this.life = life;
            this.maxLife = maxLife;
        }
    }
}
