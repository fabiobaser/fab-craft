package dev.fabmods.build;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Copies Multiblocked2 recipe types and machines of one namespace from a game instance into the mod's repository.
 *
 * <p>Each one goes to its own folder {@code src/main/mbd2/<name>/}, named after the path of its ID; see
 * {@link Mbd2Layout} for how the build puts these folders into the jar.
 *
 * <p>The editor of Multiblocked2 saves them in {@code <game dir>/ldlib2/assets/mbd2/<folder>/}. They refer to other
 * LDLib2 resources (block predicates, renderers, ...) as {@code file(./ldlib2/assets/<namespace>/<path>)}, often in
 * the editor's global folder {@code ldlib2/resources/global}, which exists only in that instance. LDLib2 reads such a
 * reference from the assets of a mod jar as well, so the importer copies each referred resource into the folder of
 * the machine and changes the reference to where the build puts it: {@code assets/<mod>/mbd2/<kind>/<file name>},
 * where the kind comes from the file name ({@code x.predicate.nbt} is a {@code predicate}). Resources are searched for
 * references as well.
 */
public final class Mbd2Importer {
    /** Definition files of Multiblocked2: folder, file suffix, and where the ID is in the file. */
    public static final List<Kind> KINDS = List.of(
            new Kind("recipe_type", ".rt", List.of("data", "recipe_type", "registryName")),
            new Kind("multiblock", ".mb", List.of("data", "definition", "id")),
            new Kind("machine", ".sm", List.of("data", "definition", "id")));

    public record Kind(String folder, String suffix, List<String> idPath) {
    }

    private static final Pattern FILE_REFERENCE = Pattern.compile("^file\\(\\./ldlib2/assets/([a-z0-9_.-]+)/(.+)\\)$");

    private final Path instanceAssets;
    private final Path sourceRoot;
    private final String namespace;
    private final List<String> report = new ArrayList<>();

    /**
     * @param instanceAssets {@code <game dir>/ldlib2/assets} of the instance
     * @param sourceRoot     {@code src/main/mbd2} of the mod, with one folder per machine or recipe type
     * @param namespace      the mod's namespace; only recipe types and machines whose ID is in it are imported
     */
    public Mbd2Importer(Path instanceAssets, Path sourceRoot, String namespace) {
        this.instanceAssets = instanceAssets;
        this.sourceRoot = sourceRoot;
        this.namespace = namespace;
    }

    /** Imports all recipe types and machines of the namespace and returns what was done, one line each. */
    public List<String> run() throws IOException {
        for (Kind kind : KINDS) {
            Path folder = instanceAssets.resolve("mbd2").resolve(kind.folder());
            if (!Files.isDirectory(folder)) {
                continue;
            }
            List<Path> files;
            try (Stream<Path> list = Files.list(folder)) {
                files = list.filter(file -> file.getFileName().toString().endsWith(kind.suffix())).sorted().toList();
            }
            for (Path file : files) {
                importDefinition(kind, file);
            }
        }
        if (report.isEmpty()) {
            report.add("No recipe type or machine with an ID in the namespace " + namespace + " found in "
                    + instanceAssets.resolve("mbd2"));
        }
        return report;
    }

    private void importDefinition(Kind kind, Path source) throws IOException {
        Nbt.Root root = Nbt.read(source);
        Nbt.Tag tag = root.tag();
        for (String key : kind.idPath()) {
            tag = tag == null ? null : tag.get(key);
        }
        String id = tag == null ? null : tag.string();
        if (id == null || !id.startsWith(namespace + ":")) {
            return;
        }
        Path folder = sourceRoot.resolve(id.substring(namespace.length() + 1).replace('/', '_'));
        Path target = folder.resolve(source.getFileName().toString());
        Set<Path> copied = new HashSet<>();
        Nbt.write(target, rewrite(root, source, folder, copied));
        report.add(id + ": " + sourceRoot.relativize(target));
    }

    private Nbt.Root rewrite(Nbt.Root root, Path source, Path folder, Set<Path> copied) throws IOException {
        List<IOException> errors = new ArrayList<>();
        Nbt.Tag tag = Nbt.mapStrings(root.tag(), value -> {
            try {
                return rewriteReference(value, source, folder, copied);
            } catch (IOException e) {
                errors.add(e);
                return value;
            }
        });
        if (!errors.isEmpty()) {
            throw errors.getFirst();
        }
        return new Nbt.Root(root.name(), tag, root.compressed());
    }

    /** Copies the resource a string refers to into the folder, and returns the reference to where the build puts it. */
    private String rewriteReference(String value, Path referrer, Path folder, Set<Path> copied) throws IOException {
        Matcher matcher = FILE_REFERENCE.matcher(value);
        if (!matcher.matches()) {
            return value;
        }
        Path source = instanceAssets.resolve(matcher.group(1)).resolve(matcher.group(2));
        String name = source.getFileName().toString();
        String place = Mbd2Layout.resourceTarget(name);
        if (place == null) {
            report.add("  Not copied, the file name has no kind (x.<kind>.nbt): " + value);
            return value;
        }
        Path target = folder.resolve(name);
        if (!Files.isRegularFile(source)) {
            if (!Files.isRegularFile(target)) {
                report.add("  Missing: " + value + ", referred to in " + referrer.getFileName());
            }
        } else if (copied.add(target)) {
            Nbt.write(target, rewrite(Nbt.read(source), source, folder, copied));
            report.add("  Resource: " + sourceRoot.relativize(target));
        }
        return "file(./ldlib2/assets/" + namespace + "/" + place + ")";
    }
}
