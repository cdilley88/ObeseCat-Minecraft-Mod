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
 * Ornate gothic steel-and-amethyst heart that absorbs nearby mob death energy to spread
 * Draconic Scales and gothic filigree veins across natural terrain.
 */
public class DraconicCatalystBlock extends Block {
    private static final DustParticleOptions AMETHYST_PULSE =
            new DustParticleOptions(new Vector3f(0.70F, 0.36F, 1.0F), 1.05F);
    private static final DustParticleOptions VOID_CORE =
            new DustParticleOptions(new Vector3f(0.32F, 0.14F, 0.48F), 1.15F);

    public DraconicCatalystBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public DraconicCatalystBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(3.5F, 9.0F)
                .sound(SoundType.NETHERITE_BLOCK)
                .lightLevel(state -> 7));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
            double y = pos.getY() + 1.06D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
            level.addParticle(random.nextBoolean() ? AMETHYST_PULSE : VOID_CORE, x, y, z, 0.0D, 0.03D, 0.0D);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.DRAGON_BREATH, x, y + 0.15D, z, 0.0D, 0.01D, 0.0D);
            }
        }
    }
}
