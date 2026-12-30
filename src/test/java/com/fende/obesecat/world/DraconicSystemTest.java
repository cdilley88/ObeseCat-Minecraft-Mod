package com.fende.obesecat.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DraconicSystemTest {

    private static final String[] ALL_IDS = {
            "draconic_scales", "draconic_vein", "draconic_catalyst",
            "draconic_bricks", "draconic_brick_stairs", "draconic_brick_slab",
            "draconic_brick_wall", "draconic_pillar", "draconic_lantern",
            "draconic_sapling", "draconic_leaves", "draconic_log", "draconic_wood",
            "stripped_draconic_log", "stripped_draconic_wood", "draconic_planks",
            "draconic_stairs", "draconic_slab", "draconic_fence", "draconic_fence_gate",
            "draconic_door", "draconic_trapdoor", "draconic_button", "draconic_pressure_plate"
    };

    private static final String[] ALL_CONSTANTS = {
            "DRACONIC_SCALES", "DRACONIC_VEIN", "DRACONIC_CATALYST",
            "DRACONIC_BRICKS", "DRACONIC_BRICK_STAIRS", "DRACONIC_BRICK_SLAB",
            "DRACONIC_BRICK_WALL", "DRACONIC_PILLAR", "DRACONIC_LANTERN",
            "DRACONIC_SAPLING", "DRACONIC_LEAVES", "DRACONIC_LOG", "DRACONIC_WOOD",
            "STRIPPED_DRACONIC_LOG", "STRIPPED_DRACONIC_WOOD", "DRACONIC_PLANKS",
            "DRACONIC_STAIRS", "DRACONIC_SLAB", "DRACONIC_FENCE", "DRACONIC_FENCE_GATE",
            "DRACONIC_DOOR", "DRACONIC_TRAPDOOR", "DRACONIC_BUTTON", "DRACONIC_PRESSURE_PLATE"
    };

    private static final String[] BLOCK_TEX = {
            "draconic_scales.png", "draconic_vein.png", "draconic_catalyst_top.png",
            "draconic_catalyst_side.png", "draconic_bricks.png", "draconic_pillar.png",
            "draconic_pillar_top.png", "draconic_lantern.png", "draconic_sapling.png",
            "draconic_leaves.png", "draconic_log.png", "draconic_log_top.png",
            "stripped_draconic_log.png", "stripped_draconic_log_top.png", "draconic_planks.png",
            "draconic_door_top.png", "draconic_door_bottom.png", "draconic_trapdoor.png"
    };

    @Test
    @DisplayName("Skeleton King ritual is non-destructive and death triggers Draconic Bloom")
    void testSkeletonKingRitualAndBossHook() throws Exception {
        String crown = Files.readString(Path.of("src/main/java/com/fende/obesecat/item/SkeletonCrownItem.java"));
        assertTrue(crown.contains("Level.ExplosionInteraction.NONE"), "Summon blast must not destroy terrain");
        assertFalse(crown.contains("Level.ExplosionInteraction.MOB"));

        String king = Files.readString(Path.of("src/main/java/com/fende/obesecat/entity/SkeletonKing.java"));
        assertTrue(king.contains("DraconicSpreadManager.triggerBossBloom"));

        String mod = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatMod.java"));
        assertTrue(mod.contains("DraconicSpreadManager::onLevelTick"));
        assertTrue(mod.contains("DraconicSpreadManager::onLivingDeath"));

        String spread = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/DraconicSpreadManager.java"));
        assertTrue(spread.contains("level.getBlockEntity(pos) != null"), "Must never corrupt BlockEntities");
        assertTrue(spread.contains("ModBlocks.DRACONIC_SCALES.get().defaultBlockState(), 2"),
                "Must update ground with flag 2 before mutating sapling above");
        assertTrue(spread.contains("ModBlocks.DRACONIC_SAPLING.get()"));
    }

    @Test
    @DisplayName("DraconicSpreadManager XP clamping and Baobab trunk silhouette math")
    void testMathHelpers() {
        assertEquals(14, DraconicSpreadManager.chargeForMobXp(1));
        assertEquals(20, DraconicSpreadManager.chargeForMobXp(5));
        assertEquals(96, DraconicSpreadManager.chargeForMobXp(200));

        // Giant Baobab: flared roots at y=0, thick column in middle, pinched below crown
        assertTrue(DraconicTreeGrower.isInsideBaobabTrunk(2.7D, 0.0D, 0, 12, 2.15D), "Root base should flare wide");
        assertFalse(DraconicTreeGrower.isInsideBaobabTrunk(2.7D, 0.0D, 5, 12, 2.15D), "Mid trunk narrower than roots");
        assertTrue(DraconicTreeGrower.isInsideBaobabTrunk(2.0D, 0.0D, 5, 12, 2.15D), "Mid trunk should be thick solid column");
        assertFalse(DraconicTreeGrower.isInsideBaobabTrunk(2.0D, 0.0D, 11, 12, 2.15D), "Crown base should pinch slightly");
        assertFalse(DraconicTreeGrower.isInsideBaobabTrunk(0.0D, 0.0D, 12, 12, 2.15D));
    }

    @Test
    @DisplayName("All small and giant Draconic tree branches are strictly 6-connected to the trunk")
    void testTreeBranchesAreStrictlyFaceConnected() {
        for (long seed = 1L; seed <= 20L; seed++) {
            DraconicTreeGrower.TreePlan small = DraconicTreeGrower.planSmallTree(BlockPos.ZERO, RandomSource.create(seed));
            assertTrue(small.limbs().size() >= 4, "Small tree should have at least 4 limbs");
            assertStrictlyConnected(small, "small seed=" + seed, 1.5D);

            DraconicTreeGrower.TreePlan giant = DraconicTreeGrower.planGiantTree(BlockPos.ZERO, RandomSource.create(seed + 1000L));
            assertTrue(giant.limbs().size() >= 6, "Giant tree should have at least 6 limbs");
            assertStrictlyConnected(giant, "giant seed=" + seed, 3.0D);
        }
    }

    private static void assertStrictlyConnected(DraconicTreeGrower.TreePlan plan, String label, double minLimbReach) {
        Set<BlockPos> allWood = new HashSet<>();
        for (DraconicTreeGrower.WoodPlacement p : plan.trunk()) {
            allWood.add(p.pos());
        }
        double maxLimbDist = 0.0D;
        for (DraconicTreeGrower.LimbPlan limb : plan.limbs()) {
            assertFalse(limb.segments().isEmpty(), label + " had an empty limb");
            for (DraconicTreeGrower.WoodPlacement seg : limb.segments()) {
                allWood.add(seg.pos());
                maxLimbDist = Math.max(maxLimbDist, Math.hypot(seg.pos().getX(), seg.pos().getZ()));
            }
        }
        assertTrue(maxLimbDist >= minLimbReach, label + " limbs did not extend outward enough: " + maxLimbDist);
        if (plan.centerTuftPos() != null) {
            assertTrue(allWood.contains(plan.centerTuftPos()),
                    label + " centerTuftPos must touch solid wood, was " + plan.centerTuftPos());
        }

        // 6-neighbor BFS from BlockPos.ZERO (base of trunk)
        assertTrue(allWood.contains(BlockPos.ZERO), label + " missing base block");
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        visited.add(BlockPos.ZERO);
        queue.add(BlockPos.ZERO);
        while (!queue.isEmpty()) {
            BlockPos curr = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = curr.relative(dir);
                if (allWood.contains(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        assertEquals(allWood.size(), visited.size(),
                label + " has disconnected/floating wood blocks: connected=" + visited.size() + " total=" + allWood.size());
    }

    @Test
    @DisplayName("Draconic naming removes Baobab and wood textures separate gray/black bark from purple flesh")
    void testNamingAndBarkVsFleshPalette() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));
        assertTrue(lang.contains("\"block.obesecat.draconic_sapling\": \"Draconic Sapling\""));
        assertTrue(lang.contains("\"item.obesecat.draconic_sapling\": \"Draconic Sapling\""));
        assertFalse(lang.contains("Draconic Baobab Sapling"));
        assertTrue(lang.contains("\"block.obesecat.draconic_bricks\": \"Draconic Scale Bricks\""));
        assertTrue(lang.contains("\"block.obesecat.draconic_brick_stairs\": \"Draconic Scale Brick Stairs\""));
        assertTrue(lang.contains("\"block.obesecat.draconic_brick_slab\": \"Draconic Scale Brick Slab\""));
        assertTrue(lang.contains("\"block.obesecat.draconic_brick_wall\": \"Draconic Scale Brick Wall\""));
        assertTrue(lang.contains("\"block.obesecat.stripped_draconic_log\": \"Stripped Draconic Ironwood Log\""));
        assertTrue(lang.contains("\"block.obesecat.stripped_draconic_wood\": \"Stripped Draconic Ironwood\""));

        // draconic_log.png: ZERO purple pixels (neutral gray/black bark only)
        BufferedImage log = ImageIO.read(Path.of("src/main/resources/assets/obesecat/textures/block/draconic_log.png").toFile());
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int argb = log.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                assertFalse(b > g + 14 && r > g + 6,
                        "draconic_log.png must have zero purple pixels; found rgb(" + r + "," + g + "," + b + ") at " + x + "," + y);
                assertTrue(Math.abs(r - b) <= 20,
                        "draconic_log.png pixel must be neutral gray/black; found rgb(" + r + "," + g + "," + b + ") at " + x + "," + y);
            }
        }

        // stripped_draconic_log.png and draconic_planks.png: substantial purple wood-flesh pixels
        for (String name : new String[]{"stripped_draconic_log.png", "draconic_planks.png"}) {
            BufferedImage img = ImageIO.read(Path.of("src/main/resources/assets/obesecat/textures/block/" + name).toFile());
            int purpleCount = 0;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int argb = img.getRGB(x, y);
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    if (b > g + 12 && r > g + 6) {
                        purpleCount++;
                    }
                }
            }
            assertTrue(purpleCount >= 120, name + " should have substantial purple wood-flesh pixels; found " + purpleCount);
        }
    }

    @Test
    @DisplayName("All 24 Draconic blocks are registered, tabbed, tagged, translated, and support stripping + falling ash")
    void testRegistrationsAndTags() throws Exception {
        String blocks = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModBlocks.java"));
        String items = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModItems.java"));
        String tabs = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModCreativeTabs.java"));
        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));

        for (int i = 0; i < ALL_IDS.length; i++) {
            String id = ALL_IDS[i];
            String c = ALL_CONSTANTS[i];
            assertTrue(blocks.contains("\"" + id + "\""), "Missing block: " + id);
            assertTrue(items.contains("\"" + id + "\""), "Missing item: " + id);
            assertTrue(tabs.contains(c), "Missing creative tab entry: " + c);
            assertTrue(lang.contains("\"block.obesecat." + id + "\""), "Missing block lang: " + id);
            assertTrue(lang.contains("\"item.obesecat." + id + "\""), "Missing item lang: " + id);
        }

        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/walls.json")).contains("draconic_brick_wall"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/logs.json")).contains("draconic_log"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/leaves.json")).contains("draconic_leaves"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/saplings.json")).contains("draconic_sapling"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/planks.json")).contains("draconic_planks"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/wooden_doors.json")).contains("draconic_door"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/tags/item/draconic_logs.json")).contains("stripped_draconic_wood"));

        assertTrue(Files.readString(Path.of("src/main/java/com/fende/obesecat/block/DraconicLogBlock.java")).contains("ItemAbilities.AXE_STRIP"));
        assertTrue(Files.readString(Path.of("src/main/java/com/fende/obesecat/block/DraconicLeavesBlock.java")).contains("ParticleTypes.FALLING_DUST"));
    }

    @Test
    @DisplayName("All 24 blockstates, render types, loot tables, 22 recipes, and 19 PNG textures are valid")
    void testAssetsLootRecipesAndTextures() throws Exception {
        for (String id : ALL_IDS) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/blockstates/" + id + ".json")), "Missing blockstate: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/item/" + id + ".json")), "Missing item model: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/loot_table/blocks/" + id + ".json")), "Missing loot table: " + id);
        }

        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/draconic_vein.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/draconic_sapling.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/draconic_leaves.json")).contains("\"render_type\": \"cutout_mipped\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/draconic_door_top_left.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/draconic_trapdoor_bottom.json")).contains("\"render_type\": \"cutout\""));

        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/loot_table/blocks/draconic_leaves.json")).contains("obesecat:draconic_sapling"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/loot_table/blocks/draconic_door.json")).contains("\"half\": \"lower\""));

        String[] recipes = {
                "draconic_catalyst.json", "draconic_bricks.json",
                "draconic_brick_stairs.json", "draconic_brick_stairs_stonecutting.json",
                "draconic_brick_slab.json", "draconic_brick_slab_stonecutting.json",
                "draconic_brick_wall.json", "draconic_brick_wall_stonecutting.json",
                "draconic_pillar.json", "draconic_pillar_stonecutting.json",
                "draconic_lantern.json",
                "draconic_planks.json", "draconic_wood.json", "stripped_draconic_wood.json",
                "draconic_stairs.json", "draconic_slab.json", "draconic_fence.json",
                "draconic_fence_gate.json", "draconic_door.json", "draconic_trapdoor.json",
                "draconic_button.json", "draconic_pressure_plate.json"
        };
        for (String r : recipes) {
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/recipe/" + r)), "Missing recipe: " + r);
        }

        for (String t : BLOCK_TEX) {
            Path p = Path.of("src/main/resources/assets/obesecat/textures/block/" + t);
            assertTrue(Files.exists(p), "Missing texture: " + p);
            BufferedImage img = ImageIO.read(p.toFile());
            assertNotNull(img);
            assertEquals(16, img.getWidth());
            assertEquals(16, img.getHeight());
            int opaque = 0;
            int clear = 0;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int a = (img.getRGB(x, y) >>> 24) & 0xFF;
                    if (a == 255) opaque++;
                    else if (a == 0) clear++;
                }
            }
            assertTrue(opaque > 0, "Blank PNG: " + t);
            if (t.equals("draconic_vein.png") || t.equals("draconic_sapling.png")
                    || t.equals("draconic_leaves.png") || t.equals("draconic_door_top.png")
                    || t.equals("draconic_trapdoor.png")) {
                assertTrue(clear > 0, t + " must have transparent cutout pixels");
            }
        }
        assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/textures/item/draconic_door.png")));
    }
}
