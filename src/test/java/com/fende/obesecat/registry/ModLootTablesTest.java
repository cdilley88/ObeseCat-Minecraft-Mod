package com.fende.obesecat.registry;

import static com.fende.obesecat.registry.ModLootTables.dropsFor;
import static net.minecraft.world.level.storage.loot.BuiltInLootTables.*;
import static org.junit.jupiter.api.Assertions.*;

import com.fende.obesecat.registry.ModLootTables.Drop;
import com.fende.obesecat.registry.ModLootTables.Reward;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class ModLootTablesTest {
    @Test
    void ancientCityRollsEachSwordIndependentlyInOrder() {
        assertEquals(List.of(new Drop(Reward.HOLY_SWORD, 0.12F), new Drop(Reward.MIGHTY_SWORD, 0.12F),
                new Drop(Reward.DARK_SWORD_BASE, 0.12F)), dropsFor(ANCIENT_CITY));
    }

    @Test
    void dungeonAndEndCityHaveDistinctRewards() {
        assertEquals(List.of(new Drop(Reward.TOILET, 0.22F), new Drop(Reward.CHOCOLATE_PUDDING, 0.25F)),
                dropsFor(SIMPLE_DUNGEON));
        assertEquals(List.of(new Drop(Reward.LITHIUM_DEUTERIDE_CAT_FOOD, 0.28F),
                new Drop(Reward.SKELETON_CROWN, 0.24F)), dropsFor(END_CITY_TREASURE));
    }

    @Test
    void bastionTreasureHasHigherCleaverChance() {
        assertEquals(List.of(new Drop(Reward.CURSED_CLEAVER, 0.35F)), dropsFor(BASTION_TREASURE));
        for (var table : List.of(BASTION_OTHER, BASTION_BRIDGE, BASTION_HOGLIN_STABLE)) {
            assertEquals(List.of(new Drop(Reward.CURSED_CLEAVER, 0.16F)), dropsFor(table));
        }
    }

    @Test
    void shipwreckMapChestIsExcluded() {
        var domino = List.of(new Drop(Reward.DOMINO, 0.18F));
        assertEquals(domino, dropsFor(SHIPWRECK_SUPPLY));
        assertEquals(domino, dropsFor(SHIPWRECK_TREASURE));
        assertTrue(dropsFor(SHIPWRECK_MAP).isEmpty());
    }

    @Test
    void wardenDropIsGuaranteedAndBarterRemainsRare() {
        var warden = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("entities/warden"));
        assertEquals(List.of(new Drop(Reward.VIRTS_LEG, 1.0F)), dropsFor(warden));
        assertEquals(List.of(new Drop(Reward.TP_TOME, 0.05F)), dropsFor(PIGLIN_BARTERING));
    }

    @Test
    void rewardsUseDistinctPools() {
        assertEquals(Reward.values().length, Arrays.stream(Reward.values()).map(r -> r.pool).distinct().count());
    }
}
