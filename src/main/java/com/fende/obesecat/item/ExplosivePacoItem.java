package com.fende.obesecat.item;

import com.fende.obesecat.world.LevelEffects;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public class ExplosivePacoItem extends PacoItem {
    private static final double EXPLOSION_RANGE = 128.0D;
    private static final float EXPLOSION_POWER = 4.0F; // Standard TNT explosion power
    private static final double TNT_SURFACE_OFFSET = 0.0625D; // Matches vanilla PrimedTnt explosion origin offset
    private static final int BARK_TO_EXPLOSION_DELAY_TICKS = 15; // Short delay after the bark (0.75s)
    private static final int COOLDOWN_TICKS = 30; // 1.5 seconds

    private static final List<PendingExplosion> PENDING_EXPLOSIONS = LevelEffects.SERVER.createList(effect -> effect.level);

    public ExplosivePacoItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBarkEffect(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 detonationPos = resolveExplosionPos(serverLevel, player);
        if (detonationPos == null) {
            return;
        }

        scheduleDelayedExplosion(serverLevel, player, detonationPos, BARK_TO_EXPLOSION_DELAY_TICKS);
    }

    static Vec3 computeBlockFaceDetonationPos(BlockPos hitPos, Direction hitFace) {
        return Vec3.atCenterOf(hitPos).add(Vec3.atLowerCornerOf(hitFace.getNormal()).scale(0.5D + TNT_SURFACE_OFFSET));
    }

    static Vec3 computeOpenBlockDetonationPos(BlockPos pos) {
        return Vec3.atBottomCenterOf(pos).add(0.0D, TNT_SURFACE_OFFSET, 0.0D);
    }

    private Vec3 resolveExplosionPos(ServerLevel serverLevel, Player player) {
        HitResult hitResult = player.pick(EXPLOSION_RANGE, 1.0F, false);
        if (hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHit) {
            BlockPos hitPos = blockHit.getBlockPos();
            if (serverLevel.getBlockState(hitPos).getCollisionShape(serverLevel, hitPos).isEmpty()) {
                return computeOpenBlockDetonationPos(hitPos);
            }
            return computeBlockFaceDetonationPos(hitPos, blockHit.getDirection());
        }

        LivingEntity target = findTarget(player);
        if (target != null) {
            return target.position().add(0.0D, TNT_SURFACE_OFFSET, 0.0D);
        }

        BlockPos targetPos = resolveTargetPosition(player, EXPLOSION_RANGE);
        if (targetPos == null) {
            return null;
        }
        return computeOpenBlockDetonationPos(targetPos);
    }

    public static void scheduleDelayedExplosion(ServerLevel level, Player player, BlockPos pos, int delayTicks) {
        scheduleDelayedExplosion(level, player, computeOpenBlockDetonationPos(pos), delayTicks);
    }

    public static void scheduleDelayedExplosion(ServerLevel level, Player player, Vec3 pos, int delayTicks) {
        if (delayTicks <= 0) {
            level.explode(
                    player,
                    pos.x,
                    pos.y,
                    pos.z,
                    EXPLOSION_POWER,
                    Level.ExplosionInteraction.TNT
            );
            return;
        }

        // Prompt cues at target location: sound of TNT primed fuse hiss and smoke puff
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.2F);
        level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 8, 0.25D, 0.25D, 0.25D, 0.02D);

        PENDING_EXPLOSIONS.add(new PendingExplosion(level, player, pos, delayTicks));
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || PENDING_EXPLOSIONS.isEmpty()) {
            return;
        }

        Iterator<PendingExplosion> iterator = PENDING_EXPLOSIONS.iterator();
        while (iterator.hasNext()) {
            PendingExplosion pending = iterator.next();
            if (pending.level != level) {
                continue;
            }

            pending.delayTicks--;
            if (pending.delayTicks <= 0) {
                pending.level.explode(
                        pending.player,
                        pending.pos.x,
                        pending.pos.y,
                        pending.pos.z,
                        EXPLOSION_POWER,
                        Level.ExplosionInteraction.TNT
                );
                iterator.remove();
            }
        }
    }

    @Override
    protected double getRange() {
        return EXPLOSION_RANGE;
    }

    @Override
    protected int getBarkCooldownTicks() {
        return COOLDOWN_TICKS;
    }

    @Override
    protected String getCaptionKey() {
        return "item.obesecat.explosive_paco.caption";
    }

    private static final class PendingExplosion {
        private final ServerLevel level;
        private final Player player;
        private final Vec3 pos;
        private int delayTicks;

        private PendingExplosion(ServerLevel level, Player player, Vec3 pos, int delayTicks) {
            this.level = level;
            this.player = player;
            this.pos = pos;
            this.delayTicks = delayTicks;
        }
    }
}
