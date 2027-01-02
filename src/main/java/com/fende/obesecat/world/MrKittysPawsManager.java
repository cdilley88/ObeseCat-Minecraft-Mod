package com.fende.obesecat.world;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.item.DoritosPawsItem;
import com.fende.obesecat.item.MrKittysPawsItem;
import com.fende.obesecat.item.SculkDoritosPawsItem;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class MrKittysPawsManager {
    public static final ResourceLocation JUMP_BOOST_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "doritos_paws_jump_boost");
    public static final double JUMP_STRENGTH_BONUS = 0.16D;
    public static final double MIN_DOUBLE_JUMP_VELOCITY = 0.58D;
    public static final double DOUBLE_JUMP_SPRINT_BOOST = 0.15D;

    private static final float ACTIVE_EXHAUSTION_PER_TICK = 0.005F;
    private static final float DOUBLE_JUMP_EXHAUSTION = 0.4F;
    private static final Set<UUID> USED_DOUBLE_JUMP = new HashSet<>();

    private MrKittysPawsManager() {
    }

    public static double simulateJumpPeakHeight(double initialVelocity) {
        double y = 0.0D;
        double vy = initialVelocity;
        while (vy > 0.0D) {
            y += vy;
            vy = (vy - 0.08D) * 0.98D;
        }
        return y;
    }

    public static double simulateDoubleJumpPeakHeight(double firstVelocity, double secondVelocity, int secondJumpTick) {
        double y = 0.0D;
        double maxY = 0.0D;
        double vy = firstVelocity;
        for (int tick = 0; tick < secondJumpTick; tick++) {
            y += vy;
            if (y > maxY) {
                maxY = y;
            }
            vy = (vy - 0.08D) * 0.98D;
        }
        vy = secondVelocity;
        while (vy > 0.0D) {
            y += vy;
            if (y > maxY) {
                maxY = y;
            }
            vy = (vy - 0.08D) * 0.98D;
        }
        return maxY;
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            boolean active = hasActivePaws(player);
            if (active && !player.getAbilities().instabuild) {
                player.causeFoodExhaustion(ACTIVE_EXHAUSTION_PER_TICK);
            }

            syncJumpBoostModifier(player, hasActiveNourishedPaws(player));

            if (isDoubleJumpResetState(player)) {
                USED_DOUBLE_JUMP.remove(player.getUUID());
            }
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        USED_DOUBLE_JUMP.remove(event.getEntity().getUUID());
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel) {
            USED_DOUBLE_JUMP.clear();
        }
    }

    private static void syncJumpBoostModifier(ServerPlayer player, boolean shouldApply) {
        AttributeInstance jumpAttr = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jumpAttr == null) {
            return;
        }
        boolean hasModifier = jumpAttr.hasModifier(JUMP_BOOST_MODIFIER_ID);
        if (shouldApply && !hasModifier) {
            jumpAttr.addTransientModifier(new AttributeModifier(
                    JUMP_BOOST_MODIFIER_ID,
                    JUMP_STRENGTH_BONUS,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        } else if (!shouldApply && hasModifier) {
            jumpAttr.removeModifier(JUMP_BOOST_MODIFIER_ID);
        }
    }

    public static boolean hasJumpBoostModifier(Player player) {
        AttributeInstance jumpAttr = player.getAttribute(Attributes.JUMP_STRENGTH);
        return jumpAttr != null && jumpAttr.hasModifier(JUMP_BOOST_MODIFIER_ID);
    }

    public static boolean canClientTriggerDoubleJump(Player player) {
        return hasActiveNourishedPaws(player) || hasJumpBoostModifier(player);
    }

    public static boolean isDoubleJumpResetState(Player player) {
        return player.onGround()
                || player.onClimbable()
                || player.isInWater()
                || player.isInLava()
                || player.isFallFlying()
                || player.getAbilities().flying;
    }

    public static void applyDoubleJumpVelocity(Player player) {
        double jumpVel = Math.max(MIN_DOUBLE_JUMP_VELOCITY, player.getAttributeValue(Attributes.JUMP_STRENGTH));
        Vec3 delta = player.getDeltaMovement();
        double vx = delta.x;
        double vz = delta.z;
        if (player.isSprinting()) {
            float yawRad = player.getYRot() * ((float) Math.PI / 180.0F);
            vx += -Mth.sin(yawRad) * DOUBLE_JUMP_SPRINT_BOOST;
            vz += Mth.cos(yawRad) * DOUBLE_JUMP_SPRINT_BOOST;
        }
        player.setDeltaMovement(vx, jumpVel, vz);
        player.hasImpulse = true;
        player.resetFallDistance();
    }

    public static void handleDoubleJump(ServerPlayer player) {
        if (!hasActiveNourishedPaws(player) || isDoubleJumpResetState(player) || player.isPassenger()) {
            return;
        }
        if (!USED_DOUBLE_JUMP.add(player.getUUID())) {
            return;
        }

        applyDoubleJumpVelocity(player);
        player.hurtMarked = true;

        if (!player.getAbilities().instabuild) {
            player.causeFoodExhaustion(DOUBLE_JUMP_EXHAUSTION);
        }

        ServerLevel level = player.serverLevel();
        double px = player.getX();
        double py = player.getY() + 0.1D;
        double pz = player.getZ();
        for (int i = 0; i < 10; i++) {
            double angle = (Math.PI * 2.0D * i) / 10.0D;
            double ox = Math.cos(angle) * 0.35D;
            double oz = Math.sin(angle) * 0.35D;
            level.sendParticles(ParticleTypes.CLOUD, px + ox, py, pz + oz, 1, ox * 0.25D, -0.04D, oz * 0.25D, 0.02D);
        }

        if (hasActiveSculkPaws(player)) {
            level.sendParticles(ParticleTypes.SCULK_SOUL, px, py, pz, 6, 0.25D, 0.08D, 0.25D, 0.02D);
            level.playSound(null, player.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.6F, 1.6F);
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.9F, 1.6F);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.25F, 1.8F);
        }
    }

    public static void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (!hasActivePaws(player)) {
            return;
        }
        if (!player.getAbilities().instabuild && player.getFoodData().getFoodLevel() <= 0) {
            return;
        }

        int hungerCost = calculateHungerCost(player, event.getDistance(), event.getDamageMultiplier());
        if (!player.getAbilities().instabuild) {
            player.getFoodData().setFoodLevel(Math.max(0, player.getFoodData().getFoodLevel() - hungerCost));
            player.getFoodData().setSaturation(0.0F);
        }

        Level level = player.level();
        level.playSound(null, player.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 1.0F, 1.35F);
        event.setCanceled(true);
    }

    public static void onVanillaGameEvent(VanillaGameEvent event) {
        if (!(event.getCause() instanceof Player player) || player.level().isClientSide()) {
            return;
        }

        if (hasActiveSculkPaws(player) && (player.getAbilities().instabuild || player.getFoodData().getFoodLevel() > 0)) {
            event.setCanceled(true);
        }
    }

    private static int calculateHungerCost(Player player, float fallDistance, float damageMultiplier) {
        double safeFallDistance = player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        double fallDamageMultiplier = player.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
        int wouldTakeDamage = (int) Math.ceil(Math.max(0.0D, (fallDistance - safeFallDistance) * damageMultiplier * fallDamageMultiplier));
        int hungerCost = Math.max(1, (int) Math.ceil(wouldTakeDamage / 2.0D));
        return Math.min(player.getFoodData().getFoodLevel(), hungerCost);
    }

    public static boolean hasActivePaws(Player player) {
        return hasActivePawsMatching(player, MrKittysPawsManager::isActivePaws);
    }

    public static boolean hasActiveNourishedPaws(Player player) {
        return hasActivePaws(player) && (player.getAbilities().instabuild || player.getFoodData().getFoodLevel() > 0);
    }

    public static boolean hasActiveSculkPaws(Player player) {
        return hasActivePawsMatching(player, MrKittysPawsManager::isActiveSculkPaws);
    }

    private static boolean hasActivePawsMatching(Player player, Predicate<ItemStack> matcher) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (matcher.test(inventory.getItem(slot))) {
                return true;
            }
        }

        return hasActiveCurioMatching(player, matcher);
    }

    private static boolean isActivePaws(ItemStack stack) {
        return (stack.getItem() instanceof DoritosPawsItem && DoritosPawsItem.isActive(stack))
                || (stack.getItem() instanceof MrKittysPawsItem && MrKittysPawsItem.isActive(stack));
    }

    private static boolean isActiveSculkPaws(ItemStack stack) {
        return stack.getItem() instanceof SculkDoritosPawsItem && DoritosPawsItem.isActive(stack);
    }

    private static boolean hasActiveCurioMatching(Player player, Predicate<ItemStack> matcher) {
        if (!ModList.get().isLoaded("curios")) {
            return false;
        }

        try {
            Class<?> curiosApi = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getCuriosInventory = curiosApi.getMethod("getCuriosInventory", LivingEntity.class);
            Object result = getCuriosInventory.invoke(null, player);
            Object curiosHandler = unwrapOptionalLike(result);
            if (curiosHandler == null) {
                return false;
            }

            Method getEquippedCurios = curiosHandler.getClass().getMethod("getEquippedCurios");
            Object equippedCurios = getEquippedCurios.invoke(curiosHandler);
            return hasActiveStackInItemHandler(equippedCurios, matcher);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    private static Object unwrapOptionalLike(Object value) throws ReflectiveOperationException {
        if (value instanceof Optional<?> optional) {
            return optional.orElse(null);
        }
        if (value == null) {
            return null;
        }

        Method resolve = value.getClass().getMethod("resolve");
        Object resolved = resolve.invoke(value);
        if (resolved instanceof Optional<?> optional) {
            return optional.orElse(null);
        }

        return null;
    }

    private static boolean hasActiveStackInItemHandler(Object itemHandler, Predicate<ItemStack> matcher) throws ReflectiveOperationException {
        if (itemHandler == null) {
            return false;
        }

        Method getSlots = itemHandler.getClass().getMethod("getSlots");
        Method getStackInSlot = itemHandler.getClass().getMethod("getStackInSlot", int.class);
        int slots = (Integer) getSlots.invoke(itemHandler);
        for (int slot = 0; slot < slots; slot++) {
            Object stack = getStackInSlot.invoke(itemHandler, slot);
            if (stack instanceof ItemStack itemStack && matcher.test(itemStack)) {
                return true;
            }
        }

        return false;
    }
}
