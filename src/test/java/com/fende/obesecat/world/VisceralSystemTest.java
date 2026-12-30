package com.fende.obesecat.world;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class VisceralSystemTest {

    private static final String[] BLOCK_IDS = {
            "visceral_tissue",
            "visceral_vein",
            "visceral_catalyst",
            "visceral_bricks",
            "visceral_brick_stairs",
            "visceral_brick_slab",
            "visceral_brick_wall",
            "visceral_bone_pillar",
            "visceral_gland"
    };

    private static final String[] BLOCK_CONSTANTS = {
            "VISCERAL_TISSUE",
            "VISCERAL_VEIN",
            "VISCERAL_CATALYST",
            "VISCERAL_BRICKS",
            "VISCERAL_BRICK_STAIRS",
            "VISCERAL_BRICK_SLAB",
            "VISCERAL_BRICK_WALL",
            "VISCERAL_BONE_PILLAR",
            "VISCERAL_GLAND"
    };

    private static final String[] TEXTURES = {
            "visceral_tissue.png",
            "visceral_vein.png",
            "visceral_catalyst_top.png",
            "visceral_catalyst_side.png",
            "visceral_bricks.png",
            "visceral_bone_pillar.png",
            "visceral_bone_pillar_top.png",
            "visceral_gland.png"
    };

    @Test
    @DisplayName("chargeForMobXp clamps cleanly for weak, normal, and boss XP values")
    void testChargeForMobXp() {
        assertEquals(14, VisceralSpreadManager.chargeForMobXp(0));
        assertEquals(14, VisceralSpreadManager.chargeForMobXp(3));
        assertEquals(20, VisceralSpreadManager.chargeForMobXp(5));
        assertEquals(40, VisceralSpreadManager.chargeForMobXp(10));
        assertEquals(96, VisceralSpreadManager.chargeForMobXp(100));
    }

    @Test
    @DisplayName("All 9 Visceral blocks are registered, tabbed, tagged, translated, and wired to boss/ritual/events")
    void testRegistrationsAndWiring() throws Exception {
        String blocks = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModBlocks.java"));
        String items = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModItems.java"));
        String tabs = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModCreativeTabs.java"));
        String pickaxe = Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json"));
        String hoe = Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/mineable/hoe.json"));
        String walls = Files.readString(Path.of("src/main/resources/data/minecraft/tags/block/walls.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));

        for (int i = 0; i < BLOCK_IDS.length; i++) {
            String id = BLOCK_IDS[i];
            String c = BLOCK_CONSTANTS[i];
            assertTrue(blocks.contains("\"" + id + "\""), "Missing block registration: " + id);
            assertTrue(items.contains("\"" + id + "\""), "Missing item registration: " + id);
            assertTrue(tabs.contains(c), "Missing creative tab entry: " + c);
            assertTrue(pickaxe.contains("obesecat:" + id), "Missing pickaxe tag: " + id);
            assertTrue(lang.contains("\"block.obesecat." + id + "\""), "Missing block lang: " + id);
            assertTrue(lang.contains("\"item.obesecat." + id + "\""), "Missing item lang: " + id);
        }
        assertTrue(hoe.contains("obesecat:visceral_tissue"));
        assertTrue(hoe.contains("obesecat:visceral_vein"));
        assertTrue(walls.contains("obesecat:visceral_brick_wall"));

        String mod = Files.readString(Path.of("src/main/java/com/fende/obesecat/ObeseCatMod.java"));
        assertTrue(mod.contains("VisceralSpreadManager::onLevelTick"));
        assertTrue(mod.contains("VisceralSpreadManager::onLivingDeath"));

        String carver = Files.readString(Path.of("src/main/java/com/fende/obesecat/entity/TheCarver.java"));
        assertTrue(carver.contains("VisceralSpreadManager.triggerBossBloom"));

        String cleaver = Files.readString(Path.of("src/main/java/com/fende/obesecat/item/CursedCleaverItem.java"));
        assertTrue(cleaver.contains("Blocks.SCULK_CATALYST"));
        assertTrue(cleaver.contains("ModBlocks.VISCERAL_CATALYST.get()"));

        String mgr = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/VisceralSpreadManager.java"));
        assertTrue(mgr.contains("level.getBlockEntity(pos) != null"),
                "Visceral spread must never corrupt BlockEntities (protects Counterstrike plating & containers)");
    }

    @Test
    @DisplayName("All JSON blockstates, models, loot tables, recipes, and 16x16 PNGs exist and render cleanly")
    void testAssetsRecipesAndTextures() throws Exception {
        for (String id : BLOCK_IDS) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/blockstates/" + id + ".json")),
                    "Missing blockstate: " + id);
            if (!id.equals("visceral_brick_wall")) {
                assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/block/" + id + ".json")),
                        "Missing block model: " + id);
            }
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/item/" + id + ".json")),
                    "Missing item model: " + id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/loot_table/blocks/" + id + ".json")),
                    "Missing loot table: " + id);
        }
        for (String wallModel : new String[]{
                "visceral_brick_wall_post.json",
                "visceral_brick_wall_side.json",
                "visceral_brick_wall_side_tall.json",
                "visceral_brick_wall_inventory.json",
                "visceral_brick_slab_top.json",
                "visceral_brick_stairs_inner.json",
                "visceral_brick_stairs_outer.json",
                "visceral_bone_pillar_horizontal.json"
        }) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/block/" + wallModel)),
                    "Missing variant block model: " + wallModel);
        }

        String veinModel = Files.readString(Path.of("src/main/resources/assets/obesecat/models/block/visceral_vein.json"));
        assertTrue(veinModel.contains("\"render_type\": \"cutout\""), "visceral_vein must declare cutout render_type");

        String[] recipes = {
                "visceral_catalyst.json",
                "visceral_bricks.json",
                "visceral_brick_stairs.json",
                "visceral_brick_stairs_stonecutting.json",
                "visceral_brick_slab.json",
                "visceral_brick_slab_stonecutting.json",
                "visceral_brick_wall.json",
                "visceral_brick_wall_stonecutting.json",
                "visceral_bone_pillar.json",
                "visceral_bone_pillar_stonecutting.json",
                "visceral_gland.json"
        };
        for (String r : recipes) {
            assertTrue(Files.exists(Path.of("src/main/resources/data/obesecat/recipe/" + r)),
                    "Missing recipe: " + r);
        }

        for (String t : TEXTURES) {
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
            assertTrue(opaque > 0, "Texture has no opaque pixels: " + t);
            if (t.equals("visceral_vein.png")) {
                assertTrue(clear > 0, "visceral_vein.png must have transparent cutout gaps");
            }
        }
    }
}
