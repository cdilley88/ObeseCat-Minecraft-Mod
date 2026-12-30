package com.fende.obesecat.item;

import com.fende.obesecat.entity.TheCarver;
import com.fende.obesecat.registry.ModBlocks;
import com.fende.obesecat.registry.ModEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;
import org.joml.Vector3f;

public class CursedCleaverItem extends SwordItem {
    private static final DustParticleOptions CRIMSON_DUST =
            new DustParticleOptions(new Vector3f(0.75F, 0.05F, 0.08F), 1.5F);

    public CursedCleaverItem(Properties properties) {
        super(Tiers.DIAMOND, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        if (!(state.getBlock() instanceof AnvilBlock)) {
            return InteractionResult.PASS;
        }

        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (!belowState.is(Blocks.SCULK_CATALYST) && !belowState.is(ModBlocks.VISCERAL_CATALYST.get())) {
            if (!level.isClientSide()) {
                player.displayClientMessage(
                        Component.translatable("message.obesecat.carver_ritual_catalyst_needed"),
                        true
                );
                player.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 0.8F, 0.5F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            // Consume only the Anvil; the Cursed Cleaver and Sculk Catalyst remain intact.
            level.destroyBlock(pos, false);

            // Non-destructive shockwave blast (no terrain or catalyst damage)
            serverLevel.explode(
                    null,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D,
                    3.0F,
                    Level.ExplosionInteraction.NONE
            );

            // Summoning burst particles
            serverLevel.sendParticles(
                    ParticleTypes.SCULK_SOUL,
                    pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
                    70, 1.6D, 1.0D, 1.6D, 0.08D
            );
            serverLevel.sendParticles(
                    CRIMSON_DUST,
                    pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    60, 1.4D, 1.1D, 1.4D, 0.12D
            );
            serverLevel.sendParticles(
                    ParticleTypes.FLAME,
                    pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                    35, 1.0D, 0.8D, 1.0D, 0.08D
            );
            serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION_EMITTER,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    2, 0.1D, 0.1D, 0.1D, 0.0D
            );

            // Audio cues
            serverLevel.playSound(null, pos, SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 2.5F, 0.72F);
            serverLevel.playSound(null, pos, SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5F, 0.68F);
            serverLevel.playSound(null, pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 2.0F, 0.5F);

            // Spawn The Carver
            TheCarver carver = ModEntities.THE_CARVER.get().create(serverLevel);
            if (carver != null) {
                carver.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, player.getYRot() + 180.0F, 0.0F);
                EventHooks.finalizeMobSpawn(carver, serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
                serverLevel.addFreshEntity(carver);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.obesecat.cursed_cleaver.caption"));
        tooltipComponents.add(Component.translatable("item.obesecat.cursed_cleaver.ritual"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
