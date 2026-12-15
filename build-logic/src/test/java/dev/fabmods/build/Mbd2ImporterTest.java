package dev.fabmods.build;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Mbd2ImporterTest {
    @TempDir
    Path dir;

    @Test
    void nbtIsWrittenBackUnchanged() throws IOException {
        Path file = dir.resolve("a.nbt");
        Nbt.write(file, new Nbt.Root("", compound(Map.of(
                "list", new Nbt.Tag(Nbt.LIST, new Nbt.ListValue(Nbt.INT, List.of(new Nbt.Tag(Nbt.INT, 3)))),
                "ints", new Nbt.Tag(Nbt.INT_ARRAY, new int[]{1, 2}),
                "text", new Nbt.Tag(Nbt.STRING, "ä"))), false));
        byte[] before = Files.readAllBytes(file);
        Nbt.write(file, Nbt.read(file));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void copiesMachineOfNamespaceAndItsGlobalResources() throws IOException {
        Path instance = dir.resolve("instance");
        Path mod = dir.resolve("mod");
        Path predicate = instance.resolve("ldlib2/resources/global/states_iron.predicate.nbt");
        Files.createDirectories(predicate.getParent());
        Nbt.write(predicate, new Nbt.Root("", compound(Map.of("block", new Nbt.Tag(Nbt.STRING, "minecraft:iron_block"))), false));
        writeMachine(instance.resolve("mbd2/multiblock/mine.mb"), "fabcore:mine",
                "file(./ldlib2/assets/ldlib2/resources/global/states_iron.predicate.nbt)");
        writeMachine(instance.resolve("mbd2/multiblock/other.mb"), "other:machine", "built-in(built-in:any)");

        new Mbd2Importer(instance, mod, "fabcore").run();

        Nbt.Root imported = Nbt.read(mod.resolve("mbd2/multiblock/mine.mb"));
        assertEquals("file(./ldlib2/assets/fabcore/mbd2/predicate/states_iron.predicate.nbt)",
                imported.tag().get("data").get("predicate").string());
        assertTrue(Files.isRegularFile(mod.resolve("mbd2/predicate/states_iron.predicate.nbt")));
        assertFalse(Files.exists(mod.resolve("mbd2/multiblock/other.mb")));
    }

    @Test
    void copiesRecipeTypeOfNamespace() throws IOException {
        Path instance = dir.resolve("instance");
        Path mod = dir.resolve("mod");
        Path file = instance.resolve("mbd2/recipe_type/mine.rt");
        Files.createDirectories(file.getParent());
        var recipeType = compound(Map.of("registryName", new Nbt.Tag(Nbt.STRING, "fabcore:mine")));
        Nbt.write(file, new Nbt.Root("", compound(Map.of("data", compound(Map.of("recipe_type", recipeType)))), false));

        new Mbd2Importer(instance, mod, "fabcore").run();

        assertTrue(Files.isRegularFile(mod.resolve("mbd2/recipe_type/mine.rt")));
    }

    private static void writeMachine(Path file, String id, String predicate) throws IOException {
        Files.createDirectories(file.getParent());
        var definition = compound(Map.of("id", new Nbt.Tag(Nbt.STRING, id)));
        var data = compound(Map.of("definition", definition, "predicate", new Nbt.Tag(Nbt.STRING, predicate)));
        Nbt.write(file, new Nbt.Root("", compound(Map.of("data", data)), false));
    }

    private static Nbt.Tag compound(Map<String, Nbt.Tag> entries) {
        return new Nbt.Tag(Nbt.COMPOUND, new LinkedHashMap<>(entries));
    }
}
