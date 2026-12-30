package com.fende.obesecat.world;

import com.fende.obesecat.network.VeritasSpectaclePayload;
import com.fende.obesecat.registry.ModItems;
import com.fende.obesecat.registry.ModSounds;
import com.mojang.math.Transformation;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class VeritasSummonManager {
    public static final double RANGE = 50.0D;
    public static final int COOLDOWN_TICKS = 20 * 15;
    public static final int CAST_TICKS = 30;
    public static final int ATTACK_TICKS = 20 * 5;
    public static final double ATTACK_RADIUS = 12.0D;
    public static final float DAMAGE_PER_PULSE = 40.0F;

    private static final int[] CAST_COLORS = {0xFFD84D, 0xFFFBE6, 0xFF9E2C, 0xFFE680};
    private static final DustParticleOptions GOLD = dust(0xFFD84D, 1.35F);
    private static final DustParticleOptions WHITE_GOLD = dust(0xFFFBE6, 1.1F);
    private static final DustParticleOptions SOLAR_AMBER = dust(0xFF9E2C, 1.25F);
    private static final List<Cast> CASTS = LevelEffects.SERVER.createList(effect -> effect.level);
    private static final List<Attack> ATTACKS = LevelEffects.SERVER.createList(effect -> effect.level);

    private VeritasSummonManager() {}

    public static void schedule(ServerLevel level, Player caster, BlockPos target) {
        BlockPos immutable = target.immutable();
        CASTS.add(new Cast(level, caster.getUUID(), immutable, CAST_TICKS));
        LocalSoundHelper.playLocalized(level, caster.position(), ModSounds.SUMMON_CAST.get(), 32.0D, 1.0F, 1.05F);
        PacketDistributor.sendToPlayersNear(
                level,
                null,
                immutable.getX() + 0.5D,
                immutable.getY() + 0.5D,
                immutable.getZ() + 0.5D,
                96.0D,
                new VeritasSpectaclePayload(immutable, CAST_TICKS, ATTACK_TICKS)
        );
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (Cast cast : List.copyOf(CASTS)) {
            if (cast.level != level) continue;
            ServerPlayer caster = level.getServer().getPlayerList().getPlayer(cast.casterId);
            if (caster != null && caster.level() == level) emitCastingHelix(level, caster, CAST_TICKS - cast.ticks);
            if (--cast.ticks <= 0) {
                CASTS.remove(cast);
                manifest(level, cast.target);
            }
        }

        for (Attack attack : List.copyOf(ATTACKS)) {
            if (attack.level != level) continue;
            int age = ATTACK_TICKS - attack.ticks;
            animateSanctifiedOrbit(attack, age);
            emitHolyFire(level, attack, age);
            if (age == VeritasSpectacleMath.JUDGMENT_TICK) {
                emitDivineJudgment(level, attack.center);
            }
            if (age % 20 == 0) damagePulse(level, attack.center);
            if (--attack.ticks <= 0) {
                ATTACKS.remove(attack);
                attack.image.discard();
                level.sendParticles(ParticleTypes.END_ROD, attack.center.x, attack.center.y + 3.0D,
                        attack.center.z, 140, 6.5D, 4.5D, 6.5D, 0.16D);
                level.sendParticles(ParticleTypes.WAX_ON, attack.center.x, attack.center.y + 2.0D,
                        attack.center.z, 60, 5.5D, 2.5D, 5.5D, 0.12D);
            }
        }
    }

    private static void emitCastingHelix(ServerLevel level, Player caster, int age) {
        Vec3 base = caster.position();
        for (int arm = 0; arm < 3; arm++) {
            double angle = age * 0.48D + arm * Math.PI * 2.0D / 3.0D;
            double radius = 1.15D - Math.min(age, CAST_TICKS) * 0.018D;
            double y = 0.15D + (age % 24) * 0.095D;
            level.sendParticles(dust(CAST_COLORS[(age + arm) % CAST_COLORS.length], 1.25F),
                    base.x + Math.cos(angle) * radius, base.y + y,
                    base.z + Math.sin(angle) * radius, 2, 0.03D, 0.03D, 0.03D, 0.0D);
        }
        if (age % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, base.x, base.y + 1.0D, base.z,
                    8, 0.95D, 0.8D, 0.95D, 0.08D);
            level.sendParticles(ParticleTypes.WAX_ON, base.x, base.y + 0.9D, base.z,
                    8, 1.0D, 0.7D, 1.0D, 0.1D);
        }
    }

    private static void manifest(ServerLevel level, BlockPos target) {
        Vec3 center = Vec3.atCenterOf(target);
        LocalSoundHelper.playLocalized(level, center, ModSounds.VERITAS_SUMMON.get(), 64.0D, 1.0F, 1.0F);
        Display.ItemDisplay image = spawnImage(level, center.add(0.0D, 5.0D, 0.0D));
        long seed = level.getGameTime() ^ target.asLong() ^ 0x564552495441534CL;
        ATTACKS.add(new Attack(level, center, image, seed, ATTACK_TICKS));
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 5.0D, center.z, 4, 0.85D, 0.85D, 0.85D, 0.0D);
        level.sendParticles(GOLD, center.x, center.y + 4.0D, center.z, 110, 4.2D, 4.2D, 4.2D, 0.14D);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 4.5D, center.z, 80, 3.8D, 4.0D, 3.8D, 0.18D);
    }

    private static Display.ItemDisplay spawnImage(ServerLevel level, Vec3 pos) {
        ItemStack stack = new ItemStack(ModItems.VERITAS_GFX.get());
        Tag transform = Transformation.CODEC.encodeStart(NbtOps.INSTANCE,
                new Transformation(new Vector3f(), new Quaternionf(),
                        new Vector3f(7.5F, 7.5F, 1.0F), new Quaternionf())).result().orElse(null);
        Display.ItemDisplay display = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level) {{
            CompoundTag cfg = new CompoundTag();
            cfg.put("item", stack.save(registryAccess()));
            cfg.putString("billboard", "center");
            cfg.putFloat("view_range", 64.0F);
            cfg.putBoolean("Glowing", true);
            cfg.putInt("glow_color_override", 0xFFD84D);
            if (transform != null) cfg.put("transformation", transform);
            readAdditionalSaveData(cfg);
        }};
        display.setPos(pos);
        level.addFreshEntity(display);
        return display;
    }

    private static void animateSanctifiedOrbit(Attack attack, int age) {
        double phase = age * 0.055D;
        double x = Math.sin(phase) * 1.35D;
        double y = 5.0D + Math.sin(phase * 2.0D) * 0.55D;
        double z = Math.sin(phase) * Math.cos(phase) * 0.9D;
        attack.image.setPos(attack.center.add(x, y, z));
        attack.image.setYRot((float) (Math.sin(phase) * 12.0D));
    }

    private static void emitHolyFire(ServerLevel level, Attack attack, int age) {
        RandomSource random = RandomSource.create(attack.seed ^ (age * 0x9E3779B97F4A7C15L));
        int pillarCount = 2 + random.nextInt(3);
        for (int pillar = 0; pillar < pillarCount; pillar++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 1.0D + random.nextDouble() * ATTACK_RADIUS;
            double x = attack.center.x + Math.cos(angle) * radius;
            double z = attack.center.z + Math.sin(angle) * radius;
            double groundY = attack.center.y + random.nextDouble() * 1.5D - 0.5D;
            double height = 5.0D + random.nextDouble() * 11.0D;
            double width = 0.14D + random.nextDouble() * 0.34D;
            for (double y = 0.0D; y < height; y += 0.65D) {
                DustParticleOptions col = (y % 1.95D < 0.65D) ? WHITE_GOLD
                        : (y % 1.95D < 1.3D) ? GOLD : SOLAR_AMBER;
                level.sendParticles(col, x, groundY + y, z, 2, width, 0.14D, width, 0.0D);
                if (random.nextInt(3) == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, x, groundY + y, z, 1, width, 0.18D, width, 0.01D);
                }
            }
            // Sacred fire base eruptions
            level.sendParticles(ParticleTypes.FLAME, x, groundY + 0.25D, z,
                    16 + random.nextInt(16), 0.78D, 0.45D, 0.78D, 0.09D);
            level.sendParticles(GOLD, x, groundY + 0.4D, z,
                    18 + random.nextInt(18), 0.9D, 0.55D, 0.9D, 0.12D);
            // Holy lightning spark arcs descending along the pillar
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, groundY + height * 0.55D, z,
                    6 + random.nextInt(6), 0.45D, height * 0.28D, 0.45D, 0.14D);
        }

        // Dedicated holy lightning arc bursts from the sky every 5 ticks
        if (age % 5 == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 1.5D + random.nextDouble() * (ATTACK_RADIUS - 1.5D);
            double bx = attack.center.x + Math.cos(angle) * radius;
            double bz = attack.center.z + Math.sin(angle) * radius;
            double jx = bx;
            double jz = bz;
            for (int step = 0; step < 10; step++) {
                double y = attack.center.y + 18.0D - step * 1.8D;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, jx, y, jz, 3, 0.18D, 0.25D, 0.18D, 0.06D);
                level.sendParticles(ParticleTypes.END_ROD, jx, y, jz, 2, 0.08D, 0.12D, 0.08D, 0.02D);
                jx += (random.nextDouble() - 0.5D) * 0.9D;
                jz += (random.nextDouble() - 0.5D) * 0.9D;
            }
            level.sendParticles(ParticleTypes.FLASH, bx, attack.center.y + 0.6D, bz, 1, 0.2D, 0.2D, 0.2D, 0.0D);
        }

        if (age % 6 == 0) {
            level.sendParticles(ParticleTypes.WAX_ON,
                    attack.center.x, attack.center.y + 2.5D, attack.center.z,
                    26, 7.2D, 3.2D, 7.2D, 0.12D);
        }
    }

    private static void emitDivineJudgment(ServerLevel level, Vec3 center) {
        LocalSoundHelper.playLocalized(level, center, SoundEvents.LIGHTNING_BOLT_THUNDER, 64.0D, 1.0F, 0.92F);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 4.8D, center.z, 6, 2.2D, 2.0D, 2.2D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 4.0D, center.z, 180, 7.5D, 5.5D, 7.5D, 0.28D);
        level.sendParticles(ParticleTypes.FLAME, center.x, center.y + 1.5D, center.z, 160, 8.0D, 2.5D, 8.0D, 0.24D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 5.0D, center.z, 140, 7.0D, 6.0D, 7.0D, 0.35D);
        level.sendParticles(ParticleTypes.WAX_ON, center.x, center.y + 2.8D, center.z, 120, 7.5D, 3.5D, 7.5D, 0.22D);
        level.sendParticles(GOLD, center.x, center.y + 3.5D, center.z, 140, 7.5D, 4.0D, 7.5D, 0.25D);
    }

    private static void damagePulse(ServerLevel level, Vec3 center) {
        AABB box = new AABB(center, center).inflate(ATTACK_RADIUS, 9.0D, ATTACK_RADIUS);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity.isAlive() && !(entity instanceof Player))) {
            entity.hurt(level.damageSources().magic(), DAMAGE_PER_PULSE);
            level.sendParticles(GOLD, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0D,
                    entity.getZ(), 32, entity.getBbWidth(), entity.getBbHeight() / 2.0D, entity.getBbWidth(), 0.12D);
            level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + 0.2D,
                    entity.getZ(), 18, entity.getBbWidth(), 0.6D, entity.getBbWidth(), 0.08D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D,
                    entity.getZ(), 14, entity.getBbWidth() * 0.7D, entity.getBbHeight() * 0.5D, entity.getBbWidth() * 0.7D, 0.14D);
        }
    }

    private static DustParticleOptions dust(int rgb, float scale) {
        return new DustParticleOptions(new Vector3f(((rgb >> 16) & 255) / 255.0F,
                ((rgb >> 8) & 255) / 255.0F, (rgb & 255) / 255.0F), scale);
    }

    private static final class Cast {
        final ServerLevel level; final UUID casterId; final BlockPos target; int ticks;
        Cast(ServerLevel level, UUID casterId, BlockPos target, int ticks) {
            this.level = level; this.casterId = casterId; this.target = target; this.ticks = ticks;
        }
    }

    private static final class Attack {
        final ServerLevel level; final Vec3 center; final Display.ItemDisplay image; final long seed; int ticks;
        Attack(ServerLevel level, Vec3 center, Display.ItemDisplay image, long seed, int ticks) {
            this.level = level; this.center = center; this.image = image; this.seed = seed; this.ticks = ticks;
        }
    }
}
