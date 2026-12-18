package dev.fabmods.core.compat.emi.recipedump;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DumpCleanerTest {
    private static final List<String> OLD = List.of(
            "recipes-2026-11-27T17-00-00.json", "recipes-2026-11-27T17-00-00-2.json", ".latest.json.tmp");
    private static final List<String> CURRENT = List.of("latest.json", "icons/0a1b.png");
    private static final List<String> FOREIGN = List.of("notes.txt", "recipes-backup.json", "icons/logo.png");

    @TempDir
    Path dir;

    private void fill() throws IOException {
        Files.createDirectories(dir.resolve("icons"));
        for (List<String> group : List.of(OLD, CURRENT, FOREIGN)) {
            for (String name : group) {
                Files.writeString(dir.resolve(name), "x");
            }
        }
    }

    private void assertExists(List<String> names, boolean expected) {
        names.forEach(n -> assertEquals(expected, Files.exists(dir.resolve(n)), n));
    }

    @Test
    void clearKeepsForeignFiles() throws IOException {
        fill();
        assertEquals(new DumpCleaner.Result(5, 5, 0), DumpCleaner.clear(dir, false));
        assertExists(OLD, false);
        assertExists(CURRENT, false);
        assertExists(FOREIGN, true);
    }

    @Test
    void clearOldKeepsLatestAndIcons() throws IOException {
        fill();
        assertEquals(3, DumpCleaner.clear(dir, true).deleted());
        assertExists(OLD, false);
        assertExists(CURRENT, true);
        assertExists(FOREIGN, true);
    }

    @Test
    void missingFolderStaysMissing() throws IOException {
        Path missing = dir.resolve("nope");
        assertEquals(0, DumpCleaner.clear(missing, false).deleted());
        assertFalse(Files.exists(missing));
    }
}
