package com.fende.obesecat.block;

import com.fende.obesecat.registry.ModSounds;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.common.util.DeferredSoundType;

public class ChocolatePuddingBlock extends CakeBlock {
    private static final SoundType SOUNDS = new DeferredSoundType(
            SoundType.WOOL.getVolume(), SoundType.WOOL.getPitch(),
            ModSounds.CHOCOLATE_PUDDING_BREAK,
            SoundType.WOOL::getStepSound, SoundType.WOOL::getPlaceSound,
            SoundType.WOOL::getHitSound, SoundType.WOOL::getFallSound
    );

    public ChocolatePuddingBlock(BlockBehaviour.Properties properties) {
        super(properties.sound(SOUNDS));
    }
}
