package com.fende.obesecat.world;

import com.fende.obesecat.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Procedural Gothic Ironwood Baobab tree generator for Draconic Saplings:
 * monumental bottle-thick vertical armored ironwood trunks, flared root buttresses,
 * strictly 6-connected crooked upturned limbs, and sparse foliage tufts seated on each limb tip.
 */
public final class DraconicTreeGrower {
    private DraconicTreeGrower() {
    }

    public record WoodPlacement(BlockPos pos, boolean barkAllSides, Direction.Axis axis, boolean force) {
    }

    public record LimbPlan(List<WoodPlacement> segments, double tuftRadius) {
    }

    public record TreePlan(int trunkHeight, List<WoodPlacement> trunk, List<LimbPlan> limbs,
                           @Nullable BlockPos centerTuftPos, double centerTuftRadius) {
    }

    @Nullable
    public static BlockPos findGiantOrigin(LevelReader level, BlockPos pos) {
        Block sapling = ModBlocks.DRACONIC_SAPLING.get();
        int[][] offsets = {{0, 0}, {-1, 0}, {0, -1}, {-1, -1}};
        for (int[] off : offsets) {
            BlockPos nw = pos.offset(off[0], 0, off[1]);
            if (level.getBlockState(nw).is(sapling)
                    && level.getBlockState(nw.east()).is(sapling)
                    && level.getBlockState(nw.south()).is(sapling)
                    && level.getBlockState(nw.east().south()).is(sapling)) {
                return nw;
            }
        }
        return null;
    }

    /**
     * Iconic Baobab trunk cross-section radius: flared metallic root base (y <= 1),
     * thick vertical bottle-shaped column up to trunkHeight - 2, slight pinch right beneath crown.
     */
    public static boolean isInsideBaobabTrunk(double dx, double dz, int y, int trunkHeight, double baseRadius) {
        if (y < 0 || y >= trunkHeight || baseRadius <= 0.0D) {
            return false;
        }
        double effectiveR = baseRadius;
        if (y == 0) {
            effectiveR = baseRadius + 0.65D;
        } else if (y == 1) {
            effectiveR = baseRadius + 0.30D;
        } else if (y >= trunkHeight - 2) {
            effectiveR = Math.max(0.75D, baseRadius - 0.35D);
        }
        return (dx * dx + dz * dz) <= (effectiveR * effectiveR);
    }

    /**
     * Walks from {@code from} to {@code to} one cardinal axis at a time so every segment
     * is strictly face-adjacent (6-connected) with zero diagonal gaps or floating blocks.
     */
    private static void appendConnectedStep(List<WoodPlacement> out, BlockPos from, BlockPos to, boolean reinforceUnder) {
        BlockPos curr = from;
        while (curr.getX() != to.getX() || curr.getZ() != to.getZ()) {
            int dx = to.getX() - curr.getX();
            int dz = to.getZ() - curr.getZ();
            Direction.Axis axis;
            if (Math.abs(dx) >= Math.abs(dz)) {
                curr = curr.offset(Integer.signum(dx), 0, 0);
                axis = Direction.Axis.X;
            } else {
                curr = curr.offset(0, 0, Integer.signum(dz));
                axis = Direction.Axis.Z;
            }
            out.add(new WoodPlacement(curr, true, axis, false));
            if (reinforceUnder) {
                out.add(new WoodPlacement(curr.below(), true, Direction.Axis.Y, false));
            }
        }
        while (curr.getY() != to.getY()) {
            curr = curr.offset(0, Integer.signum(to.getY() - curr.getY()), 0);
            out.add(new WoodPlacement(curr, true, Direction.Axis.Y, false));
            if (reinforceUnder) {
                out.add(new WoodPlacement(curr.below(), true, Direction.Axis.Y, false));
            }
        }
    }

