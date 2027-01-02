package com.fende.obesecat.world;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DoritosPawsJumpTest {

    @Test
    void jumpKinematicsClearFourBlockWall() {
        double vanillaPeak = MrKittysPawsManager.simulateJumpPeakHeight(0.42D);
        assertEquals(1.25D, vanillaPeak, 0.05D, "Vanilla single jump peak should be ~1.25 blocks");

        double boostedVel = 0.42D + MrKittysPawsManager.JUMP_STRENGTH_BONUS;
        double boostedSinglePeak = MrKittysPawsManager.simulateJumpPeakHeight(boostedVel);
        assertTrue(boostedSinglePeak > 2.20D, "Boosted single jump must clear 2 blocks cleanly, got " + boostedSinglePeak);

        double apexDoublePeak = MrKittysPawsManager.simulateDoubleJumpPeakHeight(
                boostedVel, MrKittysPawsManager.MIN_DOUBLE_JUMP_VELOCITY, 7);
        double earlyDoublePeak = MrKittysPawsManager.simulateDoubleJumpPeakHeight(
                boostedVel, MrKittysPawsManager.MIN_DOUBLE_JUMP_VELOCITY, 4);
        double lateDoublePeak = MrKittysPawsManager.simulateDoubleJumpPeakHeight(
                boostedVel, MrKittysPawsManager.MIN_DOUBLE_JUMP_VELOCITY, 8);

        assertTrue(apexDoublePeak > 4.40D, "Apex double jump should clear >4.40 blocks, got " + apexDoublePeak);
        assertTrue(earlyDoublePeak > 4.00D, "Early double jump (tick 4) should clear >4.00 blocks, got " + earlyDoublePeak);
        assertTrue(lateDoublePeak > 4.30D, "Late double jump (tick 8) should clear >4.30 blocks, got " + lateDoublePeak);
    }

    @Test
    void managerNetworkingAndClientWiringPreserveExistingPowers() throws Exception {
        String manager = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/MrKittysPawsManager.java"));
        assertTrue(manager.contains("onLivingFall"), "Fall damage prevention must remain intact");
        assertTrue(manager.contains("onVanillaGameEvent"), "Sculk vibration silencing must remain intact");
        assertTrue(manager.contains("SculkDoritosPawsItem"), "Sculk upgrade must remain intact");
        assertTrue(manager.contains("JUMP_BOOST_MODIFIER_ID"));
        assertTrue(manager.contains("Attributes.JUMP_STRENGTH"));
        assertTrue(manager.contains("handleDoubleJump"));
        assertTrue(manager.contains("USED_DOUBLE_JUMP"));
        assertTrue(manager.contains("ParticleTypes.SCULK_SOUL"));

        String net = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModNetworking.java"));
        assertTrue(net.contains("DoritosPawsDoubleJumpPayload"));
        assertTrue(net.contains("handleDoritosPawsDoubleJump"));

        String client = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatModClient.java"));
        assertTrue(client.contains("DoritosPawsInputHandler::onClientTick"));
        assertTrue(client.contains("DoritosPawsInputHandler::onLevelUnload"));

        String main = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatMod.java"));
        assertTrue(main.contains("MrKittysPawsManager::onPlayerLoggedOut"));
        assertTrue(main.contains("MrKittysPawsManager::onLevelUnload"));
    }
}
