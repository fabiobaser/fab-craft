package dev.fabmods.core.compat.emi.recipedump;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Canonicalises, sorts and writes a dump. Pure Gson/JDK code without game access, so it runs on a
 * background thread and is unit-testable.
 */
final class DumpWriter {
    static final int FORMAT_VERSION = 3;

    private static final Gson GSON = new GsonBuilder().serializeNulls().disableHtmlEscaping().create();
    private static final DateTimeFormatter FILE_TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH-mm-ss").withZone(ZoneId.systemDefault());

    record Input(Path dir, JsonObject meta, List<JsonObject> categories, List<JsonObject> recipes,
            List<JsonObject> errors, Instant startedAt, Map<String, byte[]> icons) {}

    /** @param latestError why {@code latest.json} still holds the previous dump, or null */
    record Result(Path file, Path latest, int recipeCount, int errorCount, String latestError) {}

    /** Windows refuses to replace a file another process holds open, often only for a moment. */
    private static final int MOVE_ATTEMPTS = 10;
    private static final long MOVE_RETRY_MILLIS = 200;

    private record Prepared(JsonObject recipe, String category, String id, String canonical) {}

    private DumpWriter() {}

    static JsonObject error(String recipeId, String category, String kind, String message) {
        JsonObject e = new JsonObject();
        e.addProperty("recipeId", recipeId);
        e.addProperty("category", category);
        e.addProperty("kind", kind);
        e.addProperty("message", message);
        return e;
    }