    /**
     * Pure geometry plan for a 1x1 Draconic Ironwood Baobab (safe for headless tests).
     */
    public static TreePlan planSmallTree(BlockPos base, RandomSource random) {
        int trunkHeight = 6 + random.nextInt(3); // 6..8 tall
        double baseR = 1.18D;
        List<WoodPlacement> trunk = new ArrayList<>();
        for (int y = 0; y < trunkHeight; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (!isInsideBaobabTrunk(dx, dz, y, trunkHeight, baseR)) continue;
                    boolean outer = (Math.abs(dx) + Math.abs(dz)) >= 2;
                    trunk.add(new WoodPlacement(base.offset(dx, y, dz), outer, Direction.Axis.Y, dx == 0 && dz == 0));
                }
            }
        }

        int limbCount = 4 + random.nextInt(2);
        List<LimbPlan> limbs = new ArrayList<>(limbCount);
        for (int i = 0; i < limbCount; i++) {
            double ang = (i / (double) limbCount) * Math.PI * 2.0D + random.nextDouble() * 0.45D;
            int reach = 2 + random.nextInt(2); // 2..3
            BlockPos curr = base.above(trunkHeight - 1);
            List<WoodPlacement> segments = new ArrayList<>();
            for (int s = 1; s <= reach; s++) {
                double dist = 0.8D + s * 0.95D;
                int bx = base.getX() + (int) Math.round(Math.cos(ang) * dist);
                int bz = base.getZ() + (int) Math.round(Math.sin(ang) * dist);
                int rise = s >= reach - 1 ? s - (reach - 2) : 0;
                int by = base.getY() + trunkHeight - 1 + rise;
                BlockPos next = new BlockPos(bx, by, bz);
                appendConnectedStep(segments, curr, next, false);
                curr = next;
            }
            limbs.add(new LimbPlan(segments, 1.75D));
        }

        return new TreePlan(trunkHeight, trunk, limbs, null, 0.0D);
    }

    /**
     * Pure geometry plan for a 2x2 giant Draconic Ironwood Baobab (safe for headless tests).
     */
    public static TreePlan planGiantTree(BlockPos nw, RandomSource random) {
        int trunkHeight = 10 + random.nextInt(4); // 10..13 tall
        double cx = nw.getX() + 0.5D;
        double cz = nw.getZ() + 0.5D;
        double baseR = 2.15D;
        List<WoodPlacement> trunk = new ArrayList<>();
        for (int y = 0; y < trunkHeight; y++) {
            for (int x = (int) Math.floor(cx - 3); x <= (int) Math.ceil(cx + 3); x++) {
                for (int z = (int) Math.floor(cz - 3); z <= (int) Math.ceil(cz + 3); z++) {
                    double dx = x - cx;
                    double dz = z - cz;
                    if (!isInsideBaobabTrunk(dx, dz, y, trunkHeight, baseR)) continue;
                    double d = Math.hypot(dx, dz);
                    boolean outer = d >= baseR - 0.85D;
                    trunk.add(new WoodPlacement(new BlockPos(x, nw.getY() + y, z), outer, Direction.Axis.Y, d < 1.0D));
                }
            }
        }

        int limbCount = 6 + random.nextInt(3);
        List<LimbPlan> limbs = new ArrayList<>(limbCount);
        for (int i = 0; i < limbCount; i++) {
            double ang = (i / (double) limbCount) * Math.PI * 2.0D + (random.nextDouble() - 0.5D) * 0.25D;
            int reach = 4 + random.nextInt(3); // 4..6 blocks outward
            // Start inside the pinched crown trunk (dx = +-0.5, dz = +-0.5, d = 0.707 < 1.80)
            BlockPos curr = nw.offset(Math.cos(ang) >= 0.0D ? 1 : 0, trunkHeight - 1, Math.sin(ang) >= 0.0D ? 1 : 0);
            List<WoodPlacement> segments = new ArrayList<>();
            for (int s = 1; s <= reach; s++) {
                double dist = 1.5D + s * 0.85D;
                int bx = (int) Math.round(cx + Math.cos(ang) * dist);
                int bz = (int) Math.round(cz + Math.sin(ang) * dist);
                int rise = (s <= 2) ? 0 : (s - 1);
                int by = nw.getY() + trunkHeight - 1 + rise;
                BlockPos next = new BlockPos(bx, by, bz);
                appendConnectedStep(segments, curr, next, s <= 2);
                curr = next;
            }
            limbs.add(new LimbPlan(segments, 2.05D + random.nextDouble() * 0.55D));
        }

        BlockPos centerTuftPos = random.nextBoolean()
                ? new BlockPos((int) Math.round(cx), nw.getY() + trunkHeight - 1, (int) Math.round(cz))
                : null;
        return new TreePlan(trunkHeight, trunk, limbs, centerTuftPos, centerTuftPos != null ? 1.9D : 0.0D);
    }

    public static boolean grow(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos giantNw = findGiantOrigin(level, pos);
        if (giantNw != null && growGiant(level, giantNw, random)) {
            return true;
        }
        return growSmall(level, pos, random);
    }

    public static boolean growSmall(ServerLevel level, BlockPos base, RandomSource random) {
        TreePlan plan = planSmallTree(base, random);
        for (int dy = 1; dy <= plan.trunkHeight() + 3; dy++) {
            if (!isReplaceableForTree(level, base.above(dy))) {
                return false;
            }
        }

        level.removeBlock(base, false);
        convertSoil(level, base.below());
        executePlan(level, base.getY(), plan, random);
        playGrowthEffects(level, base.above(plan.trunkHeight()));
        return true;
    }

    public static boolean growGiant(ServerLevel level, BlockPos nw, RandomSource random) {
        TreePlan plan = planGiantTree(nw, random);
        for (int dy = 1; dy <= plan.trunkHeight() + 5; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    if (!isReplaceableForTree(level, nw.offset(dx, dy, dz))) {
                        return false;
                    }
                }
            }
        }

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos p = nw.offset(dx, 0, dz);
                level.removeBlock(p, false);
                convertSoil(level, p.below());
            }
        }

        executePlan(level, nw.getY(), plan, random);
        playGrowthEffects(level, nw.above(plan.trunkHeight()));
        return true;
    }

    private static void executePlan(ServerLevel level, int baseY, TreePlan plan, RandomSource random) {
        BlockState log = ModBlocks.DRACONIC_LOG.get().defaultBlockState();
        BlockState wood = ModBlocks.DRACONIC_WOOD.get().defaultBlockState();
        BlockState leaves = ModBlocks.DRACONIC_LEAVES.get().defaultBlockState();

        for (WoodPlacement p : plan.trunk()) {
            BlockState state = (p.barkAllSides() ? wood : log).setValue(RotatedPillarBlock.AXIS, p.axis());
            setIfReplaceable(level, p.pos(), state, p.force());
            if (p.pos().getY() == baseY) {
                convertSoil(level, p.pos().below());
            }
        }

        for (LimbPlan limb : plan.limbs()) {
            BlockPos lastPlacedPos = null;
            for (WoodPlacement seg : limb.segments()) {
                BlockState existing = level.getBlockState(seg.pos());
                boolean alreadyDraconicWood = existing.is(ModBlocks.DRACONIC_LOG.get())
                        || existing.is(ModBlocks.DRACONIC_WOOD.get());
                if (alreadyDraconicWood) {
                    lastPlacedPos = seg.pos();
                    continue;
                }
                if (!seg.force() && !isReplaceableForTree(level, seg.pos())) {
                    // Stop immediately so a blocked limb never jumps past an obstacle and floats
                    break;
                }
                BlockState state = (seg.barkAllSides() ? wood : log).setValue(RotatedPillarBlock.AXIS, seg.axis());
                level.setBlock(seg.pos(), state, 3);
                lastPlacedPos = seg.pos();
            }
            if (lastPlacedPos != null) {
                placeSparseTuft(level, lastPlacedPos.getX(), lastPlacedPos.getY(), lastPlacedPos.getZ(),
                        limb.tuftRadius(), leaves, random);
            }
        }

        if (plan.centerTuftPos() != null) {
            BlockPos cp = plan.centerTuftPos();
            placeSparseTuft(level, cp.getX(), cp.getY(), cp.getZ(), plan.centerTuftRadius(), leaves, random);
        }
    }

    private static void placeSparseTuft(ServerLevel level, int cx, int baseY, int cz,
                                        double radius, BlockState leaves, RandomSource random) {
        int r = (int) Math.ceil(radius);
        for (int dy = 0; dy <= 1; dy++) {
            double layerR = dy == 0 ? radius : radius * 0.68D;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > layerR) continue;
                    // Airy sparse silhouette along edges
                    if (d > layerR - 0.55D && random.nextFloat() < 0.35F) continue;
                    BlockPos target = new BlockPos(cx + dx, baseY + dy, cz + dz);
                    BlockState existing = level.getBlockState(target);
                    if (existing.isAir() || existing.canBeReplaced()) {
                        level.setBlock(target, leaves, 3);
                    }
                }
            }
        }
    }

    private static void convertSoil(ServerLevel level, BlockPos pos) {
        if (DraconicSpreadManager.canCorrupt(level, pos)) {
            level.setBlock(pos, ModBlocks.DRACONIC_SCALES.get().defaultBlockState(), 3);
        }
    }

    private static boolean isReplaceableForTree(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(BlockTags.SAPLINGS)
                || s.is(ModBlocks.DRACONIC_LOG.get()) || s.is(ModBlocks.DRACONIC_WOOD.get());
    }

    private static void setIfReplaceable(ServerLevel level, BlockPos pos, BlockState state, boolean force) {
        BlockState existing = level.getBlockState(pos);
        if (force || existing.isAir() || existing.canBeReplaced() || existing.is(BlockTags.LEAVES)
                || existing.is(BlockTags.SAPLINGS)) {
            level.setBlock(pos, state, 3);
        }
    }

    private static void playGrowthEffects(ServerLevel level, BlockPos crownPos) {
        level.playSound(null, crownPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.3F, 0.62F);
        level.playSound(null, crownPos, SoundEvents.DEEPSLATE_TILES_PLACE, SoundSource.BLOCKS, 1.1F, 0.72F);
        level.sendParticles(ParticleTypes.DRAGON_BREATH,
                crownPos.getX() + 0.5D, crownPos.getY() + 1.0D, crownPos.getZ() + 0.5D,
                40, 2.5D, 1.5D, 2.5D, 0.05D);
    }
}
