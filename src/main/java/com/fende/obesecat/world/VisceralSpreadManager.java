package com.fende.obesecat.world;

import com.fende.obesecat.block.VisceralVeinBlock;
import com.fende.obesecat.entity.TheCarver;
import com.fende.obesecat.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3f;

/**
 * Animated organic creeping bloom engine for the Visceral trait (Terraria Crimson–inspired).
 * Triggered by The Carver's defeat (with a sculk-to-visceral purge sweep) and by mob deaths near
 * a Visceral Catalyst. Safely protects all BlockEntities and non-natural player structures.
 */
public final class VisceralSpreadManager {
    public static final int CATALYST_LISTEN_RADIUS = 8;
    public static final int BOSS_BLOOM_CHARGE = 220;
    public static final int BOSS_PURGE_RADIUS = 10;

    private static final DustParticleOptions CRIMSON_MIST =
            new DustParticleOptions(new Vector3f(0.86F, 0.22F, 0.34F), 1.25F);
    private static final DustParticleOptions ARTERIAL_DARK =
            new DustParticleOptions(new Vector3f(0.45F, 0.06F, 0.14F), 1.15F);

    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final List<Bloom> ACTIVE_BLOOMS = LevelEffects.SERVER.createList(b -> b.level);

    private VisceralSpreadManager() {
    }

    public static int chargeForMobXp(int xpReward) {
        return Math.max(14, Math.min(96, xpReward * 4));
    }

    public static boolean isNaturalTerrainState(BlockState state) {
        if (state.isAir()
                || state.is(Blocks.SCULK_CATALYST)
                || state.is(ModBlocks.VISCERAL_CATALYST.get())
                || state.is(ModBlocks.DRACONIC_CATALYST.get())
                || state.is(ModBlocks.CYBERNETIC_CATALYST.get())) {
            return false;
        }
        return state.is(BlockTags.SCULK_REPLACEABLE)
                || state.is(Blocks.SCULK)
                || state.is(Blocks.SCULK_VEIN);
    }

