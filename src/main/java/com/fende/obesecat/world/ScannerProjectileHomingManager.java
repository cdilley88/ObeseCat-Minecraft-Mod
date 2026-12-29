package com.fende.obesecat.world;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Universal homing assistance for projectiles fired by a player with a green
 * {@code LOCKED} target on their Scanner Dorito or Omni Visor.
 */
public final class ScannerProjectileHomingManager {
    private static final int MAX_TRACK_TICKS = 100;
    private static final double MAX_TURN_RADIANS = Math.toRadians(18.0D);
    private static final double MIN_LAUNCH_SPEED_SQR = 0.45D * 0.45D;

    private static final Map<UUID, TrackedProjectile> TRACKED = new HashMap<>();

    private ScannerProjectileHomingManager() {
    }

    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)
                || !(event.getEntity() instanceof Projectile projectile)
                || !(projectile.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        if (isIgnoredUtilityProjectile(projectile)) {
            return;
        }

        LivingEntity target = ScannerDoritoManager.getLockedTarget(player, ScannerLockState.MAX_LOCK_RANGE);
        if (target == null) {
            return;
        }

        Vec3 currentVel = projectile.getDeltaMovement();
        double speedSqr = currentVel.lengthSqr();
        if (speedSqr < MIN_LAUNCH_SPEED_SQR) {
            return;
        }

        double speed = Math.sqrt(speedSqr);
        Vec3 targetCenter = target.getBoundingBox().getCenter();
        Vec3 toTarget = targetCenter.subtract(projectile.position());
        double dist = toTarget.length();
        if (dist < 0.25D) {
            return;
        }

        Vec3 launchDir = toTarget.scale(1.0D / dist);
        if (!projectile.isNoGravity()) {
            double arcLift = Math.min(0.18D, dist * 0.008D);
            launchDir = launchDir.add(0.0D, arcLift, 0.0D).normalize();
        }
        projectile.setDeltaMovement(launchDir.scale(speed));
        projectile.hasImpulse = true;
        projectile.hurtMarked = true;

        TRACKED.put(projectile.getUUID(), new TrackedProjectile(
                serverLevel,
                projectile.getUUID(),
                target.getUUID(),
                dist * dist
        ));
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || TRACKED.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<UUID, TrackedProjectile>> iterator = TRACKED.entrySet().iterator();
        while (iterator.hasNext()) {
            TrackedProjectile entry = iterator.next().getValue();
            if (entry.level != level) {
                continue;
            }

            entry.age++;
            if (entry.age > MAX_TRACK_TICKS) {
                iterator.remove();
                continue;
            }

            Entity projEntity = level.getEntity(entry.projectileId);
            Entity targetEntity = level.getEntity(entry.targetId);
            if (!(projEntity instanceof Projectile projectile)
                    || !projectile.isAlive()
                    || projectile.onGround()
                    || projectile.getDeltaMovement().lengthSqr() < 0.01D
                    || !(targetEntity instanceof LivingEntity target)
                    || !target.isAlive()) {
                iterator.remove();
                continue;
            }

            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(projectile.position());
            double distSqr = toTarget.lengthSqr();
            if (entry.minDistSqr < 1.5D && distSqr > entry.minDistSqr + 2.5D) {
                iterator.remove();
                continue;
            }
            if (distSqr < entry.minDistSqr) {
                entry.minDistSqr = distSqr;
            }

            Vec3 steered = ScannerLockState.steerVelocity(projectile.getDeltaMovement(), toTarget, MAX_TURN_RADIANS);
            projectile.setDeltaMovement(steered);
            projectile.hasImpulse = true;
            projectile.hurtMarked = true;
        }
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        TRACKED.values().removeIf(entry -> entry.level == level);
    }

    private static boolean isIgnoredUtilityProjectile(Projectile projectile) {
        if (projectile instanceof ThrownEnderpearl
                || projectile instanceof FishingHook
                || projectile instanceof ThrownExperienceBottle) {
            return true;
        }
        return projectile.getClass().getSimpleName().contains("C4");
    }

    private static final class TrackedProjectile {
        final ServerLevel level;
        final UUID projectileId;
        final UUID targetId;
        int age;
        double minDistSqr;

        TrackedProjectile(ServerLevel level, UUID projectileId, UUID targetId, double initialDistSqr) {
            this.level = level;
            this.projectileId = projectileId;
            this.targetId = targetId;
            this.minDistSqr = initialDistSqr;
        }
    }
}
