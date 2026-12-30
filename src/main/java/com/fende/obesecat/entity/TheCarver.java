package com.fende.obesecat.entity;

import com.fende.obesecat.registry.ModItems;
import com.fende.obesecat.world.VisceralSpreadManager;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/**
 * The Carver — Diablo 1 Butcher-inspired Warden-sized demon boss.
 * Relentlessly stalks the player at steady walk-matching speed and hits devastatingly hard,
 * turning the encounter into a tense battle of spacing and footing.
 */
public class TheCarver extends Monster {
    private static final DustParticleOptions BLOOD_DUST =
            new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.1F), 1.4F);

    private final ServerBossEvent bossEvent = (ServerBossEvent) new ServerBossEvent(
            Component.translatable("entity.obesecat.the_carver"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10
    ).setDarkenScreen(false);

    public TheCarver(EntityType<? extends TheCarver> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 200;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CURSED_CLEAVER.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 28.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D)
                .add(Attributes.ARMOR, 16.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.STEP_HEIGHT, 1.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // NeoForge marks this hook override-only. Subclasses still delegate to the superclass.
    @SuppressWarnings("deprecation")
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CURSED_CLEAVER.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        if (name != null) {
            this.bossEvent.setName(name);
        }
    }

    public boolean isEnraged() {
        return this.getHealth() < this.getMaxHealth() * 0.35F;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        if (this.isEnraged() && this.level() instanceof ServerLevel serverLevel) {
            // Keep his relentless steady pace while enraged — telegraph fury with flame, blood, and low roars.
            if (this.tickCount % 4 == 0) {
                serverLevel.sendParticles(
                        ParticleTypes.FLAME,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 1.4D,
                        this.getY() + this.random.nextDouble() * 2.8D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 1.4D,
                        2, 0.05D, 0.08D, 0.05D, 0.02D
                );
                serverLevel.sendParticles(
                        BLOOD_DUST,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 1.3D,
                        this.getY() + 0.5D + this.random.nextDouble() * 2.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 1.3D,
                        2, 0.08D, 0.08D, 0.08D, 0.03D
                );
            }
            if (this.getTarget() != null && this.tickCount % 120 == 0) {
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.9F, 0.62F);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity livingTarget) {
            Level level = this.level();

            // Enraged cleaver swings hit even harder while keeping his steady pacing.
            if (this.isEnraged() && level instanceof ServerLevel enragedLevel) {
                livingTarget.hurt(enragedLevel.damageSources().mobAttack(this), 6.0F);
            }

            // Brief stagger to punish getting clipped without stun-locking
            livingTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));

            // Heavy cleaver impact sounds & blood particles
            level.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4F, 0.65F);
            level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.8F, 0.75F);

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        BLOOD_DUST,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                        35, 0.5D, 0.5D, 0.5D, 0.1D
                );

                // Cleave adjacent enemies
                AABB cleaveBox = target.getBoundingBox().inflate(2.5D);
                List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, cleaveBox,
                        e -> e != this && e != target && e.isAlive() && !e.isAlliedTo(this));
                for (LivingEntity entity : nearby) {
                    entity.hurt(serverLevel.damageSources().mobAttack(this), 14.0F);
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
                }
            }
        }
        return hurt;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.WARDEN_STEP, 1.4F, 0.72F);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        // Guaranteed catalysts
        this.spawnAtLocation(new ItemStack(ModItems.FLAYED_DEMON_HEART.get()));
        this.spawnAtLocation(new ItemStack(ModItems.BLOODIED_IRON_HOOK.get()));

        // Chance to recover the cleaver
        if (this.random.nextFloat() < 0.25F) {
            this.spawnAtLocation(new ItemStack(ModItems.CURSED_CLEAVER.get()));
        }

        // 35% chance to drop Atomic Semiconductor (Ber - Enigma component)
        if (this.random.nextFloat() < 0.35F) {
            this.spawnAtLocation(new ItemStack(ModItems.ATOMIC_SEMICONDUCTOR.get()));
        }

        // Dramatic death effect + Visceral organic bloom across surrounding terrain
        VisceralSpreadManager.triggerBossBloom(level, this.blockPosition());
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.5D, this.getZ(), 3, 0.5D, 0.5D, 0.5D, 0.0D);
        level.sendParticles(BLOOD_DUST, this.getX(), this.getY() + 1.0D, this.getZ(), 100, 1.5D, 1.2D, 1.5D, 0.2D);
        level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_DEATH, SoundSource.HOSTILE, 2.5F, 0.7F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PIGLIN_BRUTE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PIGLIN_BRUTE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_BRUTE_DEATH;
    }
}
