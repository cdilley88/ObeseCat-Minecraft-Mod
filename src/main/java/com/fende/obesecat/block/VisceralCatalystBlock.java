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
 * Living organic counterpart to Sculk Catalyst: consumes nearby mob death energy to creep
 * Visceral Tissue and Visceral Veins across natural terrain. Can also anchor The Carver ritual.
 */
public class VisceralCatalystBlock extends Block {
    private static final DustParticleOptions ICHOR_PULSE =
            new DustParticleOptions(new Vector3f(1.0F, 0.56F, 0.22F), 1.0F);
    private static final DustParticleOptions CRIMSON_PULSE =
            new DustParticleOptions(new Vector3f(0.82F, 0.14F, 0.28F), 1.1F);

    public VisceralCatalystBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public VisceralCatalystBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.CRIMSON_STEM)
                .strength(3.0F, 6.0F)
                .sound(SoundType.SCULK_CATALYST)
                .lightLevel(state -> 6));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
            double y = pos.getY() + 1.06D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
            level.addParticle(random.nextBoolean() ? ICHOR_PULSE : CRIMSON_PULSE, x, y, z, 0.0D, 0.03D, 0.0D);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y + 0.15D, z, 0.0D, 0.01D, 0.0D);
            }
        }
    }
}
