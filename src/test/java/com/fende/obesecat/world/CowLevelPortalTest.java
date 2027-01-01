package com.fende.obesecat.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CowLevelPortalTest {

    @Test
    @DisplayName("Verifies Secret Cow Level dimension and dimension_type JSON define expected deepened layers")
    void testDimensionJsonDefinitions() throws Exception {
        String dimJson = Files.readString(Path.of("src/main/resources/data/obesecat/dimension/secret_cow_level.json"));
        JsonObject dim = JsonParser.parseString(dimJson).getAsJsonObject();
        assertEquals("obesecat:secret_cow_level", dim.get("type").getAsString());

        JsonObject settings = dim.getAsJsonObject("generator").getAsJsonObject("settings");
        JsonArray layers = settings.getAsJsonArray("layers");
        assertEquals(4, layers.size());
        assertLayer(layers.get(0), "minecraft:bedrock", 1);
        assertLayer(layers.get(1), "minecraft:stone", 60);
        assertLayer(layers.get(2), "minecraft:dirt", 3);
        assertLayer(layers.get(3), "minecraft:grass_block", 1);

        String dimTypeJson = Files.readString(Path.of("src/main/resources/data/obesecat/dimension_type/secret_cow_level.json"));
        JsonObject dimType = JsonParser.parseString(dimTypeJson).getAsJsonObject();
        assertEquals(-64, dimType.get("min_y").getAsInt());
        assertEquals(384, dimType.get("height").getAsInt());
    }

    @Test
    @DisplayName("Verifies CowLevelPortalManager force-loads target chunk before querying heightmap and has vertical/spiral fallbacks")
    void testPortalManagerLoadsChunkBeforeHeightmap() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/fende/obesecat/world/CowLevelPortalManager.java"));

        int chunkLoadIdx = src.indexOf("level.getChunk(x >> 4, z >> 4);");
        int heightIdx = src.indexOf("level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);");
        assertTrue(chunkLoadIdx > 0, "findTopSafeStandingPosition must call level.getChunk(x >> 4, z >> 4)");
        assertTrue(heightIdx > chunkLoadIdx, "level.getChunk must run BEFORE level.getHeight so unloaded chunks don't return min_y");

        assertTrue(src.contains("new BlockPos(x, surfaceY, z)"), "Must check surfaceY directly (first air block above ground)");
        assertTrue(src.contains("for (int y = topY; y >= minY; y--)"), "Must include full downward fallback scan");
        assertTrue(src.contains("level.getChunk(sharedSpawn.getX() >> 4, sharedSpawn.getZ() >> 4);"),
                "Overworld return spawn check must also load chunk before checking standability");
        assertTrue(src.contains("displayClientMessage"), "Portal failures should report a status message instead of failing silently");
    }

    private static void assertLayer(JsonElement element, String block, int height) {
        JsonObject obj = element.getAsJsonObject();
        assertEquals(block, obj.get("block").getAsString());
        assertEquals(height, obj.get("height").getAsInt());
    }
}