    public static boolean canCorrupt(ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) != null) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getDestroySpeed(level, pos) < 0.0F) {
            return false;
        }
        return isNaturalTerrainState(state);
    }

    public static void triggerBossBloom(ServerLevel level, BlockPos deathPos) {
        level.playSound(null, deathPos, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 2.2F, 0.68F);
        level.sendParticles(CRIMSON_MIST,
                deathPos.getX() + 0.5D, deathPos.getY() + 0.8D, deathPos.getZ() + 0.5D,
                48, 2.2D, 0.8D, 2.2D, 0.08D);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                deathPos.getX() + 0.5D, deathPos.getY() + 1.0D, deathPos.getZ() + 0.5D,
                60, 2.6D, 1.2D, 2.6D, 0.05D);
        triggerBloom(level, deathPos, BOSS_BLOOM_CHARGE, true);
    }

    public static void triggerBloom(ServerLevel level, BlockPos center, int totalCharge, boolean purgeSculk) {
        int cursorCount = Math.max(4, Math.min(8, 3 + totalCharge / 36));
        int perCursor = Math.max(4, totalCharge / cursorCount);
        RandomSource rng = level.getRandom();
        List<Cursor> cursors = new ArrayList<>(cursorCount);
        for (int i = 0; i < cursorCount; i++) {
            BlockPos start = center.offset(rng.nextInt(3) - 1, 0, rng.nextInt(3) - 1);
            cursors.add(new Cursor(start, perCursor));
        }
        ACTIVE_BLOOMS.add(new Bloom(level, center.immutable(), cursors, purgeSculk));
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (entity instanceof Player || entity instanceof TheCarver) {
            return;
        }
        BlockPos deathPos = entity.blockPosition();
        BlockPos catalyst = findNearestCatalyst(level, deathPos);
        if (catalyst == null) {
            return;
        }
        int xp = Math.max(3, entity.getExperienceReward(level, event.getSource().getEntity()));
        int charge = chargeForMobXp(xp);

        level.playSound(null, catalyst, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 1.25F, 0.78F);
        level.sendParticles(CRIMSON_MIST,
                catalyst.getX() + 0.5D, catalyst.getY() + 1.15D, catalyst.getZ() + 0.5D,
                16, 0.35D, 0.35D, 0.35D, 0.05D);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                catalyst.getX() + 0.5D, catalyst.getY() + 1.2D, catalyst.getZ() + 0.5D,
                20, 0.5D, 0.4D, 0.5D, 0.04D);

        triggerBloom(level, catalyst, charge, false);
    }

    private static BlockPos findNearestCatalyst(ServerLevel level, BlockPos center) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int dx = -CATALYST_LISTEN_RADIUS; dx <= CATALYST_LISTEN_RADIUS; dx++) {
            for (int dz = -CATALYST_LISTEN_RADIUS; dz <= CATALYST_LISTEN_RADIUS; dz++) {
                if (dx * dx + dz * dz > CATALYST_LISTEN_RADIUS * CATALYST_LISTEN_RADIUS) continue;
                for (int dy = -4; dy <= 4; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(ModBlocks.VISCERAL_CATALYST.get())) {
                        double d = p.distSqr(center);
                        if (d < bestDistSq) {
                            bestDistSq = d;
                            best = p.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || ACTIVE_BLOOMS.isEmpty()) {
            return;
        }
        RandomSource rng = level.getRandom();
        for (Bloom bloom : List.copyOf(ACTIVE_BLOOMS)) {
            if (bloom.level != level) continue;
            bloom.ageTicks++;

            // Clean up any leftover vanilla sculk patches around The Carver's death site
            if (bloom.purgeSculk && (bloom.ageTicks == 15 || bloom.ageTicks == 30)) {
                purgeSculkInRadius(level, bloom.center, BOSS_PURGE_RADIUS);
            }

            for (Cursor cursor : List.copyOf(bloom.cursors)) {
                if (cursor.charge <= 0) {
                    bloom.cursors.remove(cursor);
                    continue;
                }
                stepCursor(level, cursor, bloom.center, rng);
            }

            if (bloom.cursors.isEmpty() && (!bloom.purgeSculk || bloom.ageTicks >= 32)) {
                ACTIVE_BLOOMS.remove(bloom);
            }
        }
    }

    private static void stepCursor(ServerLevel level, Cursor cursor, BlockPos center, RandomSource rng) {
        // Choose random outward-leaning step
        Direction dir = HORIZONTAL[rng.nextInt(HORIZONTAL.length)];
        BlockPos candidate = cursor.pos.relative(dir);
        if (candidate.distSqr(center) > (BOSS_PURGE_RADIUS + 2) * (BOSS_PURGE_RADIUS + 2)) {
            dir = HORIZONTAL[rng.nextInt(HORIZONTAL.length)];
            candidate = center.offset(rng.nextInt(5) - 2, 0, rng.nextInt(5) - 2);
        }

        // Hug slopes & ledges within -2..+2
        BlockPos surface = findSurface(level, candidate);
        if (surface == null) {
            cursor.charge -= 1;
            cursor.pos = candidate;
            return;
        }

        cursor.pos = surface;
        BlockState current = level.getBlockState(surface);
        if (canCorrupt(level, surface) && !current.is(Blocks.SCULK_VEIN)) {
            convertGroundToVisceralTissue(level, surface);
            if (rng.nextInt(3) == 0) {
                level.sendParticles(rng.nextBoolean() ? CRIMSON_MIST : ARTERIAL_DARK,
                        surface.getX() + 0.5D, surface.getY() + 1.08D, surface.getZ() + 0.5D,
                        2, 0.25D, 0.1D, 0.25D, 0.02D);
            }
            if (rng.nextInt(7) == 0) {
                level.playSound(null, surface, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS,
                        0.65F, 0.72F + rng.nextFloat() * 0.20F);
            }
            // Coat exposed fringe edges with clinging Visceral Veins
            spreadFringeVeins(level, surface, rng);
        } else {
            spreadFringeVeins(level, surface, rng);
        }

        cursor.charge -= 1;
    }

    private static BlockPos findSurface(ServerLevel level, BlockPos base) {
        for (int dy = 2; dy >= -2; dy--) {
            BlockPos p = base.above(dy);
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && !s.is(Blocks.SCULK_VEIN) && !s.is(ModBlocks.VISCERAL_VEIN.get())
                    && s.isSolidRender(level, p)) {
                BlockState above = level.getBlockState(p.above());
                if (above.isAir() || above.is(Blocks.SCULK_VEIN) || above.is(ModBlocks.VISCERAL_VEIN.get())
                        || above.is(BlockTags.SAPLINGS)) {
                    return p;
                }
            }
        }
        return null;
    }

    private static void spreadFringeVeins(ServerLevel level, BlockPos tissuePos, RandomSource rng) {
        for (Direction dir : HORIZONTAL) {
            if (rng.nextFloat() > 0.52F) continue;
            BlockPos neighborGround = tissuePos.relative(dir);
            if (!canCorrupt(level, neighborGround)) continue;
            if (!level.getBlockState(neighborGround).isSolidRender(level, neighborGround)) continue;

            BlockPos veinPos = neighborGround.above();
            BlockState existing = level.getBlockState(veinPos);
            if (existing.is(BlockTags.SAPLINGS) && !existing.is(ModBlocks.VISCERAL_SAPLING.get())) {
                convertGroundToVisceralTissue(level, neighborGround);
                continue;
            }
            if (existing.isAir() || existing.is(Blocks.SCULK_VEIN)) {
                BlockState veinState = VisceralVeinBlock.withFace(
                        ModBlocks.VISCERAL_VEIN.get().defaultBlockState(), Direction.DOWN);
                level.setBlock(veinPos, veinState, 3);
            } else if (existing.is(ModBlocks.VISCERAL_VEIN.get())) {
                level.setBlock(veinPos, VisceralVeinBlock.withFace(existing, Direction.DOWN), 3);
            }
        }
    }

    private static void purgeSculkInRadius(ServerLevel level, BlockPos center, int radius) {
        int rSq = radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > rSq) continue;
                for (int dy = -3; dy <= 3; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (level.getBlockEntity(p) != null) continue;
                    BlockState s = level.getBlockState(p);
                    if (s.is(Blocks.SCULK)) {
                        convertGroundToVisceralTissue(level, p);
                    } else if (s.is(Blocks.SCULK_VEIN)) {
                        BlockState replaced = ModBlocks.VISCERAL_VEIN.get().defaultBlockState();
                        for (Direction d : Direction.values()) {
                            var prop = MultifaceBlock.getFaceProperty(d);
                            if (s.hasProperty(prop) && s.getValue(prop)) {
                                replaced = replaced.setValue(prop, Boolean.TRUE);
                            }
                        }
                        level.setBlock(p, replaced, 3);
                    }
                }
            }
        }
    }

    private static void convertGroundToVisceralTissue(ServerLevel level, BlockPos groundPos) {
        BlockPos above = groundPos.above();
        BlockState aboveState = level.getBlockState(above);
        boolean convertSapling = aboveState.is(BlockTags.SAPLINGS) && !aboveState.is(ModBlocks.VISCERAL_SAPLING.get());

        if (convertSapling) {
            // Use flag 2 (sync without neighbor updates) so vanilla saplings don't pop off before mutation.
            level.setBlock(groundPos, ModBlocks.VISCERAL_TISSUE.get().defaultBlockState(), 2);
            level.setBlock(above, ModBlocks.VISCERAL_SAPLING.get().defaultBlockState(), 3);
            level.blockUpdated(groundPos, ModBlocks.VISCERAL_TISSUE.get());
            level.playSound(null, above, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0F, 1.18F);
            level.sendParticles(CRIMSON_MIST,
                    above.getX() + 0.5D, above.getY() + 0.5D, above.getZ() + 0.5D,
                    14, 0.3D, 0.35D, 0.3D, 0.04D);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                    above.getX() + 0.5D, above.getY() + 0.6D, above.getZ() + 0.5D,
                    18, 0.4D, 0.4D, 0.4D, 0.03D);
        } else {
            level.setBlock(groundPos, ModBlocks.VISCERAL_TISSUE.get().defaultBlockState(), 3);
            if (aboveState.is(Blocks.SCULK_VEIN)) {
                level.setBlock(above, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static final class Cursor {
        BlockPos pos;
        int charge;

        Cursor(BlockPos pos, int charge) {
            this.pos = pos;
            this.charge = charge;
        }
    }

    private static final class Bloom {
        final ServerLevel level;
        final BlockPos center;
        final List<Cursor> cursors;
        final boolean purgeSculk;
        int ageTicks = 0;

        Bloom(ServerLevel level, BlockPos center, List<Cursor> cursors, boolean purgeSculk) {
            this.level = level;
            this.center = center;
            this.cursors = cursors;
            this.purgeSculk = purgeSculk;
        }
    }
}
