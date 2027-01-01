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
 * Futuristic laboratory PCB and nanite-circuit terrain block spread by The Cow King
 * and Cybernetic Catalysts.
 */
public class CyberneticPcbBlock extends Block {
    private static final DustParticleOptions NANITE_CYAN =
            new DustParticleOptions(new Vector3f(0.18F, 0.90F, 0.96F), 0.85F);

    public CyberneticPcbBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public CyberneticPcbBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_CYAN)
                .strength(2.5F, 8.0F)
                .sound(SoundType.METAL));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(16) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.ELECTRIC_SPARK : NANITE_CYAN,
                    x, y, z, 0.0D, 0.015D, 0.0D);
        }
    }
}
