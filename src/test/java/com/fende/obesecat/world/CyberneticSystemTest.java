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

class CyberneticSystemTest {

    private static final String[] ALL_IDS = {
            "cybernetic_pcb", "cybernetic_wiring", "cybernetic_catalyst",
            "cybernetic_bricks", "cybernetic_brick_stairs", "cybernetic_brick_slab",
            "cybernetic_brick_wall", "cybernetic_pillar", "cybernetic_lantern",
            "cybernetic_sapling", "cybernetic_leaves", "cybernetic_log", "cybernetic_wood",
            "stripped_cybernetic_log", "stripped_cybernetic_wood", "cybernetic_planks",
            "cybernetic_stairs", "cybernetic_slab", "cybernetic_fence", "cybernetic_fence_gate",
            "cybernetic_door", "cybernetic_trapdoor", "cybernetic_button", "cybernetic_pressure_plate"
    };

    private static final String[] ALL_CONSTANTS = {
            "CYBERNETIC_PCB", "CYBERNETIC_WIRING", "CYBERNETIC_CATALYST",
            "CYBERNETIC_BRICKS", "CYBERNETIC_BRICK_STAIRS", "CYBERNETIC_BRICK_SLAB",
            "CYBERNETIC_BRICK_WALL", "CYBERNETIC_PILLAR", "CYBERNETIC_LANTERN",
            "CYBERNETIC_SAPLING", "CYBERNETIC_LEAVES", "CYBERNETIC_LOG", "CYBERNETIC_WOOD",
            "STRIPPED_CYBERNETIC_LOG", "STRIPPED_CYBERNETIC_WOOD", "CYBERNETIC_PLANKS",
            "CYBERNETIC_STAIRS", "CYBERNETIC_SLAB", "CYBERNETIC_FENCE", "CYBERNETIC_FENCE_GATE",
            "CYBERNETIC_DOOR", "CYBERNETIC_TRAPDOOR", "CYBERNETIC_BUTTON", "CYBERNETIC_PRESSURE_PLATE"
    };

    private static final String[] BLOCK_TEX = {
            "cybernetic_pcb.png", "cybernetic_wiring.png", "cybernetic_catalyst_top.png",
            "cybernetic_catalyst_side.png", "cybernetic_bricks.png", "cybernetic_pillar.png",
            "cybernetic_pillar_top.png", "cybernetic_lantern.png", "cybernetic_sapling.png",
            "cybernetic_leaves.png", "cybernetic_log.png", "cybernetic_log_top.png",
            "stripped_cybernetic_log.png", "stripped_cybernetic_log_top.png", "cybernetic_planks.png",
            "cybernetic_door_top.png", "cybernetic_door_bottom.png", "cybernetic_trapdoor.png"
    };

    @Test
    @DisplayName("Cow King defeat triggers Cybernetic Bloom and spread manager guards BlockEntities & saplings")
    void testCowKingHookAndSpreadGuards() throws Exception {
        String king = Files.readString(Path.of("src/main/java/com/fende/obesecat/entity/CowKing.java"));
        assertTrue(king.contains("CyberneticSpreadManager.triggerBossBloom"));

        String mod = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatMod.java"));
        assertTrue(mod.contains("CyberneticSpreadManager::onLevelTick"));
        assertTrue(mod.contains("CyberneticSpreadManager::onLivingDeath"));

        String spread = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/CyberneticSpreadManager.java"));
        assertTrue(spread.contains("level.getBlockEntity(pos) != null"), "Must never corrupt BlockEntities");
        assertTrue(spread.contains("state.getDestroySpeed(level, pos) < 0.0F"), "Must skip unbreakable blocks");
        assertTrue(spread.contains("ModBlocks.VISCERAL_CATALYST.get()"));
        assertTrue(spread.contains("ModBlocks.DRACONIC_CATALYST.get()"));
        assertTrue(spread.contains("ModBlocks.CYBERNETIC_CATALYST.get()"));
        assertTrue(spread.contains("ModBlocks.CYBERNETIC_PCB.get().defaultBlockState(), 2"),
                "Must update ground with flag 2 before mutating sapling above");
        assertTrue(spread.contains("ModBlocks.CYBERNETIC_SAPLING.get()"));

        String visceral = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/VisceralSpreadManager.java"));
        assertTrue(visceral.contains("ModBlocks.CYBERNETIC_CATALYST.get()"));
        String draconic = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/DraconicSpreadManager.java"));
        assertTrue(draconic.contains("ModBlocks.CYBERNETIC_CATALYST.get()"));
    }

