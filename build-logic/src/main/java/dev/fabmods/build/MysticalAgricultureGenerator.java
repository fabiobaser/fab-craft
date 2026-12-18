package dev.fabmods.build;

import groovy.json.JsonSlurper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Makes the built-in data pack of Fab Crops for Mystical Agriculture (MA) from a table of all MA crops with their tier
 * and families:
 *
 * <ul>
 *   <li>one crop file per MA crop, in {@code data/mysticalagriculture/fabcrops/crop/};
 *   <li>one tag per family, in {@code data/fabcrops/tags/fabcrops/crop/};
 *   <li>files that take away MA's recipes for seeds, so that MA crops come only from breeding.
 * </ul>
 *
 * <p>The table (see {@code mods/fab-crops/src/generator/mystical_agriculture.json}) has the values of each tier, the
 * members of families that are not MA crops, and the MA crops. The files are made new on every build, so changes belong
 * in the table.
 */
public final class MysticalAgricultureGenerator {
    static final String PACK = "data/fabcrops/datapacks/mystical_agriculture";
    private static final String MA = "mysticalagriculture";

    private MysticalAgricultureGenerator() {}

    /** Writes the data pack below {@code outputDir}. */
    @SuppressWarnings("unchecked")
    public static void generate(Path table, Path outputDir) {
        Map<String, Object> root;
        try {
            root = (Map<String, Object>) new JsonSlurper().parse(table.toFile(), StandardCharsets.UTF_8.name());
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Cannot read " + table + ": " + exception.getMessage(), exception);
        }
        Map<String, Map<String, Object>> tiers = (Map<String, Map<String, Object>>) root.get("tiers");
        Map<String, List<String>> otherMembers = (Map<String, List<String>>) root.get("other_members");
        Map<String, Map<String, Object>> crops = (Map<String, Map<String, Object>>) root.get("crops");

        Path pack = outputDir.resolve(PACK);
        write(pack.resolve("pack.mcmeta"), """
                {
                  "pack": {
                    "description": "Fab Crops: the crops of Mystical Agriculture",
                    "pack_format": 48
                  }
                }
                """);

        Map<String, List<String>> families = new TreeMap<>();
        otherMembers.forEach((family, members) -> families.computeIfAbsent(family, f -> new ArrayList<>())
                .addAll(members.stream().map(member -> "\"" + member + "\"").toList()));
        new TreeMap<>(crops).forEach((name, crop) -> {
            int tier = ((Number) crop.get("tier")).intValue();
            Map<String, Object> values = tiers.get(Integer.toString(tier));
            if (values == null) {
                throw new IllegalArgumentException("The crop " + name + " has tier " + tier + ", which has no values");
            }
            write(pack.resolve("data/" + MA + "/fabcrops/crop/" + name + ".json"), cropFile(name, tier, values));
            write(pack.resolve("data/" + MA + "/recipe/seed/infusion/" + name + ".json"), NO_RECIPE);
            write(pack.resolve("data/" + MA + "/recipe/seed/crafting/" + name + ".json"), NO_RECIPE);
            for (String family : (List<String>) crop.get("families")) {
                families.computeIfAbsent(family, f -> new ArrayList<>())
                        .add("{ \"id\": \"" + MA + ":" + name + "\", \"required\": false }");
            }
        });
        write(pack.resolve("data/" + MA + "/recipe/inferium_seeds.json"), NO_RECIPE);
        families.forEach((family, members) -> write(
                pack.resolve("data/fabcrops/tags/fabcrops/crop/" + family + ".json"),
                "{\n  \"values\": [\n    " + String.join(",\n    ", members) + "\n  ]\n}\n"));
    }

    /** A recipe file that is never loaded. It hides the recipe of the same name in MA. */
    static final String NO_RECIPE = """
            {
              "neoforge:conditions": [
                { "type": "neoforge:false" }
              ]
            }
            """;

    static String cropFile(String name, int tier, Map<String, Object> values) {
        String id = MA + ":" + name;
        int resilience = ((Number) values.get("resilience")).intValue();
        String hasMaterial = name.equals("inferium")
                ? ""
                : ",\n    { \"type\": \"" + MA + ":crop_has_material\", \"crop\": \"" + id + "\" }";
        String requires = tier > 1 ? "  \"requires\": { \"resilience\": { \"min\": " + resilience + " } },\n" : "";
        return """
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "%1$s" },
                    { "type": "%1$s:crop_enabled", "crop": "%2$s" }%3$s
                  ],
                  "icon": "%2$s_essence",
                  "plant": "%2$s_crop",
                  "soil": "#fabcrops:soil/%4$s_farmland",
                  "growth_seconds": %5$s,
                  "tier": %6$d,
                %7$s  "harvest": [
                    { "item": "%2$s_essence", "count": 1 }
                  ],
                  "genome": {
                    "growth": [2, 2],
                    "yield": [1, 1],
                    "fertility": [2, 2],
                    "resilience": [%8$d, %8$d]
                  }
                }
                """
                .formatted(
                        MA,
                        id,
                        hasMaterial,
                        values.get("farmland"),
                        values.get("growth_seconds"),
                        tier,
                        requires,
                        resilience);
    }

    private static void write(Path file, String text) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
