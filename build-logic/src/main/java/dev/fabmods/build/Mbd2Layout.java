package dev.fabmods.build;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Where the files of a Multiblocked2 folder in the repository go in the mod's assets.
 *
 * <p>In the repository, everything that belongs to one machine or recipe type is in one folder,
 * {@code src/main/mbd2/<name>/}: the Blockbench file, the exported model, the textures, the definition and the LDLib2
 * resources it refers to. Minecraft and Multiblocked2 expect these files in fixed places, so the build puts each file
 * where it belongs, by its kind:
 * <table>
 *     <tr><td>{@code *.bbmodel}</td><td>left out</td></tr>
 *     <tr><td>{@code *.geo.json}</td><td>{@code geo/<file>}, where GeckoLib loads models</td></tr>
 *     <tr><td>{@code *.animation.json}</td><td>{@code animations/<file>}, where GeckoLib loads animations</td></tr>
 *     <tr><td>{@code *.json}</td><td>{@code models/block/multiblock/<file>}</td></tr>
 *     <tr><td>{@code *.png}, {@code *.png.mcmeta}</td><td>{@code textures/block/multiblock/<folder>/<file>}</td></tr>
 *     <tr><td>{@code *.rt}, {@code *.mb}, {@code *.sm}</td><td>{@code mbd2/recipe_type}, {@code mbd2/multiblock},
 *         {@code mbd2/machine}</td></tr>
 *     <tr><td>{@code *.<kind>.nbt}</td><td>{@code mbd2/<kind>/<file>}, for example {@code mbd2/predicate}</td></tr>
 * </table>
 * Paths are below {@code assets/<namespace>/}.
 */
public final class Mbd2Layout {
    private static final Pattern RESOURCE = Pattern.compile("^.+\\.([a-z0-9_]+)\\.nbt$");

    private Mbd2Layout() {
    }

    /** The place of a file below {@code assets/<namespace>/}, or null if it is left out. */
    public static String target(String folder, String file) {
        if (file.endsWith(".bbmodel")) {
            return null;
        }
        if (file.endsWith(".geo.json")) {
            return "geo/" + file;
        }
        if (file.endsWith(".animation.json")) {
            return "animations/" + file;
        }
        if (file.endsWith(".json")) {
            return "models/block/multiblock/" + file;
        }
        if (file.endsWith(".png") || file.endsWith(".png.mcmeta")) {
            return "textures/block/multiblock/" + folder + "/" + file;
        }
        for (Mbd2Importer.Kind kind : Mbd2Importer.KINDS) {
            if (file.endsWith(kind.suffix())) {
                return "mbd2/" + kind.folder() + "/" + file;
            }
        }
        String resource = resourceTarget(file);
        if (resource != null) {
            return resource;
        }
        throw new IllegalArgumentException("Unknown kind of file: " + folder + "/" + file
                + " (expected .bbmodel, .geo.json, .animation.json, .json, .png, .png.mcmeta, .rt, .mb, .sm or .<kind>.nbt)");
    }

    /** The place of an LDLib2 resource file such as {@code x.predicate.nbt}, or null if the name has no kind. */
    public static String resourceTarget(String file) {
        Matcher matcher = RESOURCE.matcher(file);
        return matcher.matches() ? "mbd2/" + matcher.group(1) + "/" + file : null;
    }

    /**
     * Copies all files of the folders in {@code source} to their places in {@code target} (which stands for
     * {@code assets/<namespace>}). Two different files for the same place are an error; equal ones are allowed, so
     * two machines may each have a copy of the same predicate.
     */
    public static void assemble(Path source, Path target) throws IOException {
        Map<String, Path> placed = new LinkedHashMap<>();
        List<Path> folders;
        try (Stream<Path> list = Files.list(source)) {
            folders = list.filter(Files::isDirectory).sorted().toList();
        }
        for (Path folder : folders) {
            List<Path> files;
            try (Stream<Path> list = Files.list(folder)) {
                files = list.filter(Files::isRegularFile).sorted().toList();
            }
            for (Path file : files) {
                String place = target(folder.getFileName().toString(), file.getFileName().toString());
                if (place == null) {
                    continue;
                }
                Path earlier = placed.putIfAbsent(place, file);
                if (earlier != null) {
                    if (!Arrays.equals(Files.readAllBytes(earlier), Files.readAllBytes(file))) {
                        throw new IOException(source.relativize(earlier) + " and " + source.relativize(file)
                                + " both go to " + place + " but differ. Rename one of them.");
                    }
                    continue;
                }
                Path out = target.resolve(place);
                Files.createDirectories(out.getParent());
                Files.copy(file, out);
            }
        }
    }
}
