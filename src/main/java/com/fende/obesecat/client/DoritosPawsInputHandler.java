package com.fende.obesecat.client;

import com.fende.obesecat.network.DoritosPawsDoubleJumpPayload;
import com.fende.obesecat.world.MrKittysPawsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DoritosPawsInputHandler {
    private static boolean wasJumpDown = false;
    private static boolean canDoubleJump = false;
    private static int airborneTicks = 0;

    private DoritosPawsInputHandler() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            resetState();
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        boolean jumpDown = mc.options.keyJump.isDown();
        if (MrKittysPawsManager.isDoubleJumpResetState(player)) {
            canDoubleJump = true;
            airborneTicks = 0;
            wasJumpDown = jumpDown;
            return;
        }

        airborneTicks++;
        if (mc.screen == null
                && jumpDown
                && !wasJumpDown
                && airborneTicks >= 2
                && canDoubleJump
                && !player.isPassenger()
                && MrKittysPawsManager.canClientTriggerDoubleJump(player)) {
            MrKittysPawsManager.applyDoubleJumpVelocity(player);
            canDoubleJump = false;
            PacketDistributor.sendToServer(new DoritosPawsDoubleJumpPayload((byte) 1));
        }

        wasJumpDown = jumpDown;
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        resetState();
    }

    private static void resetState() {
        wasJumpDown = false;
        canDoubleJump = false;
        airborneTicks = 0;
    }
}
