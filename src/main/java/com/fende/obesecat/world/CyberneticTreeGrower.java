package com.fende.obesecat.world;

import com.fende.obesecat.registry.ModBlocks;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Procedural tall, skinny cartoon Christmas-tree cone generator for Cybernetic Saplings:
 * sleek white composite plastic-wood spire trunks with scalloped tiered cyan-white foliage skirts.
 */
public final class CyberneticTreeGrower {
    private CyberneticTreeGrower() {
    }

    public record TreePlan(Map<BlockPos, Direction.Axis> wood, Set<BlockPos> leaves) {
    }

    @Nullable
    public static BlockPos findGiantOrigin(LevelReader level, BlockPos pos) {
        Block sapling = ModBlocks.CYBERNETIC_SAPLING.get();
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
     * Smoothly tapers a conifer cone radius from {@code baseRadius} at {@code canopyStartY}
     * down to {@code 0.0} at {@code topY}, adding a crisp cartoon-conifer scalloped skirt wave
     * every {@code tierStep} rows that attenuates to zero at the apex so the tip stays razor sharp.
     */
    public static double coneRadiusForLayer(int dy, int canopyStartY, int topY, double baseRadius, int tierStep) {
        if (dy < canopyStartY || dy > topY || topY <= canopyStartY || baseRadius <= 0.0D) {
            return 0.0D;
        }
        if (dy == topY) {
            return 0.0D;
        }
        double t = (double) (dy - canopyStartY) / (double) (topY - canopyStartY);
        double linear = baseRadius * (1.0D - t);
        double flare = 0.0D;
        if (tierStep > 1 && dy < topY - 2) {
            int phase = (dy - canopyStartY) % tierStep;
            double tierWave;
            if (phase == 0) {
                tierWave = 0.30D;
            } else if (phase == tierStep - 1) {
                tierWave = -0.22D;
            } else {
                tierWave = 0.05D * (1.0D - (double) phase / tierStep);
            }
            flare = tierWave * (1.0D - t);
        }
        return Math.max(0.0D, linear + flare);
    }

    /**
     * Pure geometry plan for a 1x1 tall skinny cartoon-cone Cybernetic spire (safe for headless tests).
     */
    public static TreePlan planSmallTree(RandomSource rng) {
        int height = 12 + rng.nextInt(4); // 12..15 tall
        int canopyStartY = 2;
        int topY = height - 1;
        double baseRadius = 2.25D + rng.nextDouble() * 0.25D;
        int tierStep = 3;

        Map<BlockPos, Direction.Axis> wood = new HashMap<>();
        Set<BlockPos> leaves = new HashSet<>();

        // Slender 1x1 white composite mast straight up to height - 3 (100% 6-connected)
        for (int y = 0; y <= height - 3; y++) {
            wood.put(new BlockPos(0, y, 0), Direction.Axis.Y);
        }

        // Conical layered leaf skirts centered on (0, 0)
        for (int y = canopyStartY; y <= topY - 2; y++) {
            double r = coneRadiusForLayer(y, canopyStartY, topY, baseRadius, tierStep);
            int maxCoord = (int) Math.ceil(r);
            for (int dx = -maxCoord; dx <= maxCoord; dx++) {
                for (int dz = -maxCoord; dz <= maxCoord; dz++) {
                    if (dx * dx + dz * dz <= r * r) {
                        BlockPos p = new BlockPos(dx, y, dz);
                        if (!wood.containsKey(p)) {
                            leaves.add(p);
                        }
                    }
                }
            }
        }

        // Razor-sharp 1-block cartoon spire apex
        leaves.add(new BlockPos(0, topY - 1, 0));
        leaves.add(new BlockPos(0, topY, 0));
        leaves.removeAll(wood.keySet());
        return new TreePlan(wood, leaves);
    }

    /**
     * Pure geometry plan for a 2x2 giant tall skinny cartoon-cone Cybernetic spire (safe for headless tests).
     */
    public static TreePlan planGiantTree(RandomSource rng) {
        int height = 20 + rng.nextInt(6); // 20..25 tall
        int canopyStartY = 3;
        int topY = height;
        double baseRadius = 3.70D + rng.nextDouble() * 0.35D;
        int tierStep = 4;

        Map<BlockPos, Direction.Axis> wood = new HashMap<>();
        Set<BlockPos> leaves = new HashSet<>();

        // Thick clean bare 2x2 white composite trunk climbing to height - 5
        for (int y = 0; y <= height - 5; y++) {
            for (int x = 0; x <= 1; x++) {
                for (int z = 0; z <= 1; z++) {
                    wood.put(new BlockPos(x, y, z), Direction.Axis.Y);
                }
            }
        }
        // Taper to a 1x1 central composite mast up to height - 3 (strictly 6-connected to (0, height-5, 0))
        for (int y = height - 4; y <= height - 3; y++) {
            wood.put(new BlockPos(0, y, 0), Direction.Axis.Y);
        }

        // Short 1-block internal horizontal support ribs strictly face-adjacent to the 2x2 trunk
        int[] ribHeights = {5, 9};
        for (int ry : ribHeights) {
            if (ry <= height - 6) {
                wood.put(new BlockPos(-1, ry, 0), Direction.Axis.X);
                wood.put(new BlockPos(2, ry, 1), Direction.Axis.X);
                wood.put(new BlockPos(0, ry, -1), Direction.Axis.Z);
                wood.put(new BlockPos(1, ry, 2), Direction.Axis.Z);
            }
        }

        // Tall conical layered leaf skirts centered on (0.5, 0.5)
        double cx = 0.5D;
        double cz = 0.5D;
        for (int y = canopyStartY; y <= topY - 3; y++) {
            double r = coneRadiusForLayer(y, canopyStartY, topY, baseRadius, tierStep);
            int minX = (int) Math.floor(cx - r);
            int maxX = (int) Math.ceil(cx + r);
            int minZ = (int) Math.floor(cz - r);
            int maxZ = (int) Math.ceil(cz + r);
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = x - cx;
                    double dz = z - cz;
                    if (dx * dx + dz * dz <= r * r) {
                        BlockPos p = new BlockPos(x, y, z);
                        if (!wood.containsKey(p)) {
                            leaves.add(p);
                        }
                    }
                }
            }
        }

