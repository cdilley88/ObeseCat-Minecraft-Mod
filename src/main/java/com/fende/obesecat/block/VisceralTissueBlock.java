package com.fende.obesecat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.joml.Vector3f;

/**
 * Living organic crimson-magenta muscle tissue spread by The Carver and Visceral Catalysts.
 * Distinct from dry orange-brown Netherrack — striated, wet, and subtly pulsing.
 */
public class VisceralTissueBlock extends Block {
    private static final DustParticleOptions TISSUE_WISP =
            new DustParticleOptions(new Vector3f(0.86F, 0.29F, 0.40F), 0.9F);

    public VisceralTissueBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public VisceralTissueBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.CRIMSON_HYPHAE)
                .strength(1.4F, 4.0F)
                .sound(SoundType.WART_BLOCK));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(TISSUE_WISP, x, y, z, 0.0D, 0.015D, 0.0D);
        }
    }
}
