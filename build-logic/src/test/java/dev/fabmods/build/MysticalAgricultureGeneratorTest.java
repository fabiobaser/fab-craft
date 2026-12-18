package dev.fabmods.build;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MysticalAgricultureGeneratorTest {
    private static final String TABLE = """
            {
              "tiers": {
                "1": { "farmland": "inferium", "growth_seconds": 1200, "resilience": 3 },
                "3": { "farmland": "tertium", "growth_seconds": 2400, "resilience": 5 }
              },
              "other_members": { "farm": ["fabcrops:wheat"] },
              "crops": {
                "inferium": { "tier": 1, "families": ["farm"] },
                "iron": { "tier": 3, "families": ["metal", "farm"] }
              }
            }
            """;

    @TempDir
    Path dir;

    @Test
    void writesCropFilesFamiliesAndHidesSeedRecipes() throws IOException {
        Path pack = generate(TABLE).resolve(MysticalAgricultureGenerator.PACK);
        assertTrue(Files.exists(pack.resolve("pack.mcmeta")));

        String iron = Files.readString(pack.resolve("data/mysticalagriculture/fabcrops/crop/iron.json"));
        assertTrue(iron.contains("\"soil\": \"#fabcrops:soil/tertium_farmland\""));
        assertTrue(iron.contains("\"tier\": 3"));
        assertTrue(iron.contains("\"requires\": { \"resilience\": { \"min\": 5 } }"));
        assertTrue(iron.contains("crop_has_material"));

        String inferium = Files.readString(pack.resolve("data/mysticalagriculture/fabcrops/crop/inferium.json"));
        assertTrue(!inferium.contains("requires") && !inferium.contains("crop_has_material"));

        String farm = Files.readString(pack.resolve("data/fabcrops/tags/fabcrops/crop/farm.json"));
        assertTrue(farm.indexOf("fabcrops:wheat") < farm.indexOf("mysticalagriculture:inferium"));
        assertTrue(farm.contains("{ \"id\": \"mysticalagriculture:iron\", \"required\": false }"));

        assertEquals(
                MysticalAgricultureGenerator.NO_RECIPE,
                Files.readString(pack.resolve("data/mysticalagriculture/recipe/seed/infusion/iron.json")));
        assertTrue(Files.exists(pack.resolve("data/mysticalagriculture/recipe/seed/crafting/iron.json")));
        assertTrue(Files.exists(pack.resolve("data/mysticalagriculture/recipe/inferium_seeds.json")));
    }

    @Test
    void aTierWithoutValuesStopsTheGenerator() {
        assertThrows(IllegalArgumentException.class, () -> generate(TABLE.replace("\"tier\": 3", "\"tier\": 2")));
    }

    private Path generate(String table) throws IOException {
        Path file = dir.resolve("table.json");
        Files.writeString(file, table);
        Path output = dir.resolve("out");
        MysticalAgricultureGenerator.generate(file, output);
        return output;
    }
}