        // Upper taper from 2x2 shoulder to a sharp 1-block finial tip
        for (int x = 0; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
                leaves.add(new BlockPos(x, topY - 2, z));
            }
        }
        leaves.add(new BlockPos(0, topY - 1, 0));
        leaves.add(new BlockPos(0, topY, 0));
        leaves.removeAll(wood.keySet());
        return new TreePlan(wood, leaves);
    }

    public static boolean growSmall(ServerLevel level, BlockPos base, RandomSource random) {
        TreePlan plan = planSmallTree(random);
        if (!hasClearance(level, base, plan)) {
            return false;
        }
        BlockState oldSapling = level.getBlockState(base);
        level.removeBlock(base, false);
        if (!placePlan(level, base, plan)) {
            level.setBlock(base, oldSapling, 3);
            return false;
        }
        convertSoil(level, base.below());
        playGrowthEffects(level, base.above(6));
        return true;
    }

    public static boolean growGiant(ServerLevel level, BlockPos nw, RandomSource random) {
        TreePlan plan = planGiantTree(random);
        if (!hasClearance(level, nw, plan)) {
            return false;
        }
        BlockState[] saved = new BlockState[4];
        int idx = 0;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos p = nw.offset(dx, 0, dz);
                saved[idx++] = level.getBlockState(p);
                level.removeBlock(p, false);
            }
        }
        if (!placePlan(level, nw, plan)) {
            idx = 0;
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    level.setBlock(nw.offset(dx, 0, dz), saved[idx++], 3);
                }
            }
            return false;
        }
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                convertSoil(level, nw.offset(dx, -1, dz));
            }
        }
        playGrowthEffects(level, nw.above(11));
        return true;
    }

    private static boolean hasClearance(ServerLevel level, BlockPos origin, TreePlan plan) {
        for (BlockPos rel : plan.wood().keySet()) {
            if (rel.getY() == 0 && rel.getX() >= 0 && rel.getX() <= 1 && rel.getZ() >= 0 && rel.getZ() <= 1) {
                continue;
            }
            if (!isReplaceableForTree(level, origin.offset(rel))) {
                return false;
            }
        }
        return true;
    }

    private static boolean placePlan(ServerLevel level, BlockPos origin, TreePlan plan) {
        BlockState log = ModBlocks.CYBERNETIC_LOG.get().defaultBlockState();
        BlockState leaves = ModBlocks.CYBERNETIC_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, Boolean.FALSE);

        for (Map.Entry<BlockPos, Direction.Axis> entry : plan.wood().entrySet()) {
            BlockPos worldPos = origin.offset(entry.getKey());
            if (!isReplaceableForTree(level, worldPos)) {
                return false;
            }
            level.setBlock(worldPos, log.setValue(RotatedPillarBlock.AXIS, entry.getValue()), 3);
        }
        for (BlockPos rel : plan.leaves()) {
            BlockPos worldPos = origin.offset(rel);
            BlockState existing = level.getBlockState(worldPos);
            if (existing.isAir() || existing.canBeReplaced()) {
                level.setBlock(worldPos, leaves, 3);
            }
        }
        return true;
    }

    private static void convertSoil(ServerLevel level, BlockPos pos) {
        if (CyberneticSpreadManager.canCorrupt(level, pos)) {
            level.setBlock(pos, ModBlocks.CYBERNETIC_PCB.get().defaultBlockState(), 3);
        }
    }

    private static boolean isReplaceableForTree(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(BlockTags.SAPLINGS)
                || s.is(ModBlocks.CYBERNETIC_LOG.get()) || s.is(ModBlocks.CYBERNETIC_WOOD.get());
    }

    private static void playGrowthEffects(ServerLevel level, BlockPos centerPos) {
        level.playSound(null, centerPos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.3F, 1.45F);
        level.playSound(null, centerPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.6F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                centerPos.getX() + 0.5D, centerPos.getY() + 1.0D, centerPos.getZ() + 0.5D,
                40, 1.8D, 3.0D, 1.8D, 0.08D);
    }
}
