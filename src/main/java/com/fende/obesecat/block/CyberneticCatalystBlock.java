package com.fende.obesecat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.joml.Vector3f;

/**
 * Cleanroom white-composite nanite emitter node that absorbs nearby mob deaths to spread
 * Cybernetic Circuit Substrate and glowing micro-wiring across natural terrain.
 */
public class CyberneticCatalystBlock extends Block {
    private static final DustParticleOptions CYAN_PULSE =
            new DustParticleOptions(new Vector3f(0.18F, 0.92F, 1.0F), 1.05F);
    private static final DustParticleOptions LAB_WHITE =
            new DustParticleOptions(new Vector3f(0.90F, 0.97F, 1.0F), 1.0F);

    public CyberneticCatalystBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public CyberneticCatalystBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.QUARTZ)
                .strength(3.5F, 9.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> 9));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
            double y = pos.getY() + 1.06D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
            level.addParticle(random.nextBoolean() ? CYAN_PULSE : LAB_WHITE, x, y, z, 0.0D, 0.03D, 0.0D);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y + 0.14D, z, 0.0D, 0.02D, 0.0D);
            }
        }
    }
}
