package com.fende.obesecat.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayer;

final class GameTestPlayers {
    private GameTestPlayers() {}

    // Keep each test's inventory and cooldowns isolated without logging a client into the server.
    static FakePlayer creative(GameTestHelper helper) {
        return new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "obesecat-test")) {
            @Override
            public boolean isCreative() {
                return true;
            }
        };
    }
}
