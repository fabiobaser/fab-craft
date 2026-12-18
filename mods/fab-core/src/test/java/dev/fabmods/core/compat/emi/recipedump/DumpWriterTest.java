package dev.fabmods.core.compat.emi.recipedump;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DumpWriterTest {

    private static JsonObject recipe(String id, String category, String... optionIds) {
        JsonObject r = new JsonObject();
        r.addProperty("synthetic", id == null);
        r.addProperty("id", id);
        r.addProperty("category", category);
        JsonArray inputs = new JsonArray();
        JsonObject slot = new JsonObject();
        slot.addProperty("tag", (String) null);
        slot.addProperty("amount", 1);
        JsonArray options = new JsonArray();
        for (String o : optionIds) {
            JsonObject s = new JsonObject();
            s.addProperty("kind", "item");
            s.addProperty("id", o);
            s.addProperty("amount", 1);
            options.add(s);
        }
        slot.add("options", options);
        inputs.add(slot);
        r.add("inputs", inputs);
        r.add("catalysts", new JsonArray());
        r.add("outputs", new JsonArray());
        r.add("backingRecipe", null);
        return r;
    }

    private static JsonObject category(String id) {
        JsonObject c = new JsonObject();
        c.addProperty("id", id);
        c.addProperty("name", id);
        c.addProperty("icon", (String) null);
        return c;
    }

    private static List<JsonObject> sample() {
        List<JsonObject> list = new ArrayList<>();
        list.add(recipe("minecraft:b", "minecraft:crafting", "minecraft:stick", "minecraft:apple"));
        list.add(recipe(null, "emi:info", "minecraft:dirt"));
        list.add(recipe("minecraft:a", "minecraft:crafting", "minecraft:stone"));
        list.add(recipe("minecraft:a", "minecraft:crafting", "minecraft:cobblestone"));
        list.add(recipe(null, "emi:info", "minecraft:dirt"));
        return list;
    }

    @Test
    void sortsKeysOptionsAndRecipes() {
        List<JsonObject> errors = new ArrayList<>();
        List<JsonObject> out = DumpWriter.prepare(sample(), errors);

        assertEquals(5, out.size(), "no recipe may be lost");
        assertEquals("emi:info", out.get(0).get("category").getAsString());
        assertEquals("minecraft:a", out.get(2).get("id").getAsString());
        assertEquals("minecraft:b", out.get(4).get("id").getAsString());

        List<String> keys = new ArrayList<>(out.get(4).keySet());
        assertEquals(keys.stream().sorted().toList(), keys, "object keys sorted");

        JsonArray options = out.get(4).getAsJsonArray("inputs").get(0).getAsJsonObject().getAsJsonArray("options");
        assertEquals("minecraft:apple", options.get(0).getAsJsonObject().get("id").getAsString());
    }

    @Test
    void duplicateAndMissingIdsGetUniqueKeys() {
        List<JsonObject> errors = new ArrayList<>();
        List<JsonObject> out = DumpWriter.prepare(sample(), errors);
        List<String> keys = out.stream().map(r -> r.get("key").getAsString()).toList();
        assertEquals(keys.size(), keys.stream().distinct().count(), "keys unique: " + keys);
        assertTrue(keys.contains("minecraft:a"));
        assertTrue(keys.contains("minecraft:a#2"));
        assertTrue(keys.stream().anyMatch(k -> k.startsWith("synthetic:emi:info:") && k.endsWith("#2")));
        assertEquals(1, errors.size());
        assertEquals("duplicateId", errors.get(0).get("kind").getAsString());
    }

    @Test
    void deterministicRegardlessOfInputOrder(@TempDir Path dir) throws Exception {
        Instant ts = Instant.parse("2026-01-01T00:00:00Z");
        JsonObject meta = new JsonObject();
        meta.addProperty("timestamp", ts.toString());

        List<JsonObject> categories = List.of(category("minecraft:crafting"), category("emi:info"));
        List<JsonObject> a = sample();
        List<JsonObject> b = new ArrayList<>(sample());
        java.util.Collections.reverse(b);

        DumpWriter.Result r1 = DumpWriter.write(new DumpWriter.Input(dir.resolve("a"), meta, categories, a, List.of(), ts, Map.of()));
        DumpWriter.Result r2 = DumpWriter.write(new DumpWriter.Input(dir.resolve("b"), meta, categories.reversed(), b, List.of(), ts, Map.of()));

        String s1 = Files.readString(r1.file(), StandardCharsets.UTF_8);
        String s2 = Files.readString(r2.file(), StandardCharsets.UTF_8);
        assertEquals(s1, s2);
        assertEquals(s1, Files.readString(r1.latest(), StandardCharsets.UTF_8));

        JsonObject root = JsonParser.parseString(s1).getAsJsonObject();
        assertEquals(List.of("categories", "errors", "formatVersion", "meta", "recipes"), new ArrayList<>(root.keySet()));
        assertEquals(3, root.get("formatVersion").getAsInt());
        assertEquals("emi:info",
                root.getAsJsonArray("categories").get(0).getAsJsonObject().get("id").getAsString());

        try (Stream<Path> files = Files.list(dir.resolve("a"))) {
            assertFalse(files.anyMatch(p -> p.getFileName().toString().endsWith(".tmp")), "no temp files left");
        }
    }

    @Test
    void namesAndIconsDoNotAffectKeys() {
        JsonObject plain = recipe(null, "emi:info", "minecraft:dirt");
        JsonObject named = recipe(null, "emi:info", "minecraft:dirt");
        JsonObject option = named.getAsJsonArray("inputs").get(0).getAsJsonObject()
                .getAsJsonArray("options").get(0).getAsJsonObject();
        option.addProperty("name", "Dirt");
        option.addProperty("icon", "abc.png");

        String before = DumpWriter.prepare(List.of(plain), new ArrayList<>()).get(0).get("key").getAsString();
        JsonObject after = DumpWriter.prepare(List.of(named), new ArrayList<>()).get(0);
        assertEquals(before, after.get("key").getAsString());
        assertTrue(after.toString().contains("abc.png"), "visuals stay in the output");
    }

    @Test
    void blockedLatestJsonKeepsTheDump(@TempDir Path dir) throws Exception {
        // A non-empty directory cannot be replaced, like a file another process holds open.
        Files.createDirectories(dir.resolve("latest.json").resolve("blocker"));

        DumpWriter.Result result = DumpWriter.write(
                new DumpWriter.Input(dir, new JsonObject(), List.of(), sample(), List.of(), Instant.EPOCH, Map.of()));

        assertTrue(Files.isRegularFile(result.file()));
        assertTrue(result.latestError() != null);
        assertFalse(Files.exists(dir.resolve(".latest.json.tmp")));
    }

    @Test
    void writesIcons(@TempDir Path dir) throws Exception {
        DumpWriter.write(new DumpWriter.Input(dir, new JsonObject(), List.of(), sample(), List.of(), Instant.EPOCH,
                Map.of("abc.png", new byte[] {1, 2, 3})));
        assertEquals(3, Files.size(dir.resolve("icons").resolve("abc.png")));
    }

    @Test
    void secondWriteInSameSecondDoesNotOverwrite(@TempDir Path dir) throws Exception {
        Instant ts = Instant.parse("2026-01-01T00:00:00Z");
        DumpWriter.Result r1 = DumpWriter.write(new DumpWriter.Input(dir, new JsonObject(), List.of(), sample(), List.of(), ts, Map.of()));
        DumpWriter.Result r2 = DumpWriter.write(new DumpWriter.Input(dir, new JsonObject(), List.of(), sample(), List.of(), ts, Map.of()));
        assertFalse(r1.file().equals(r2.file()));
        assertTrue(Files.exists(r1.file()));
    }
}
