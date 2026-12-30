package com.fende.obesecat.world;

import com.fende.obesecat.registry.ModBlocks;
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
 * Procedural Socotra Dragon's Blood Tree (Dracaena cinnabari)–inspired generator
 * for both 1x1 small Visceral trees and 2x2 giant dense-domed umbrella trees.
 */
public final class VisceralTreeGrower {
    private VisceralTreeGrower() {
    }

    /**
     * Checks all four 2x2 sapling anchor positions containing pos.
     * Returns the north-west corner BlockPos if a full 2x2 square exists, otherwise null.
     */
    @Nullable
    public static BlockPos findGiantOrigin(LevelReader level, BlockPos pos) {
        Block sapling = ModBlocks.VISCERAL_SAPLING.get();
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
     * Oblate umbrella-dome containment test: flat shaded underside at dy = 0,
     * dense rounded crimson dome arching smoothly to dy = radiusY.
     */
    public static boolean isInsideDome(double dx, double dy, double dz, double radiusX, double radiusY) {
        if (dy < 0.0D || dy > radiusY || radiusX <= 0.0D || radiusY <= 0.0D) {
            return false;
        }
        double h = (dx * dx + dz * dz) / (radiusX * radiusX);
        double v = dy / radiusY;
        return (h + v * v) <= 1.0D;
    }

    public static boolean grow(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos giantNw = findGiantOrigin(level, pos);
        if (giantNw != null && growGiant(level, giantNw, random)) {
            return true;
        }
        return growSmall(level, pos, random);
    }

    public static boolean growSmall(ServerLevel level, BlockPos base, RandomSource random) {
        int height = 4 + random.nextInt(3); // 4..6 blocks trunk
        // Clear vertical headroom check
        for (int dy = 1; dy <= height + 3; dy++) {
            if (!isReplaceableForTree(level, base.above(dy))) {
                return false;
            }
        }

        BlockState log = ModBlocks.VISCERAL_LOG.get().defaultBlockState();
        BlockState wood = ModBlocks.VISCERAL_WOOD.get().defaultBlockState();
        BlockState leaves = ModBlocks.VISCERAL_LEAVES.get().defaultBlockState();

        // Clear sapling & convert soil underneath to Visceral Tissue
        level.removeBlock(base, false);
        convertSoil(level, base.below());

        // Trunk
        for (int y = 0; y < height; y++) {
            setIfReplaceable(level, base.above(y), log, true);
        }

        // 2..4 flared root buttresses at base
        Direction[] dirs = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int roots = 2 + random.nextInt(3);
        for (int i = 0; i < roots; i++) {
            Direction d = dirs[(i + random.nextInt(4)) % 4];
            BlockPos rootPos = base.relative(d);
            setIfReplaceable(level, rootPos, wood.setValue(RotatedPillarBlock.AXIS, d.getAxis()), false);
            convertSoil(level, rootPos.below());
        }

        // 4..6 splayed upward-outward umbrella boughs fanning beneath the dome
        int boughCount = 4 + random.nextInt(3);
        for (int i = 0; i < boughCount; i++) {
            double ang = (i / (double) boughCount) * Math.PI * 2.0D + random.nextDouble() * 0.45D;
            int reach = 2 + random.nextInt(2); // 2..3
            int startY = Math.max(2, height - 2);
            for (int step = 1; step <= reach; step++) {
                double frac = step / (double) reach;
                int bx = (int) Math.round(Math.cos(ang) * step);
                int bz = (int) Math.round(Math.sin(ang) * step);
                int by = (int) Math.round(startY + frac * (height - startY));
                BlockPos bp = base.offset(bx, by, bz);
                Direction.Axis axis = Math.abs(bx) > Math.abs(bz) ? Direction.Axis.X
                        : (Math.abs(bz) > Math.abs(bx) ? Direction.Axis.Z : Direction.Axis.Y);
                setIfReplaceable(level, bp, wood.setValue(RotatedPillarBlock.AXIS, axis), false);
            }
        }

        // Dense domed crimson canopy overhead
        double radiusX = 3.6D + random.nextDouble() * 0.6D;
        double radiusY = 3.0D;
        placeDomeCanopy(level, base.getX(), base.getY() + height, base.getZ(), radiusX, radiusY, leaves, random);

        playGrowthEffects(level, base.above(height));
        return true;
    }

    public static boolean growGiant(ServerLevel level, BlockPos nw, RandomSource random) {
        int trunkHeight = 7 + random.nextInt(4); // 7..10 blocks tall
        // Headroom check across full 2x2 column
        for (int dy = 1; dy <= trunkHeight + 4; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    if (!isReplaceableForTree(level, nw.offset(dx, dy, dz))) {
                        return false;
                    }
                }
            }
        }

