package com.fende.obesecat.world;

import com.fende.obesecat.item.OmniVisorDoritoItem;
import com.fende.obesecat.item.ScannerDoritoItem;
import com.fende.obesecat.network.ScannerLockPayload;
import com.fende.obesecat.network.ScannerOverlayPayload;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ScannerDoritoManager {
    private static final double STICKY_CONE_COS = Math.cos(Math.toRadians(45.0D)); // ~0.707
    private static final double STICKY_CLOSE_RANGE_SQR = 16.0D; // 4.0 blocks

    private static final Map<UUID, Boolean> LAST_ACTIVE_STATE = new HashMap<>();
    private static final Map<UUID, ScannerLockState.Tracker> LOCK_TRACKERS = new HashMap<>();
    private static final Map<UUID, LastSyncedLock> LAST_SYNCED_LOCKS = new HashMap<>();

    private static volatile BiFunction<Player, Double, LivingEntity> clientLockedTargetSupplier =
            (player, maxRange) -> null;

    private ScannerDoritoManager() {
    }

    public static void setClientLockedTargetSupplier(BiFunction<Player, Double, LivingEntity> supplier) {
        clientLockedTargetSupplier = Objects.requireNonNull(supplier, "supplier");
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        long gameTime = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            boolean active = hasActiveScannerDorito(player);
            syncOverlayState(player, active);
            updatePlayerLock(level, player, active, gameTime);
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        LAST_ACTIVE_STATE.remove(id);
        LOCK_TRACKERS.remove(id);
        LAST_SYNCED_LOCKS.remove(id);
        clearPersistentLock(event.getEntity());
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            UUID id = player.getUUID();
            LOCK_TRACKERS.remove(id);
            LAST_SYNCED_LOCKS.remove(id);
            clearPersistentLock(player);
        }
    }

    /**
     * Returns the player's currently green-{@code LOCKED} target if within {@code maxRange},
     * or {@code null} if inactive, still acquiring, dead, or out of range.
     */
    @Nullable
    public static LivingEntity getLockedTarget(@Nullable Player player, double maxRange) {
        if (player == null) {
            return null;
        }
        if (player.level().isClientSide()) {
            return clientLockedTargetSupplier.apply(player, maxRange);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return null;
        }
        ScannerLockState.Tracker tracker = LOCK_TRACKERS.get(serverPlayer.getUUID());
        if (tracker == null || !tracker.isLocked() || tracker.targetId() == null) {
            return null;
        }
        Entity entity = serverPlayer.serverLevel().getEntity(tracker.targetId());
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living == serverPlayer) {
            return null;
        }
        if (serverPlayer.distanceToSqr(living) > maxRange * maxRange) {
            return null;
        }
        return living;
    }

    public static boolean hasClearLineOfSight(Player player, LivingEntity target) {
        Vec3 eyePos = player.getEyePosition();
        BlockHitResult eyeHit = player.level().clip(new ClipContext(
                eyePos,
                target.getEyePosition(),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));
        if (eyeHit.getType() == HitResult.Type.MISS) {
            return true;
        }
        BlockHitResult centerHit = player.level().clip(new ClipContext(
                eyePos,
                target.getBoundingBox().getCenter(),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));
        return centerHit.getType() == HitResult.Type.MISS;
    }

    private static void updatePlayerLock(ServerLevel level, ServerPlayer player, boolean active, long gameTime) {
        UUID playerId = player.getUUID();
        ScannerLockState.Tracker tracker = LOCK_TRACKERS.computeIfAbsent(playerId, ignored -> new ScannerLockState.Tracker());

        if (!active) {
            tracker.reset();
            clearPersistentLock(player);
            syncLockPayload(player, -1, 0, false, true);
            return;
        }

        LivingEntity crosshairCandidate = findAcquireCandidate(player, ScannerLockState.MAX_LOCK_RANGE);
        UUID candidateId = crosshairCandidate != null ? crosshairCandidate.getUUID() : null;

        boolean currentValidAndSticky = false;
        boolean currentHasLos = false;
        if (tracker.targetId() != null) {
            Entity existing = level.getEntity(tracker.targetId());
            if (existing instanceof LivingEntity living && isValidLockTarget(player, living)) {
                double distSqr = player.distanceToSqr(living);
                if (distSqr <= ScannerLockState.MAX_LOCK_RANGE * ScannerLockState.MAX_LOCK_RANGE) {
                    currentHasLos = hasClearLineOfSight(player, living);
                    if (distSqr <= STICKY_CLOSE_RANGE_SQR) {
                        currentValidAndSticky = true;
                    } else {
                        Vec3 toTarget = living.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize();
                        currentValidAndSticky = player.getViewVector(1.0F).normalize().dot(toTarget) >= STICKY_CONE_COS;
                    }
                }
            }
        }

        tracker.step(candidateId, currentValidAndSticky, currentHasLos);

        LivingEntity trackedEntity = null;
        if (tracker.targetId() != null) {
            Entity entity = level.getEntity(tracker.targetId());
            if (entity instanceof LivingEntity living && living.isAlive()) {
                trackedEntity = living;
            }
        }

        if (tracker.isLocked() && trackedEntity != null) {
            CompoundTag data = player.getPersistentData();
            data.putUUID(ScannerLockState.PERSISTENT_LOCK_UUID_KEY, trackedEntity.getUUID());
            data.putLong(ScannerLockState.PERSISTENT_LOCK_TICK_KEY, gameTime);
        } else {
            clearPersistentLock(player);
        }

        int entityId = trackedEntity != null ? trackedEntity.getId() : -1;
        syncLockPayload(player, entityId, tracker.lockTicks(), tracker.isLocked(), false);
    }

    private static void syncLockPayload(ServerPlayer player, int entityId, int lockTicks, boolean locked, boolean forceClear) {
        UUID playerId = player.getUUID();
        LastSyncedLock prev = LAST_SYNCED_LOCKS.get(playerId);
        if (prev == null) {
            if (entityId == -1 && !locked && !forceClear) {
                LAST_SYNCED_LOCKS.put(playerId, new LastSyncedLock(-1, 0, false));
                return;
            }
        } else {
            boolean stateChanged = prev.entityId != entityId || prev.locked != locked;
            boolean acquireProgressed = !locked && entityId != -1 && prev.lockTicks != lockTicks
                    && (lockTicks == 1 || lockTicks % 2 == 0 || lockTicks == ScannerLockState.LOCK_REQUIRED_TICKS);
            if (!stateChanged && !acquireProgressed) {
                return;
            }
        }
        LAST_SYNCED_LOCKS.put(playerId, new LastSyncedLock(entityId, lockTicks, locked));
        PacketDistributor.sendToPlayer(player, new ScannerLockPayload(
                entityId,
                lockTicks,
                ScannerLockState.LOCK_REQUIRED_TICKS,
                locked
        ));
    }

    private static void clearPersistentLock(Player player) {
        CompoundTag data = player.getPersistentData();
        data.remove(ScannerLockState.PERSISTENT_LOCK_UUID_KEY);
        data.remove(ScannerLockState.PERSISTENT_LOCK_TICK_KEY);
    }

    @Nullable
    private static LivingEntity findAcquireCandidate(ServerPlayer player, double maxDistance) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 viewVec = player.getViewVector(1.0F).normalize();
        Vec3 reachVec = eyePos.add(viewVec.scale(maxDistance));
        AABB searchBox = player.getBoundingBox().expandTowards(viewVec.scale(maxDistance)).inflate(4.0D);

        LivingEntity bestEntity = null;
        double bestDistSq = maxDistance * maxDistance;

        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> isValidLockTarget(player, e)
        )) {
            AABB entityBb = entity.getBoundingBox().inflate(0.5D);
            Optional<Vec3> hit = entityBb.clip(eyePos, reachVec);
            double candidateDistSq = -1.0D;
            if (hit.isPresent()) {
                candidateDistSq = eyePos.distanceToSqr(hit.get());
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
                            candidateDistSq = dist * dist;
                        }
                    }
                }
            }

            if (candidateDistSq >= 0.0D && candidateDistSq < bestDistSq && hasClearLineOfSight(player, entity)) {
                bestDistSq = candidateDistSq;
                bestEntity = entity;
            }
        }
        return bestEntity;
    }

    private static boolean isValidLockTarget(ServerPlayer player, LivingEntity entity) {
        if (entity == player || !entity.isAlive() || entity.isSpectator() || !entity.isPickable() || entity.isInvisibleTo(player)) {
            return false;
        }
        if (entity instanceof TamableAnimal tamable && tamable.isOwnedBy(player)) {
            return false;
        }
        return true;
    }

    private static void syncOverlayState(ServerPlayer player, boolean active) {
        Boolean previous = LAST_ACTIVE_STATE.get(player.getUUID());
        if (previous == null || previous != active) {
            LAST_ACTIVE_STATE.put(player.getUUID(), active);
            PacketDistributor.sendToPlayer(player, new ScannerOverlayPayload(active));
        }
    }

    private static boolean hasActiveScannerDorito(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (isActiveScanner(inventory.getItem(slot))) {
                return true;
            }
        }

        return hasActiveCurioScanner(player);
    }

    private static boolean isActiveScanner(ItemStack stack) {
        return (stack.getItem() instanceof ScannerDoritoItem && ScannerDoritoItem.isActive(stack))
                || (stack.getItem() instanceof OmniVisorDoritoItem && OmniVisorDoritoItem.isActive(stack));
    }

    private static boolean hasActiveCurioScanner(ServerPlayer player) {
        if (!ModList.get().isLoaded("curios")) {
            return false;
        }

        try {
            Class<?> curiosApi = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getCuriosInventory = curiosApi.getMethod("getCuriosInventory", LivingEntity.class);
            Object result = getCuriosInventory.invoke(null, player);
            Object curiosHandler = unwrapOptionalLike(result);
            if (curiosHandler == null) {
                return false;
            }

            Method getEquippedCurios = curiosHandler.getClass().getMethod("getEquippedCurios");
            Object equippedCurios = getEquippedCurios.invoke(curiosHandler);
            return hasActiveStackInItemHandler(equippedCurios);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    private static Object unwrapOptionalLike(Object value) throws ReflectiveOperationException {
        if (value instanceof Optional<?> optional) {
            return optional.orElse(null);
        }
        if (value == null) {
            return null;
        }

        Method resolve = value.getClass().getMethod("resolve");
        Object resolved = resolve.invoke(value);
        if (resolved instanceof Optional<?> optional) {
            return optional.orElse(null);
        }

        return null;
    }

    private static boolean hasActiveStackInItemHandler(Object itemHandler) throws ReflectiveOperationException {
        if (itemHandler == null) {
            return false;
        }

        Method getSlots = itemHandler.getClass().getMethod("getSlots");
        Method getStackInSlot = itemHandler.getClass().getMethod("getStackInSlot", int.class);
        int slots = (Integer) getSlots.invoke(itemHandler);
        for (int slot = 0; slot < slots; slot++) {
            Object stack = getStackInSlot.invoke(itemHandler, slot);
            if (stack instanceof ItemStack itemStack && isActiveScanner(itemStack)) {
                return true;
            }
        }

        return false;
    }

    private record LastSyncedLock(int entityId, int lockTicks, boolean locked) {
    }
}
