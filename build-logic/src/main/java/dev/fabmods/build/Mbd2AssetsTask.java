package dev.fabmods.build;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/** Puts the files of the Multiblocked2 folders ({@code src/main/mbd2/<name>/}) into the mod's assets; see {@link Mbd2Layout}. */
@CacheableTask
public abstract class Mbd2AssetsTask extends DefaultTask {
    /** {@code src/main/mbd2}: one folder per machine or recipe type. */
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract DirectoryProperty getSourceDir();

    @Input
    public abstract Property<String> getNamespace();

    /** Resource root: the files go to {@code assets/<namespace>/...} below it. */
    @OutputDirectory
    public abstract DirectoryProperty getOutputDir();

    @TaskAction
    public void run() {
        var out = getOutputDir().get().getAsFile().toPath();
        try {
            if (Files.exists(out)) {
                try (Stream<Path> walk = Files.walk(out)) {
                    for (Path path : walk.sorted(Comparator.reverseOrder()).toList()) {
                        Files.delete(path);
                    }
                }
            }
            Mbd2Layout.assemble(getSourceDir().get().getAsFile().toPath(),
                    out.resolve("assets").resolve(getNamespace().get()));
        } catch (IOException | IllegalArgumentException e) {
            throw new GradleException(e.getMessage(), e);
        }
    }
}