        BlockState log = ModBlocks.VISCERAL_LOG.get().defaultBlockState();
        BlockState wood = ModBlocks.VISCERAL_WOOD.get().defaultBlockState();
        BlockState leaves = ModBlocks.VISCERAL_LEAVES.get().defaultBlockState();

        // Clear all 4 saplings and corrupt ground beneath trunk
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos p = nw.offset(dx, 0, dz);
                level.removeBlock(p, false);
                convertSoil(level, p.below());
            }
        }

        // Massive 2x2 gnarled trunk
        for (int y = 0; y < trunkHeight; y++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    setIfReplaceable(level, nw.offset(dx, y, dz), log, true);
                }
            }
        }

        // Dramatic flared root buttresses around base (y = 0..2)
        double centerX = nw.getX() + 0.5D;
        double centerZ = nw.getZ() + 0.5D;
        for (int i = 0; i < 8; i++) {
            double ang = i * (Math.PI / 4.0D);
            int maxDist = (i % 2 == 0) ? 2 : 1;
            for (int step = 1; step <= maxDist; step++) {
                int rx = (int) Math.round(centerX + Math.cos(ang) * (1.0D + step * 0.85D));
                int rz = (int) Math.round(centerZ + Math.sin(ang) * (1.0D + step * 0.85D));
                int maxH = Math.max(0, 2 - step);
                for (int ry = 0; ry <= maxH; ry++) {
                    BlockPos rp = new BlockPos(rx, nw.getY() + ry, rz);
                    setIfReplaceable(level, rp, wood, false);
                    if (ry == 0) {
                        convertSoil(level, rp.below());
                    }
                }
            }
        }

        // Central crown hub & 8 sweeping skeletal umbrella boughs (4 cardinal + 4 diagonal)
        int branchStartY = trunkHeight - 3;
        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                setIfReplaceable(level, nw.offset(dx, trunkHeight - 1, dz), wood, false);
            }
        }

        for (int i = 0; i < 8; i++) {
            double ang = i * (Math.PI / 4.0D) + (random.nextDouble() - 0.5D) * 0.14D;
            double reach = 5.0D + random.nextDouble() * 1.1D;
            int steps = 6;
            for (int s = 1; s <= steps; s++) {
                double frac = s / (double) steps;
                double dist = 0.8D + frac * reach;
                int bx = (int) Math.round(centerX + Math.cos(ang) * dist);
                int bz = (int) Math.round(centerZ + Math.sin(ang) * dist);
                int by = nw.getY() + (int) Math.round(branchStartY + Math.pow(frac, 0.72D) * (trunkHeight - branchStartY));
                Direction.Axis axis = Math.abs(Math.cos(ang)) > Math.abs(Math.sin(ang))
                        ? Direction.Axis.X : Direction.Axis.Z;
                setIfReplaceable(level, new BlockPos(bx, by, bz), wood.setValue(RotatedPillarBlock.AXIS, axis), false);
                // Thicker fork near mid-bough so every dome leaf stays well within log distance 6
                if (s == 3 || s == 4) {
                    setIfReplaceable(level, new BlockPos(bx, by - 1, bz), wood, false);
                    // Small lateral sub-branch fanning out sideways under dome
                    double sideAng = ang + (s == 3 ? 0.35D : -0.35D);
                    int sx = (int) Math.round(centerX + Math.cos(sideAng) * (dist + 0.8D));
                    int sz = (int) Math.round(centerZ + Math.sin(sideAng) * (dist + 0.8D));
                    setIfReplaceable(level, new BlockPos(sx, by, sz), wood, false);
                }
            }
        }

        // Colossal dense overhead Socotra umbrella dome (13-15 blocks wide, 4-5 blocks tall)
        double radiusX = 6.2D + random.nextDouble() * 1.0D;
        double radiusY = 4.2D + random.nextDouble() * 0.6D;
        placeDomeCanopy(level, centerX, nw.getY() + trunkHeight, centerZ, radiusX, radiusY, leaves, random);

        playGrowthEffects(level, nw.above(trunkHeight));
        return true;
    }

    private static void placeDomeCanopy(ServerLevel level, double cx, int baseY, double cz,
                                        double radiusX, double radiusY, BlockState leaves, RandomSource random) {
        int rInt = (int) Math.ceil(radiusX);
        int hInt = (int) Math.ceil(radiusY);
        int minX = (int) Math.floor(cx - rInt);
        int maxX = (int) Math.ceil(cx + rInt);
        int minZ = (int) Math.floor(cz - rInt);
        int maxZ = (int) Math.ceil(cz + rInt);

        for (int dy = 0; dy <= hInt; dy++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = x - cx;
                    double dz = z - cz;
                    if (!isInsideDome(dx, dy, dz, radiusX, radiusY)) continue;

                    BlockPos target = new BlockPos(x, baseY + dy, z);
                    BlockState existing = level.getBlockState(target);
                    if (existing.isAir() || existing.canBeReplaced() || existing.is(BlockTags.LEAVES)) {
                        level.setBlock(target, leaves, 3);
                    }
                }
            }
        }

        // Subtle dense fringe hanging 1 block beneath the outer rim for unmistakable umbrella thickness
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                double dx = x - cx;
                double dz = z - cz;
                double d = Math.hypot(dx, dz);
                if (d >= radiusX - 1.5D && d <= radiusX - 0.15D && random.nextFloat() < 0.65F) {
                    BlockPos rim = new BlockPos(x, baseY - 1, z);
                    if (level.getBlockState(rim).isAir()) {
                        level.setBlock(rim, leaves, 3);
                    }
                }
            }
        }
    }

    private static void convertSoil(ServerLevel level, BlockPos pos) {
        if (VisceralSpreadManager.canCorrupt(level, pos)) {
            level.setBlock(pos, ModBlocks.VISCERAL_TISSUE.get().defaultBlockState(), 3);
        }
    }

    private static boolean isReplaceableForTree(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(BlockTags.SAPLINGS)
                || s.is(ModBlocks.VISCERAL_LOG.get()) || s.is(ModBlocks.VISCERAL_WOOD.get());
    }

    private static void setIfReplaceable(ServerLevel level, BlockPos pos, BlockState state, boolean force) {
        BlockState existing = level.getBlockState(pos);
        if (force || existing.isAir() || existing.canBeReplaced() || existing.is(BlockTags.LEAVES)
                || existing.is(BlockTags.SAPLINGS)) {
            level.setBlock(pos, state, 3);
        }
    }

    private static void playGrowthEffects(ServerLevel level, BlockPos crownPos) {
        level.playSound(null, crownPos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.3F, 0.72F);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                crownPos.getX() + 0.5D, crownPos.getY() + 1.0D, crownPos.getZ() + 0.5D,
                40, 2.5D, 1.5D, 2.5D, 0.05D);
    }
}
