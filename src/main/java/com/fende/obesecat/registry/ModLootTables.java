package com.fende.obesecat.registry;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.event.LootTableLoadEvent;

public final class ModLootTables {
    private static final ResourceKey<LootTable> WARDEN_LOOT_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.withDefaultNamespace("entities/warden")
    );

    // Resolve items only when injecting a missing pool, after registration.
    enum Reward {
        TOILET("dungeon_toilet", () -> ModItems.TOILET.get()),
        CHOCOLATE_PUDDING("dungeon_chocolate_pudding", () -> ModItems.CHOCOLATE_PUDDING.get()),
        LITHIUM_DEUTERIDE_CAT_FOOD("end_city_lithium_deuteride", () -> ModItems.LITHIUM_DEUTERIDE_CAT_FOOD.get()),
        SKELETON_CROWN("end_city_skeleton_crown", () -> ModItems.SKELETON_CROWN.get()),
        HOLY_SWORD("ancient_city_holy_sword", () -> ModItems.HOLY_SWORD.get()),
        MIGHTY_SWORD("ancient_city_mighty_sword", () -> ModItems.MIGHTY_SWORD.get()),
        DARK_SWORD_BASE("ancient_city_dark_sword", () -> ModItems.DARK_SWORD_BASE.get()),
        CURSED_CLEAVER("bastion_cursed_cleaver", () -> ModItems.CURSED_CLEAVER.get()),
        VIRTS_LEG("warden_virts_leg", () -> ModItems.VIRTS_LEG.get()),
        TP_TOME("piglin_barter_tp_tome", () -> ModItems.TP_TOME.get()),
        DOMINO("shipwreck_domino", () -> ModItems.DOMINO.get());

        final String pool;
        final Supplier<Item> item;

        Reward(String pool, Supplier<Item> item) {
            this.pool = "obesecat:" + pool;
            this.item = item;
        }
    }

    record Drop(Reward reward, float chance) {}

    private static final List<Drop> BASTION = List.of(new Drop(Reward.CURSED_CLEAVER, 0.16F));
    private static final List<Drop> SHIPWRECK = List.of(new Drop(Reward.DOMINO, 0.18F));
    private static final Map<ResourceKey<LootTable>, List<Drop>> DROPS = Map.ofEntries(
            Map.entry(BuiltInLootTables.SIMPLE_DUNGEON, List.of(
                    new Drop(Reward.TOILET, 0.22F), new Drop(Reward.CHOCOLATE_PUDDING, 0.25F))),
            Map.entry(BuiltInLootTables.END_CITY_TREASURE, List.of(
                    new Drop(Reward.LITHIUM_DEUTERIDE_CAT_FOOD, 0.28F), new Drop(Reward.SKELETON_CROWN, 0.24F))),
            Map.entry(BuiltInLootTables.ANCIENT_CITY, List.of(
                    new Drop(Reward.HOLY_SWORD, 0.12F), new Drop(Reward.MIGHTY_SWORD, 0.12F),
                    new Drop(Reward.DARK_SWORD_BASE, 0.12F))),
            Map.entry(BuiltInLootTables.BASTION_TREASURE, List.of(new Drop(Reward.CURSED_CLEAVER, 0.35F))),
            Map.entry(BuiltInLootTables.BASTION_OTHER, BASTION),
            Map.entry(BuiltInLootTables.BASTION_BRIDGE, BASTION),
            Map.entry(BuiltInLootTables.BASTION_HOGLIN_STABLE, BASTION),
            Map.entry(WARDEN_LOOT_TABLE, List.of(new Drop(Reward.VIRTS_LEG, 1.0F))),
            Map.entry(BuiltInLootTables.PIGLIN_BARTERING, List.of(new Drop(Reward.TP_TOME, 0.05F))),
            Map.entry(BuiltInLootTables.SHIPWRECK_SUPPLY, SHIPWRECK),
            Map.entry(BuiltInLootTables.SHIPWRECK_TREASURE, SHIPWRECK)
    );

    static List<Drop> dropsFor(ResourceKey<LootTable> key) {
        return DROPS.getOrDefault(key, List.of());
    }

    public static void addLoot(LootTableLoadEvent event) {
        for (Drop drop : dropsFor(event.getKey())) {
            Reward reward = drop.reward();
            if (event.getTable().getPool(reward.pool) != null) continue;

            var pool = LootPool.lootPool().name(reward.pool).setRolls(ConstantValue.exactly(1.0F));
            if (drop.chance() < 1.0F) {
                pool.when(LootItemRandomChanceCondition.randomChance(drop.chance()));
            }
            event.getTable().addPool(pool.add(LootItem.lootTableItem(reward.item.get())).build());
        }
    }

    private ModLootTables() {}
}
