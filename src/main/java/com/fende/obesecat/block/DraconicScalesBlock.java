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
 * Dark forged dragon-scale terrain block spread by The Skeleton King and Draconic Catalysts.
 */
public class DraconicScalesBlock extends Block {
    private static final DustParticleOptions VIOLET_WISP =
            new DustParticleOptions(new Vector3f(0.68F, 0.28F, 0.95F), 0.9F);

    public DraconicScalesBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public DraconicScalesBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(2.5F, 8.0F)
                .sound(SoundType.DEEPSLATE_TILES));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(16) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.DRAGON_BREATH : VIOLET_WISP,
                    x, y, z, 0.0D, 0.015D, 0.0D);
        }
    }
}
