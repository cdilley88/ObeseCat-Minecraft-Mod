package com.fende.obesecat.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PatchouliBookTest {
    private static final Path DATA_ROOT = Path.of("src/main/resources/data/obesecat/patchouli_books/guide_book");
    private static final Path ASSETS_ROOT = Path.of("src/main/resources/assets/obesecat/patchouli_books/guide_book");

    private static Set<Path> jsonPaths(Path root) throws IOException {
        try (var files = Files.walk(root)) {
            return files.filter(path -> path.toString().endsWith(".json"))
                    .map(root::relativize).collect(Collectors.toSet());
        }
    }

    @Test
    void guideCopiesStayInSync() throws IOException {
        Set<Path> paths = jsonPaths(ASSETS_ROOT);
        assertEquals(paths, jsonPaths(DATA_ROOT), "Guide files differ between assets and data");
        for (Path path : paths) {
            assertEquals(JsonParser.parseString(Files.readString(ASSETS_ROOT.resolve(path))),
                    JsonParser.parseString(Files.readString(DATA_ROOT.resolve(path))), path.toString());
        }
    }

    @Test
    public void testBookJsonIsValid() throws IOException {
        Path bookJson = DATA_ROOT.resolve("book.json");
        assertTrue(Files.exists(bookJson), "book.json must exist in data");
        JsonObject obj = JsonParser.parseString(Files.readString(bookJson)).getAsJsonObject();
        assertTrue(obj.has("name"));
        assertTrue(obj.has("landing_text"));

    }

    @Test
    public void testCategoriesAreValid() throws IOException {
        Path categoriesDir = ASSETS_ROOT.resolve("en_us/categories");
        assertTrue(Files.isDirectory(categoriesDir), "categories directory must exist in assets");

        List<String> expectedCategories = List.of(
                "manhattan_project.json",
                "bovine_dimension.json",
                "mythic_blades.json",
                "companion_entities.json",
                "magicite_summons.json"
        );

        for (String catFile : expectedCategories) {
            Path file = categoriesDir.resolve(catFile);
            assertTrue(Files.exists(file), "Category file " + catFile + " must exist");
            JsonObject obj = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            assertTrue(obj.has("name"));
            assertTrue(obj.has("icon"));
        }
    }

    @Test
    public void testEntriesAreValid() throws IOException {
        Path entriesDir = ASSETS_ROOT.resolve("en_us/entries");
        assertTrue(Files.isDirectory(entriesDir), "entries directory must exist in assets");

        Set<String> categories = jsonPaths(ASSETS_ROOT.resolve("en_us/categories")).stream()
                .map(path -> "obesecat:" + path.toString().replace('\\', '/').replaceFirst("\\.json$", ""))
                .collect(Collectors.toSet());
        Set<Path> entries = jsonPaths(entriesDir);
        assertFalse(entries.isEmpty(), "Entries must not be empty");
        for (Path entry : entries) {
            JsonObject obj = JsonParser.parseString(Files.readString(entriesDir.resolve(entry))).getAsJsonObject();
            assertTrue(obj.has("name"), entry + " missing 'name'");
            assertTrue(obj.has("category"), entry + " missing 'category'");
            String category = obj.get("category").getAsString();
            assertTrue(categories.contains(category), entry + " references unknown category " + category);
            assertTrue(obj.has("pages"), entry + " missing 'pages'");
            assertTrue(obj.getAsJsonArray("pages").size() > 0, entry + " has empty pages");
        }
    }
}
