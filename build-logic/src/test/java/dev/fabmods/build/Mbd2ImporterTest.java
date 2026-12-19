package dev.fabmods.build;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

        Nbt.Root imported = Nbt.read(mod.resolve("mine/mine.mb"));
        assertEquals("file(./ldlib2/assets/fabcore/mbd2/predicate/states_iron.predicate.nbt)",
                imported.tag().get("data").get("predicate").string());
        assertTrue(Files.isRegularFile(mod.resolve("mine/states_iron.predicate.nbt")));
        assertFalse(Files.exists(mod.resolve("machine")));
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

        assertTrue(Files.isRegularFile(mod.resolve("mine/mine.rt")));
    }

    @Test
    void layoutPutsFilesOfAFolderInPlace() throws IOException {
        Path source = dir.resolve("mbd2");
        Path folder = source.resolve("mine");
        Files.createDirectories(folder);
        for (String file : List.of("mine.bbmodel", "mine.json", "mine.geo.json", "mine.animation.json", "mine.png", "mine.png.mcmeta", "mine.mb", "x.predicate.nbt")) {
            Files.writeString(folder.resolve(file), file);
        }
        Path assets = dir.resolve("out/assets/fabcore");

        Mbd2Layout.assemble(source, assets);

        assertTrue(Files.isRegularFile(assets.resolve("models/block/multiblock/mine.json")));
        assertTrue(Files.isRegularFile(assets.resolve("geo/mine.geo.json")));
        assertTrue(Files.isRegularFile(assets.resolve("animations/mine.animation.json")));
        assertFalse(Files.exists(assets.resolve("models/block/multiblock/mine.geo.json")));
        assertTrue(Files.isRegularFile(assets.resolve("textures/block/multiblock/mine/mine.png")));
        assertTrue(Files.isRegularFile(assets.resolve("textures/block/multiblock/mine/mine.png.mcmeta")));
        assertTrue(Files.isRegularFile(assets.resolve("mbd2/multiblock/mine.mb")));
        assertTrue(Files.isRegularFile(assets.resolve("mbd2/predicate/x.predicate.nbt")));
        assertFalse(Files.exists(assets.resolve("models/block/multiblock/mine.bbmodel")));
    }

    @Test
    void layoutAllowsEqualCopiesButNotDifferentFilesInOnePlace() throws IOException {
        Path source = dir.resolve("mbd2");
        Files.createDirectories(source.resolve("a"));
        Files.createDirectories(source.resolve("b"));
        Files.writeString(source.resolve("a/x.predicate.nbt"), "same");
        Files.writeString(source.resolve("b/x.predicate.nbt"), "same");
        Mbd2Layout.assemble(source, dir.resolve("out1"));

        Files.writeString(source.resolve("b/x.predicate.nbt"), "other");
        assertThrows(IOException.class, () -> Mbd2Layout.assemble(source, dir.resolve("out2")));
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