    @Test
    @DisplayName("CyberneticSpreadManager XP clamping and tall skinny cone radius math")
    void testMathHelpers() {
        assertEquals(14, CyberneticSpreadManager.chargeForMobXp(1));
        assertEquals(20, CyberneticSpreadManager.chargeForMobXp(5));
        assertEquals(96, CyberneticSpreadManager.chargeForMobXp(200));

        double base = CyberneticTreeGrower.coneRadiusForLayer(2, 2, 13, 2.4D, 3);
        double mid = CyberneticTreeGrower.coneRadiusForLayer(7, 2, 13, 2.4D, 3);
        double nearTop = CyberneticTreeGrower.coneRadiusForLayer(12, 2, 13, 2.4D, 3);
        double tip = CyberneticTreeGrower.coneRadiusForLayer(13, 2, 13, 2.4D, 3);
        assertTrue(base > mid, "Base radius must be wider than mid canopy");
        assertTrue(mid > nearTop, "Mid canopy must be wider than near-top");
        assertTrue(nearTop > tip, "Near-top must taper down toward spire tip");
        assertEquals(0.0D, tip, 1e-9, "Cone apex must taper to 0.0");
    }

    @Test
    @DisplayName("Small and giant Cybernetic trees are tall skinny 6-connected cones with non-colliding foliage")
    void testTreeGeometryAcrossSeeds() {
        for (long seed = 1L; seed <= 20L; seed++) {
            CyberneticTreeGrower.TreePlan small = CyberneticTreeGrower.planSmallTree(RandomSource.create(seed));
            assertConePlan(small, "small seed=" + seed, 12, 15);

            CyberneticTreeGrower.TreePlan giant = CyberneticTreeGrower.planGiantTree(RandomSource.create(seed + 1000L));
            assertConePlan(giant, "giant seed=" + seed, 20, 25);
        }
    }

