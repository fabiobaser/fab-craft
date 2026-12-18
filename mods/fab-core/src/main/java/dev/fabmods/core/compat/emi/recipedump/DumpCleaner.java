package dev.fabmods.core.compat.emi.recipedump;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Deletes exported files. Only files the exporter names itself are touched, so anything else in the
 * folder survives. Pure JDK code without game access.
 */
final class DumpCleaner {
    private static final Pattern DUMP =
            Pattern.compile("recipes-\\d{4}-\\d\\d-\\d\\dT\\d\\d-\\d\\d-\\d\\d(-\\d+)?\\.json");
    private static final Pattern TEMP = Pattern.compile("\\..+\\.tmp");
    private static final Pattern ICON = Pattern.compile("[0-9a-f]+\\.png");
    private static final String LATEST = "latest.json";

    /** @param failed files that could not be deleted, e.g. because another program holds them open */
    record Result(int deleted, long bytes, int failed) {}

    private DumpCleaner() {}

    /** @param keepLatest only delete timestamped dumps, keeping {@code latest.json} and all icons */
    static Result clear(Path dir, boolean keepLatest) throws IOException {
        long[] totals = new long[3];
        delete(dir, name -> DUMP.matcher(name).matches() || TEMP.matcher(name).matches()
                || (!keepLatest && name.equals(LATEST)), totals);
        Path icons = dir.resolve("icons");
        if (!keepLatest && Files.isDirectory(icons, LinkOption.NOFOLLOW_LINKS)) {
            delete(icons, name -> ICON.matcher(name).matches() || TEMP.matcher(name).matches(), totals);
        }
        return new Result((int) totals[0], totals[1], (int) totals[2]);
    }

    private static void delete(Path dir, Predicate<String> matches, long[] totals) throws IOException {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir)) {
            for (Path file : files) {
                if (!matches.test(file.getFileName().toString())
                        || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                try {
                    long size = Files.size(file);
                    Files.delete(file);
                    totals[0]++;
                    totals[1] += size;
                } catch (IOException e) {
                    totals[2]++;
                }
            }
        }
    }
}
