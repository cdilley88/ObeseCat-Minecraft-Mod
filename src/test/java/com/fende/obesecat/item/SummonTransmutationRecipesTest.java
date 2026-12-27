package com.fende.obesecat.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SummonTransmutationRecipesTest {
    @Test
    void summonRecipesUseSharedExpensiveIngredientsAndTheirOwnCatalysts() throws Exception {
        assertRecipe("aequitas", "minecraft:soul_campfire");
        assertRecipe("praxis", "minecraft:blue_ice");
        assertRecipe("paradox", "minecraft:ender_eye");
        assertRecipe("veritas", "minecraft:amethyst_cluster");
    }

    private static void assertRecipe(String summon, String catalyst) throws Exception {
        Path file = Path.of("src/main/resources/data/obesecat/recipe", summon + "_transmutation.json");
        JsonObject recipe = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertEquals("obesecat:transmutation", recipe.get("type").getAsString(), summon);

        Map<String, Integer> inputs = new HashMap<>();
        for (var element : recipe.getAsJsonArray("ingredients")) {
            JsonObject input = element.getAsJsonObject();
            inputs.merge(input.get("item").getAsString(), input.get("count").getAsInt(), Integer::sum);
        }
        assertEquals(Map.of("minecraft:nether_star", 1, "obesecat:overdrive_powder", 1, catalyst, 1),
                inputs, summon);
        JsonObject result = recipe.getAsJsonObject("result");
        assertEquals("obesecat:" + summon, result.get("id").getAsString(), summon);
        assertEquals(1, result.get("count").getAsInt(), summon);
    }
}