    private static void assertConePlan(CyberneticTreeGrower.TreePlan plan, String label, int minTopY, int maxTopY) {
        Set<BlockPos> allWood = plan.wood().keySet();
        Set<BlockPos> leaves = plan.leaves();
        assertFalse(allWood.isEmpty(), label + " has no wood");
        assertFalse(leaves.isEmpty(), label + " has no leaves");
        assertTrue(allWood.contains(BlockPos.ZERO), label + " missing trunk base (0,0,0)");

        // Wood and leaves never collide
        for (BlockPos lp : leaves) {
            assertFalse(allWood.contains(lp), label + " leaf overlaps wood at " + lp);
        }

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        int minLeafY = Integer.MAX_VALUE, maxLeafY = Integer.MIN_VALUE;
        for (BlockPos lp : leaves) {
            minX = Math.min(minX, lp.getX());
            maxX = Math.max(maxX, lp.getX());
            minZ = Math.min(minZ, lp.getZ());
            maxZ = Math.max(maxZ, lp.getZ());
            minLeafY = Math.min(minLeafY, lp.getY());
            maxLeafY = Math.max(maxLeafY, lp.getY());
        }
        int height = maxLeafY + 1;
        int maxWidth = Math.max(maxX - minX + 1, maxZ - minZ + 1);
        assertTrue(maxLeafY >= minTopY - 1 && maxLeafY <= maxTopY, label + " topY out of range: " + maxLeafY);
        assertTrue(height >= 1.9D * maxWidth,
                label + " not slender enough for tall skinny cone: height=" + height + " width=" + maxWidth);

        // Topmost leaf layer must be strictly narrower than base skirt
        int baseSpan = layerSpan(leaves, minLeafY);
        int topSpan = layerSpan(leaves, maxLeafY);
        assertTrue(topSpan < baseSpan,
                label + " topSpan (" + topSpan + ") must be smaller than baseSpan (" + baseSpan + ")");

        // 6-neighbor BFS wood continuity from (0,0,0)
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

    private static int layerSpan(Set<BlockPos> leaves, int y) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : leaves) {
            if (p.getY() != y) continue;
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
        }
        return Math.max(maxX - minX + 1, maxZ - minZ + 1);
    }

    @Test
    @DisplayName("White composite plastic-wood textures maintain bright luminance and clean naming")
    void testWhiteCompositePalette() throws Exception {
        for (String name : new String[]{"cybernetic_log.png", "stripped_cybernetic_log.png", "cybernetic_planks.png"}) {
            BufferedImage img = ImageIO.read(Path.of("src/main/resources/assets/obesecat/textures/block/" + name).toFile());
            double sumLum = 0.0D;
            int count = 0;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int argb = img.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    if (a == 0) continue;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    sumLum += 0.2126D * r + 0.7152D * g + 0.0722D * b;
                    count++;
                }
            }
            double avgLum = sumLum / Math.max(1, count);
            assertTrue(avgLum >= 175.0D, name + " must read bright white composite plastic-wood; avgLum=" + avgLum);
        }
    }

    @Test
    @DisplayName("All 24 Cybernetic blocks are registered, tabbed, tagged, translated, and support stripping + hand-openable doors")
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

        // Door & trapdoor must be hand-openable (BlockSetType.BAMBOO, NOT IRON)
        assertTrue(blocks.contains("new DoorBlock(BlockSetType.BAMBOO"));
        assertTrue(blocks.contains("new TrapDoorBlock(BlockSetType.BAMBOO"));

        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/walls.json")).contains("cybernetic_brick_wall"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/logs.json")).contains("cybernetic_log"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/leaves.json")).contains("cybernetic_leaves"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/saplings.json")).contains("cybernetic_sapling"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/planks.json")).contains("cybernetic_planks"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/wooden_doors.json")).contains("cybernetic_door"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/tags/item/cybernetic_logs.json")).contains("stripped_cybernetic_wood"));

        assertTrue(Files.readString(Path.of("src/main/java/com/fende/obesecat/block/CyberneticLogBlock.java")).contains("ItemAbilities.AXE_STRIP"));
        assertTrue(Files.readString(Path.of("src/main/java/com/fende/obesecat/block/CyberneticLeavesBlock.java")).contains("ELECTRIC_SPARK"));
    }

    @Test
    @DisplayName("All 24 blockstates, render types, loot tables, 22 recipes, and 19 PNG textures are valid")
    void testAssetsLootRecipesAndTextures() throws Exception {
        for (String id : ALL_IDS) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/blockstates/" + id + ".json")), "Missing blockstate: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/item/" + id + ".json")), "Missing item model: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/loot_table/blocks/" + id + ".json")), "Missing loot table: " + id);
        }

        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/cybernetic_wiring.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/cybernetic_sapling.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/cybernetic_leaves.json")).contains("\"render_type\": \"cutout_mipped\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/cybernetic_door_top_left.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/cybernetic_trapdoor_bottom.json")).contains("\"render_type\": \"cutout\""));

        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/loot_table/blocks/cybernetic_leaves.json")).contains("obesecat:cybernetic_sapling"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/loot_table/blocks/cybernetic_door.json")).contains("\"half\": \"lower\""));

        String[] recipes = {
                "cybernetic_catalyst.json", "cybernetic_bricks.json",
                "cybernetic_brick_stairs.json", "cybernetic_brick_stairs_stonecutting.json",
                "cybernetic_brick_slab.json", "cybernetic_brick_slab_stonecutting.json",
                "cybernetic_brick_wall.json", "cybernetic_brick_wall_stonecutting.json",
                "cybernetic_pillar.json", "cybernetic_pillar_stonecutting.json",
                "cybernetic_lantern.json",
                "cybernetic_planks.json", "cybernetic_wood.json", "stripped_cybernetic_wood.json",
                "cybernetic_stairs.json", "cybernetic_slab.json", "cybernetic_fence.json",
                "cybernetic_fence_gate.json", "cybernetic_door.json", "cybernetic_trapdoor.json",
                "cybernetic_button.json", "cybernetic_pressure_plate.json"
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
            if (t.equals("cybernetic_wiring.png") || t.equals("cybernetic_sapling.png")
                    || t.equals("cybernetic_leaves.png") || t.equals("cybernetic_door_top.png")
                    || t.equals("cybernetic_trapdoor.png")) {
                assertTrue(clear > 0, t + " must have transparent cutout pixels");
            }
        }
        assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/textures/item/cybernetic_door.png")));
    }
}
