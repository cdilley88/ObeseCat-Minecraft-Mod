package com.fende.obesecat.world;

import com.fende.obesecat.registry.ModSounds;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class PacoBarkBurst {
    private static final List<PendingBark> PENDING_BARKS = LevelEffects.SERVER.createList(effect -> effect.level);

    private PacoBarkBurst() {
    }

    public static void schedule(ServerLevel level, double x, double y, double z, int delayTicks) {
        PENDING_BARKS.add(new PendingBark(level, null, x, y, z, Math.max(delayTicks, 0)));
    }

    public static void schedule(ServerLevel level, Player player, int delayTicks) {
        PENDING_BARKS.add(new PendingBark(level, player.getUUID(), player.getX(), player.getY(), player.getZ(), Math.max(delayTicks, 0)));
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || PENDING_BARKS.isEmpty()) {
            return;
        }

        Iterator<PendingBark> iterator = PENDING_BARKS.iterator();
        while (iterator.hasNext()) {
            PendingBark bark = iterator.next();
            if (bark.level != level) {
                continue;
            }

            bark.delayTicks--;
            if (bark.delayTicks <= 0) {
                playBark(level, bark.playerId, bark.x, bark.y, bark.z);
                iterator.remove();
            }
        }
    }

    private static void playBark(ServerLevel level, @Nullable UUID playerId, double x, double y, double z) {
        SoundEvent bark = switch (level.random.nextInt(3)) {
            case 0 -> ModSounds.PACO_BARK_1.get();
            case 1 -> ModSounds.PACO_BARK_2.get();
            default -> ModSounds.PACO_BARK_3.get();
        };
        float pitch = 0.92F + (level.random.nextFloat() * 0.16F);
        Player player = playerId != null ? level.getPlayerByUUID(playerId) : null;
        if (player != null) {
            level.playSound(null, player, bark, SoundSource.PLAYERS, 1.0F, pitch);
        } else {
            level.playSound(null, x, y, z, bark, SoundSource.PLAYERS, 1.0F, pitch);
        }
    }

    private static final class PendingBark {
        private final ServerLevel level;
        @Nullable
        private final UUID playerId;
        private final double x;
        private final double y;
        private final double z;
        private int delayTicks;

        private PendingBark(ServerLevel level, @Nullable UUID playerId, double x, double y, double z, int delayTicks) {
            this.level = level;
            this.playerId = playerId;
            this.x = x;
            this.y = y;
            this.z = z;
            this.delayTicks = delayTicks;
        }
    }
}
