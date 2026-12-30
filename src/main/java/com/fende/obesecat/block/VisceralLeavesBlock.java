package com.fende.obesecat.block;

import com.fende.obesecat.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dense crimson Dragon's Blood canopy leaves that occasionally drip falling red resin droplets
 * and drifting spores from the shaded underside of the umbrella dome.
 */
public class VisceralLeavesBlock extends LeavesBlock {
    public VisceralLeavesBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) != 0) {
            return;
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (isFaceFull(belowState.getCollisionShape(level, below), Direction.UP)) {
            return;
        }
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        level.addParticle(
                new BlockParticleOption(ParticleTypes.FALLING_DUST, ModBlocks.VISCERAL_TISSUE.get().defaultBlockState()),
                x, y, z, 0.0D, 0.0D, 0.0D
        );
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y - 0.1D, z, 0.0D, -0.02D, 0.0D);
        }
    }
}
