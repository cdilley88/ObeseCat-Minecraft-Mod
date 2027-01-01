package com.fende.obesecat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * Frosted cyan-mint and ice-white synthetic foliage forming tall conical Cybernetic spires.
 * Occasionally sheds drifting cyan nanite dust and tiny electric sparks.
 */
public class CyberneticLeavesBlock extends LeavesBlock {
    private static final DustParticleOptions NANITE_DRIFT =
            new DustParticleOptions(new Vector3f(0.22F, 0.92F, 0.98F), 0.75F);

    public CyberneticLeavesBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) != 0) {
            return;
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isAir() && isFaceFull(belowState.getCollisionShape(level, below), Direction.UP)) {
            return;
        }
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        level.addParticle(
                random.nextInt(3) == 0 ? ParticleTypes.ELECTRIC_SPARK : NANITE_DRIFT,
                x, y, z, 0.0D, -0.02D, 0.0D
        );
    }
}
