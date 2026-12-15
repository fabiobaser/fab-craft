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
 * Copies Multiblocked2 recipe types and machines of one namespace from a game instance into a mod's assets.
 *
 * <p>The editor of Multiblocked2 saves them in {@code <game dir>/ldlib2/assets/mbd2/<folder>/}. They refer to other
 * LDLib2 resources (block predicates, renderers, ...) as {@code file(./ldlib2/assets/<namespace>/<path>)}, often in
 * the editor's global folder {@code ldlib2/resources/global}, which exists only in that instance. LDLib2 reads such a
 * reference from the assets of a mod jar as well, so the importer copies each referred resource into the mod:
 * <ul>
 *     <li>a resource of the mod's own namespace keeps its path: {@code assets/<mod>/<path>};</li>
 *     <li>any other resource goes to {@code assets/<mod>/mbd2/<kind>/<file name>}, where the kind comes from the
 *     file name ({@code x.predicate.nbt} is a {@code predicate}), and the reference is changed to that place.</li>
 * </ul>
 * Resources that are NBT files are searched for references as well.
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
    private static final Pattern KIND = Pattern.compile("^.+\\.([a-z0-9_]+)\\.nbt$");

    private final Path instanceAssets;
    private final Path modAssets;
    private final String namespace;
    private final List<String> report = new ArrayList<>();
    private final Set<Path> copied = new HashSet<>();

    /**
     * @param instanceAssets {@code <game dir>/ldlib2/assets} of the instance
     * @param modAssets      {@code src/main/resources/assets/<namespace>} of the mod
     * @param namespace      the mod's namespace; only recipe types and machines whose ID is in it are imported
     */
    public Mbd2Importer(Path instanceAssets, Path modAssets, String namespace) {
        this.instanceAssets = instanceAssets;
        this.modAssets = modAssets;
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
                importDefinition(kind, file,
                        modAssets.resolve("mbd2").resolve(kind.folder()).resolve(file.getFileName().toString()));
            }
        }
        if (report.isEmpty()) {
            report.add("No recipe type or machine with an ID in the namespace " + namespace + " found in " + instanceAssets.resolve("mbd2"));
        }
        return report;
    }

    private void importDefinition(Kind kind, Path source, Path target) throws IOException {
        Nbt.Root root = Nbt.read(source);
        Nbt.Tag tag = root.tag();
        for (String key : kind.idPath()) {
            tag = tag == null ? null : tag.get(key);
        }
        String id = tag == null ? null : tag.string();
        if (id == null || !id.startsWith(namespace + ":")) {
            return;
        }
        Nbt.write(target, rewrite(root, source));
        report.add(id + ": " + modAssets.relativize(target));
    }

    private Nbt.Root rewrite(Nbt.Root root, Path source) throws IOException {
        List<IOException> errors = new ArrayList<>();
        Nbt.Tag tag = Nbt.mapStrings(root.tag(), value -> {
            try {
                return rewriteReference(value, source);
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

    /** Copies the resource a string refers to into the mod, and returns the reference to the copy. */
    private String rewriteReference(String value, Path referrer) throws IOException {
        Matcher matcher = FILE_REFERENCE.matcher(value);
        if (!matcher.matches()) {
            return value;
        }
        String referenceNamespace = matcher.group(1);
        String path = matcher.group(2);
        Path source = instanceAssets.resolve(referenceNamespace).resolve(path);
        String targetPath;
        if (referenceNamespace.equals(namespace)) {
            targetPath = path;
        } else {
            String name = source.getFileName().toString();
            Matcher kind = KIND.matcher(name);
            targetPath = "mbd2/" + (kind.matches() ? kind.group(1) : "resource") + "/" + name;
        }
        Path target = modAssets.resolve(targetPath);
        if (!Files.isRegularFile(source)) {
            if (!Files.isRegularFile(target)) {
                report.add("Missing: " + value + ", referred to in " + referrer.getFileName());
            }
        } else if (copied.add(source)) {
            if (source.getFileName().toString().endsWith(".nbt")) {
                Nbt.write(target, rewrite(Nbt.read(source), source));
            } else {
                Files.createDirectories(target.getParent());
                Files.copy(source, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            report.add("  Resource: " + modAssets.relativize(target));
        }
        return "file(./ldlib2/assets/" + namespace + "/" + targetPath + ")";
    }
}
