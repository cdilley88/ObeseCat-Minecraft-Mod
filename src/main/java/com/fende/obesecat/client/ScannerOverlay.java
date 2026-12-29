package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ScannerOverlay {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "scanner_hud");
    private static boolean active = false;

    // Tactical Cyan / Red Acquiring / Green Locked Color Scheme
    private static final int COLOR_CYAN_BRIGHT = 0xFF00E5FF;
    private static final int COLOR_CYAN_DIM    = 0xFF00B0FF;
    private static final int COLOR_RED_LOCKING = 0xFFFF3333;
    private static final int COLOR_GREEN_LOCK  = 0xFF33FF66;
    private static final int BG_PANEL          = 0x88001824;
    private static final int BORDER_PANEL      = 0xAA00E5FF;

    private static int lockedEntityId = -1;
    private static int lockTicks = 0;
    private static int requiredTicks = 40;
    private static boolean locked = false;
    private static int lastChirpStage = 0;
    private static boolean wasLocked = false;

    @Nullable
    private static LivingEntity crosshairTarget = null;

    private ScannerOverlay() {
    }

    public static void setActive(boolean enabled) {
        active = enabled;
        if (!enabled) {
            resetLockState();
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static void updateLockState(int entityId, int ticks, int required, boolean isLocked) {
        boolean entityChanged = entityId != lockedEntityId;
        lockedEntityId = entityId;
        lockTicks = Math.max(0, ticks);
        requiredTicks = Math.max(1, required);
        locked = isLocked && entityId >= 0;

        if (entityId < 0 || lockTicks == 0) {
            lastChirpStage = 0;
            wasLocked = false;
            return;
        }

        if (entityChanged && !locked) {
            lastChirpStage = 0;
            wasLocked = false;
        }

        Minecraft mc = Minecraft.getInstance();
        if (locked && !wasLocked) {
            wasLocked = true;
            lastChirpStage = 4;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.65F, 0.45F));
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.9F, 0.4F));
        } else if (!locked) {
            wasLocked = false;
            float progress = lockTicks / (float) requiredTicks;
            int stage = progress >= 0.75F ? 3 : (progress >= 0.5F ? 2 : (progress >= 0.25F ? 1 : 0));
            if (stage > lastChirpStage) {
                lastChirpStage = stage;
                float pitch = stage == 1 ? 1.2F : (stage == 2 ? 1.4F : 1.6F);
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), pitch, 0.28F));
            }
        }
    }

    private static void resetLockState() {
        lockedEntityId = -1;
        lockTicks = 0;
        requiredTicks = 40;
        locked = false;
        lastChirpStage = 0;
        wasLocked = false;
        crosshairTarget = null;
    }

    @Nullable
    public static LivingEntity getCrosshairTarget() {
        return crosshairTarget;
    }

    @Nullable
    public static LivingEntity getLockedTarget(@Nullable Player player, double maxRange) {
        if (!active || !locked || lockedEntityId < 0 || player == null) {
            return null;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        Entity entity = mc.level.getEntity(lockedEntityId);
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living == player) {
            return null;
        }
        if (player.distanceToSqr(living) > maxRange * maxRange) {
            return null;
        }
        return living;
    }

    public static boolean isEntityLocked(LivingEntity entity) {
        return active && locked && entity != null && entity.getId() == lockedEntityId;
    }

    public static boolean isEntityAcquiring(LivingEntity entity) {
        return active && !locked && lockTicks > 0 && entity != null && entity.getId() == lockedEntityId;
    }

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        if (!active) {
            crosshairTarget = null;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            crosshairTarget = null;
            return;
        }

        int width = guiGraphics.guiWidth();
        int height = guiGraphics.guiHeight();

        // 1. Scan for nearby living entities within 64 blocks
        AABB scanArea = mc.player.getBoundingBox().inflate(64.0D);
        List<LivingEntity> nearby = mc.level.getEntitiesOfClass(LivingEntity.class, scanArea, e -> e != mc.player && e.isAlive());
        int hostiles = 0;
        int passives = 0;
        for (LivingEntity e : nearby) {
            if (e instanceof Enemy) {
                hostiles++;
            } else {
                passives++;
            }
        }

        // 2. Render Top-Left Cyan Scanner Radar Panel
        int px = 16;
        int py = (NightVisionOverlay.isActive() ? 26 : 12) + (TelemetryOverlay.isActive() ? 54 : 0);
        int panelW = 164;
        int panelH = 24;

        guiGraphics.fill(px - 4, py - 4, px + panelW, py + panelH, BG_PANEL);
        guiGraphics.fill(px - 4, py - 4, px + panelW, py - 3, BORDER_PANEL);
        guiGraphics.fill(px - 4, py + panelH - 1, px + panelW, py + panelH, BORDER_PANEL);
        guiGraphics.fill(px - 4, py - 4, px - 3, py + panelH, BORDER_PANEL);

        guiGraphics.drawString(mc.font, "§b[✦] SCANNER // 360° LIFE-FORM RADAR", px, py, COLOR_CYAN_BRIGHT, false);
        String countStr = String.format("HOSTILES: §c%d  §7|  PASSIVES: §a%d  §7(64m)", hostiles, passives);
        guiGraphics.drawString(mc.font, countStr, px, py + 11, COLOR_CYAN_DIM, false);

        // 3. Prefer server-synced acquiring/locked target; fall back to visual crosshair scan
        LivingEntity syncedTarget = null;
        if (lockedEntityId >= 0) {
            Entity entity = mc.level.getEntity(lockedEntityId);
            if (entity instanceof LivingEntity living && living.isAlive() && living != mc.player) {
                syncedTarget = living;
            }
        }
        crosshairTarget = syncedTarget != null ? syncedTarget : findCrosshairTarget(mc, 64.0D);

        // 4. Center Aiming Reticle & Target Lock-On Indicator
        if (crosshairTarget != null) {
            boolean targetIsLocked = syncedTarget != null && locked;
            boolean targetIsAcquiring = syncedTarget != null && !locked && lockTicks > 0;
            renderTargetLock(guiGraphics, mc, crosshairTarget, width / 2, height / 2, targetIsLocked, targetIsAcquiring);
        }
    }

    public static LivingEntity findCrosshairTarget(Minecraft mc, double maxDistance) {
        if (mc.player == null || mc.level == null) return null;

        Vec3 eyePos = mc.player.getEyePosition(1.0F);
        Vec3 viewVec = mc.player.getViewVector(1.0F);
        Vec3 reachVec = eyePos.add(viewVec.scale(maxDistance));

        AABB searchBox = mc.player.getBoundingBox().expandTowards(viewVec.scale(maxDistance)).inflate(4.0D);

        LivingEntity bestEntity = null;
        double bestDistSq = maxDistance * maxDistance;

        for (LivingEntity entity : mc.level.getEntitiesOfClass(LivingEntity.class, searchBox, e -> e != mc.player && e.isAlive() && !e.isInvisibleTo(mc.player))) {
            AABB entityBb = entity.getBoundingBox().inflate(0.5D);
            java.util.Optional<Vec3> hit = entityBb.clip(eyePos, reachVec);
            if (hit.isPresent()) {
                double distSq = eyePos.distanceToSqr(hit.get());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestEntity = entity;
                }
            } else {
                Vec3 toEntity = entity.getEyePosition().subtract(eyePos);
                double dist = toEntity.length();
                if (dist <= maxDistance && dist > 1.0D) {
                    double projDot = toEntity.dot(viewVec);
                    if (projDot > 0.0D) {
                        Vec3 proj = eyePos.add(viewVec.scale(projDot));
                        double distFromRay = entity.getEyePosition().distanceTo(proj);
                        double tolerance = Math.max(1.2D, dist * 0.06D);
                        if (distFromRay < tolerance) {
                            double distSq = dist * dist;
                            if (distSq < bestDistSq) {
                                bestDistSq = distSq;
                                bestEntity = entity;
                            }
                        }
                    }
                }
            }
        }
        return bestEntity;
    }

    private static void renderTargetLock(
            GuiGraphics guiGraphics,
            Minecraft mc,
            LivingEntity target,
            int cx,
            int cy,
            boolean targetIsLocked,
            boolean targetIsAcquiring
    ) {
        int dist = (int) mc.player.distanceTo(target);
        float hp = target.getHealth();
        float maxHp = target.getMaxHealth();
        int armor = target.getArmorValue();
        String name = target.getDisplayName().getString();
        float progress = Mth.clamp(lockTicks / (float) Math.max(1, requiredTicks), 0.0F, 1.0F);

        int boxColor;
        int bracketSize;
        String lockHeader;
        String lockStats;

        if (targetIsLocked) {
            boxColor = COLOR_GREEN_LOCK;
            bracketSize = 14;
            lockHeader = String.format("§a▶ LOCKED: §f%s §7[%dm] §a◀", name, dist);
            lockStats = String.format("%s §f%.0f§7/§a%.0f", buildHealthBar(hp, maxHp), hp, maxHp);
            if (armor > 0) {
                lockStats += "  §b🛡 " + armor;
            }
        } else if (targetIsAcquiring) {
            boxColor = COLOR_RED_LOCKING;
            bracketSize = Math.round(Mth.lerp(progress, 22.0F, 14.0F));
            int pct = Math.round(progress * 100.0F);
            lockHeader = String.format("§c▶ ACQUIRING: §f%s §7[%dm] §c◀", name, dist);
            lockStats = String.format("%s §c%d%%", buildLockBar(progress), pct);
        } else {
            boxColor = COLOR_CYAN_BRIGHT;
            bracketSize = 18;
            lockHeader = String.format("§b▶ SCAN: §f%s §7[%dm] §b◀", name, dist);
            lockStats = String.format("%s §f%.0f§7/§a%.0f", buildHealthBar(hp, maxHp), hp, maxHp);
            if (armor > 0) {
                lockStats += "  §b🛡 " + armor;
            }
        }

        // Corner brackets closing inward as lock progresses
        int s = bracketSize;
        // Top-left
        guiGraphics.fill(cx - s, cy - s, cx - s + 6, cy - s + 1, boxColor);
        guiGraphics.fill(cx - s, cy - s, cx - s + 1, cy - s + 6, boxColor);
        // Top-right
        guiGraphics.fill(cx + s - 6, cy - s, cx + s, cy - s + 1, boxColor);
        guiGraphics.fill(cx + s - 1, cy - s, cx + s, cy - s + 6, boxColor);
        // Bottom-left
        guiGraphics.fill(cx - s, cy + s - 1, cx - s + 6, cy + s, boxColor);
        guiGraphics.fill(cx - s, cy + s - 6, cx - s + 1, cy + s, boxColor);
        // Bottom-right
        guiGraphics.fill(cx + s - 6, cy + s - 1, cx + s, cy + s, boxColor);
        guiGraphics.fill(cx + s - 1, cy + s - 6, cx + s, cy + s, boxColor);

        // Center crosshair lock pip
        guiGraphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, boxColor);

        int tw1 = mc.font.width(lockHeader);
        int tw2 = mc.font.width(lockStats);
        int maxTw = Math.max(tw1, tw2);
        int lx = cx - maxTw / 2;
        int ly = cy + 22;

        guiGraphics.fill(lx - 6, ly - 3, lx + maxTw + 6, ly + 21, BG_PANEL);
        guiGraphics.fill(lx - 6, ly - 3, lx + maxTw + 6, ly - 2, boxColor);
        guiGraphics.fill(lx - 6, ly + 20, lx + maxTw + 6, ly + 21, boxColor);
        guiGraphics.fill(lx - 6, ly - 3, lx - 5, ly + 21, boxColor);
        guiGraphics.fill(lx + maxTw + 5, ly - 3, lx + maxTw + 6, ly + 21, boxColor);

        guiGraphics.drawString(mc.font, lockHeader, cx - tw1 / 2, ly, 0xFFFFFFFF, true);
        guiGraphics.drawString(mc.font, lockStats, cx - tw2 / 2, ly + 10, 0xFFFFFFFF, true);
    }

    private static String buildLockBar(float progress) {
        int totalSegments = 10;
        int filled = Math.max(0, Math.min(totalSegments, Math.round(progress * totalSegments)));
        StringBuilder sb = new StringBuilder("§c");
        for (int i = 0; i < totalSegments; i++) {
            sb.append(i < filled ? "█" : "§8░");
        }
        return sb.toString();
    }

    private static String buildHealthBar(float hp, float maxHp) {
        int totalSegments = 10;
        int filled = Math.max(0, Math.min(totalSegments, Math.round((hp / Math.max(1.0F, maxHp)) * totalSegments)));
        String color = (hp > maxHp * 0.5F) ? "§a" : ((hp > maxHp * 0.25F) ? "§e" : "§c");
        StringBuilder sb = new StringBuilder(color);
        for (int i = 0; i < totalSegments; i++) {
            if (i < filled) {
                sb.append("█");
            } else {
                sb.append("§8░");
            }
        }
        return sb.toString();
    }
}