    static Result write(Input input) throws IOException {
        List<JsonObject> errors = new ArrayList<>(input.errors());
        List<JsonObject> recipes = prepare(input.recipes(), errors);

        List<JsonObject> sortedErrors = new ArrayList<>(errors.size());
        for (JsonObject e : errors) {
            sortedErrors.add((JsonObject) canonical(e));
        }
        sortedErrors.sort(Comparator
                .comparing((JsonObject e) -> str(e, "recipeId"), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(e -> str(e, "category"), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(e -> str(e, "kind"), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(e -> str(e, "message"), Comparator.nullsLast(Comparator.naturalOrder())));

        Files.createDirectories(input.dir());
        writeIcons(input.dir().resolve("icons"), input.icons());
        Path target = uniqueTarget(input.dir(), FILE_TS.format(input.startedAt()));
        Path tmp = input.dir().resolve("." + target.getFileName() + ".tmp");
        try {
            try (Writer out = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8);
                 JsonWriter json = new JsonWriter(out)) {
                json.setIndent("  ");
                json.setSerializeNulls(true);
                json.setHtmlSafe(false);
                // Top-level keys in alphabetical order, like every other object in the dump.
                json.beginObject();
                json.name("categories").beginArray();
                for (JsonObject c : input.categories().stream()
                        .sorted(Comparator.comparing((JsonObject c) -> str(c, "id")))
                        .toList()) {
                    GSON.toJson(canonical(c), json);
                }
                json.endArray();
                json.name("errors").beginArray();
                for (JsonObject e : sortedErrors) {
                    GSON.toJson(e, json);
                }
                json.endArray();
                json.name("formatVersion").value(FORMAT_VERSION);
                json.name("meta");
                GSON.toJson(canonical(input.meta()), json);
                json.name("recipes").beginArray();
                for (JsonObject r : recipes) {
                    GSON.toJson(r, json);
                }
                json.endArray();
                json.endObject();
                json.flush();
            }
            move(tmp, target);
        } finally {
            Files.deleteIfExists(tmp);
        }

        Path latest = input.dir().resolve("latest.json");
        Path latestTmp = input.dir().resolve(".latest.json.tmp");
        String latestError = null;
        try {
            Files.copy(target, latestTmp, StandardCopyOption.REPLACE_EXISTING);
            move(latestTmp, latest);
        } catch (IOException e) {
            // The dump itself is complete, so this is not a failed export.
            latestError = e.toString();
        } finally {
            Files.deleteIfExists(latestTmp);
        }
        return new Result(target.toAbsolutePath(), latest.toAbsolutePath(), recipes.size(), sortedErrors.size(),
                latestError);
    }

    /**
     * Canonicalises every recipe, sorts options within slots, sorts recipes and assigns a unique
     * {@code key}. Duplicate IDs are kept (never merged) and reported in {@code errors}.
     */
    static List<JsonObject> prepare(List<JsonObject> raw, List<JsonObject> errors) {
        List<Prepared> prepared = new ArrayList<>(raw.size());
        for (JsonObject recipe : raw) {
            JsonObject c = (JsonObject) canonical(recipe);
            sortOptions(c.getAsJsonArray("inputs"));
            sortOptions(c.getAsJsonArray("catalysts"));
            prepared.add(new Prepared(c, str(c, "category"), str(c, "id"), GSON.toJson(withoutVisuals(c))));
        }
        prepared.sort(Comparator
                .comparing(Prepared::category, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Prepared::id, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Prepared::canonical));

        Map<String, Integer> idCounts = new HashMap<>();
        for (Prepared p : prepared) {
            if (p.id() != null) {
                idCounts.merge(p.id(), 1, Integer::sum);
            }
        }
        Map<String, Integer> seenKeys = new HashMap<>();
        List<JsonObject> out = new ArrayList<>(prepared.size());
        for (Prepared p : prepared) {
            String base = p.id() != null
                    ? p.id()
                    : "synthetic:" + p.category() + ":" + sha256(p.canonical()).substring(0, 16);
            int n = seenKeys.merge(base, 1, Integer::sum);
            String key = n == 1 ? base : base + "#" + n;
            if (p.id() != null && n == 2) {
                errors.add(error(p.id(), p.category(), "duplicateId",
                        "The ID occurs " + idCounts.get(p.id()) + " times; all entries were kept "
                                + "and told apart by 'key'."));
            }
            JsonObject r = p.recipe();
            r.addProperty("key", key);
            out.add((JsonObject) canonical(r));
        }
        return out;
    }

    private static void sortOptions(JsonArray slots) {
        if (slots == null) {
            return;
        }
        for (JsonElement slot : slots) {
            JsonArray options = slot.getAsJsonObject().getAsJsonArray("options");
            if (options == null) {
                continue;
            }
            List<JsonElement> list = new ArrayList<>(options.asList());
            list.sort(Comparator.comparing(option -> GSON.toJson(withoutVisuals(option))));
            JsonArray sorted = new JsonArray(list.size());
            list.forEach(sorted::add);
            slot.getAsJsonObject().add("options", sorted);
        }
    }

    /**
     * Copy without stack names and icons. Sorting and content hashes ignore them, so that keys stay
     * stable when a translation or a texture changes.
     */
    private static JsonElement withoutVisuals(JsonElement element) {
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            element.getAsJsonArray().forEach(e -> out.add(withoutVisuals(e)));
            return out;
        }
        if (!element.isJsonObject()) {
            return element;
        }
        JsonObject out = new JsonObject();
        element.getAsJsonObject().entrySet().forEach(e -> {
            switch (e.getKey()) {
                case "name", "icon" -> {}
                // Codec output and components belong to the game and may use these keys themselves.
                case "backingRecipe", "components" -> out.add(e.getKey(), e.getValue());
                default -> out.add(e.getKey(), withoutVisuals(e.getValue()));
            }
        });
        return out;
    }

    /** File names are content hashes: an existing file already has the right content. */
    private static void writeIcons(Path dir, Map<String, byte[]> icons) throws IOException {
        Files.createDirectories(dir);
        for (Map.Entry<String, byte[]> icon : icons.entrySet()) {
            Path file = dir.resolve(icon.getKey());
            if (Files.exists(file)) {
                continue;
            }
            Path tmp = dir.resolve("." + icon.getKey() + ".tmp");
            try {
                Files.write(tmp, icon.getValue());
                move(tmp, file);
            } finally {
                Files.deleteIfExists(tmp);
            }
        }
    }

    /** Deep copy with object keys sorted. Array order is kept (it is meaningful in recipe JSON). */
    static JsonElement canonical(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return JsonNull.INSTANCE;
        }
        if (element.isJsonObject()) {
            TreeMap<String, JsonElement> sorted = new TreeMap<>();
            for (Map.Entry<String, JsonElement> e : element.getAsJsonObject().entrySet()) {
                sorted.put(e.getKey(), canonical(e.getValue()));
            }
            JsonObject out = new JsonObject();
            sorted.forEach(out::add);
            return out;
        }
        if (element.isJsonArray()) {
            JsonArray in = element.getAsJsonArray();
            JsonArray out = new JsonArray(in.size());
            for (JsonElement e : in) {
                out.add(canonical(e));
            }
            return out;
        }
        return element; // primitives are immutable
    }

    private static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || e.isJsonNull() ? null : e.getAsString();
    }

    private static Path uniqueTarget(Path dir, String ts) {
        Path p = dir.resolve("recipes-" + ts + ".json");
        for (int i = 2; Files.exists(p); i++) {
            p = dir.resolve("recipes-" + ts + "-" + i + ".json");
        }
        return p;
    }

    private static void move(Path from, Path to) throws IOException {
        for (int attempt = 1; attempt < MOVE_ATTEMPTS; attempt++) {
            try {
                replace(from, to);
                return;
            } catch (FileSystemException e) {
                try {
                    Thread.sleep(MOVE_RETRY_MILLIS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
        replace(from, to);
    }

    private static void replace(Path from, Path to) throws IOException {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String sha256(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
