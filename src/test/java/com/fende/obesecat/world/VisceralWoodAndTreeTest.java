package com.fende.obesecat.world;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class VisceralWoodAndTreeTest {

    private static final String[] WOOD_AND_TREE_IDS = {
            "visceral_sapling",
            "visceral_leaves",
            "visceral_log",
            "visceral_wood",
            "stripped_visceral_log",
            "stripped_visceral_wood",
            "visceral_planks",
            "visceral_stairs",
            "visceral_slab",
            "visceral_fence",
            "visceral_fence_gate",
            "visceral_door",
            "visceral_trapdoor",
            "visceral_button",
            "visceral_pressure_plate"
    };

    private static final String[] WOOD_AND_TREE_CONSTANTS = {
            "VISCERAL_SAPLING",
            "VISCERAL_LEAVES",
            "VISCERAL_LOG",
            "VISCERAL_WOOD",
            "STRIPPED_VISCERAL_LOG",
            "STRIPPED_VISCERAL_WOOD",
            "VISCERAL_PLANKS",
            "VISCERAL_STAIRS",
            "VISCERAL_SLAB",
            "VISCERAL_FENCE",
            "VISCERAL_FENCE_GATE",
            "VISCERAL_DOOR",
            "VISCERAL_TRAPDOOR",
            "VISCERAL_BUTTON",
            "VISCERAL_PRESSURE_PLATE"
    };

    @Test
    @DisplayName("isInsideDome forms a dense flat-bottomed Socotra Dragon's Blood umbrella dome")
    void testDomeMath() {
        assertTrue(VisceralTreeGrower.isInsideDome(0.0D, 0.0D, 0.0D, 6.5D, 4.5D));
        assertTrue(VisceralTreeGrower.isInsideDome(6.0D, 0.0D, 0.0D, 6.5D, 4.5D));
        assertFalse(VisceralTreeGrower.isInsideDome(6.6D, 0.0D, 0.0D, 6.5D, 4.5D));
        assertTrue(VisceralTreeGrower.isInsideDome(0.0D, 4.4D, 0.0D, 6.5D, 4.5D));
        assertFalse(VisceralTreeGrower.isInsideDome(0.0D, -0.1D, 0.0D, 6.5D, 4.5D));
        // Taper check: rim at top must be strictly narrower than rim at base
        assertFalse(VisceralTreeGrower.isInsideDome(4.0D, 4.0D, 0.0D, 6.5D, 4.5D));
        assertTrue(VisceralTreeGrower.isInsideDome(4.0D, 0.5D, 0.0D, 6.5D, 4.5D));
    }

    @Test
    @DisplayName("All 15 wood/tree blocks are registered, tabbed, tagged, translated, and wired to sapling corruption + stripping")
    void testRegistrationsTagsAndContracts() throws Exception {
        String blocks = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModBlocks.java"));
        String items = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModItems.java"));
        String tabs = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModCreativeTabs.java"));
        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));
        String axe = Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/mineable/axe.json"));
        String hoe = Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/mineable/hoe.json"));

        for (int i = 0; i < WOOD_AND_TREE_IDS.length; i++) {
            String id = WOOD_AND_TREE_IDS[i];
            String c = WOOD_AND_TREE_CONSTANTS[i];
            assertTrue(blocks.contains("\"" + id + "\""), "Missing block: " + id);
            assertTrue(items.contains("\"" + id + "\""), "Missing item: " + id);
            assertTrue(tabs.contains(c), "Missing creative tab entry: " + c);
            assertTrue(lang.contains("\"block.obesecat." + id + "\""), "Missing block lang: " + id);
            assertTrue(lang.contains("\"item.obesecat." + id + "\""), "Missing item lang: " + id);
            if (!id.equals("visceral_sapling") && !id.equals("visceral_leaves")) {
                assertTrue(axe.contains("obesecat:" + id), "Missing axe tag: " + id);
            }
        }
        assertTrue(hoe.contains("obesecat:visceral_leaves"));

        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/logs.json")).contains("visceral_log"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/leaves.json")).contains("visceral_leaves"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/saplings.json")).contains("visceral_sapling"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/planks.json")).contains("visceral_planks"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/wooden_fences.json")).contains("visceral_fence"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/fence_gates.json")).contains("visceral_fence_gate"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/wooden_doors.json")).contains("visceral_door"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/wooden_trapdoors.json")).contains("visceral_trapdoor"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/obesecat/tags/item/visceral_logs.json")).contains("stripped_visceral_wood"));

        String spread = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/VisceralSpreadManager.java"));
        assertTrue(spread.contains("BlockTags.SAPLINGS"));
        assertTrue(spread.contains("ModBlocks.VISCERAL_SAPLING.get()"));
        assertTrue(spread.contains("convertGroundToVisceralTissue"));
        assertTrue(spread.contains("ModBlocks.VISCERAL_TISSUE.get().defaultBlockState(), 2"),
                "Ground block must update with flag 2 before mutating sapling above to prevent premature pop-out");

        assertTrue(blocks.contains("VisceralLeavesBlock"), "VISCERAL_LEAVES must use VisceralLeavesBlock");
        String leaves = Files.readString(Path.of("src/main/java/com/fende/obesecat/block/VisceralLeavesBlock.java"));
        assertTrue(leaves.contains("ParticleTypes.FALLING_DUST"), "VisceralLeavesBlock must drip crimson droplets");

        String log = Files.readString(Path.of("src/main/java/com/fende/obesecat/block/VisceralLogBlock.java"));
        assertTrue(log.contains("ItemAbilities.AXE_STRIP"));
    }

    @Test
    @DisplayName("All 15 blockstates, render types, loot tables, 11 recipes, and cutout PNG textures are valid")
    void testAssetsLootRecipesAndTextures() throws Exception {
        for (String id : WOOD_AND_TREE_IDS) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/blockstates/" + id + ".json")),
                    "Missing blockstate: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/item/" + id + ".json")),
                    "Missing item model: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/loot_table/blocks/" + id + ".json")),
                    "Missing loot table: " + id);
        }

        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/visceral_sapling.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/visceral_leaves.json")).contains("\"render_type\": \"cutout_mipped\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/visceral_door_top_left.json")).contains("\"render_type\": \"cutout\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/visceral_trapdoor_bottom.json")).contains("\"render_type\": \"cutout\""));

        String leavesLoot = Files.readString(Path.of("src/main/resources/data/obesecat/loot_table/blocks/visceral_leaves.json"));
        assertTrue(leavesLoot.contains("obesecat:visceral_sapling"));
        assertTrue(leavesLoot.contains("minecraft:shears"));

        String doorLoot = Files.readString(Path.of("src/main/resources/data/obesecat/loot_table/blocks/visceral_door.json"));
        assertTrue(doorLoot.contains("\"half\": \"lower\""));

        String[] recipes = {
                "visceral_planks.json",
                "visceral_wood.json",
                "stripped_visceral_wood.json",
                "visceral_stairs.json",
                "visceral_slab.json",
                "visceral_fence.json",
                "visceral_fence_gate.json",
                "visceral_door.json",
                "visceral_trapdoor.json",
                "visceral_button.json",
                "visceral_pressure_plate.json"
        };
        for (String r : recipes) {
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/recipe/" + r)), "Missing recipe: " + r);
        }

        String[] blockTex = {
                "visceral_sapling.png",
                "visceral_leaves.png",
                "visceral_log.png",
                "visceral_log_top.png",
                "stripped_visceral_log.png",
                "stripped_visceral_log_top.png",
                "visceral_planks.png",
                "visceral_door_top.png",
                "visceral_door_bottom.png",
                "visceral_trapdoor.png"
        };
        for (String t : blockTex) {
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
            if (t.equals("visceral_sapling.png") || t.equals("visceral_leaves.png")
                    || t.equals("visceral_door_top.png") || t.equals("visceral_trapdoor.png")) {
                assertTrue(clear > 0, t + " must contain transparent cutout pixels");
            }
        }
        assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/textures/item/visceral_door.png")));
    }
}
