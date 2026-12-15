package dev.fabmods.build;

import java.io.IOException;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

/** Copies the Multiblocked2 recipe types and machines of the mod's namespace from the playground instance into the mod; see {@link Mbd2Importer}. */
@DisableCachingByDefault(because = "Reads files outside the project that the editor changes")
public abstract class ImportMbd2Task extends DefaultTask {
    /** {@code <game dir>/ldlib2/assets} of the instance. */
    @Internal
    public abstract DirectoryProperty getInstanceAssets();

    /** {@code src/main/mbd2} of the mod: one folder per machine or recipe type. */
    @Internal
    public abstract DirectoryProperty getModAssets();

    @Input
    public abstract Property<String> getNamespace();

    public ImportMbd2Task() {
        getOutputs().upToDateWhen(task -> false);
    }

    @TaskAction
    public void run() {
        var instance = getInstanceAssets().get().getAsFile().toPath();
        if (!instance.toFile().isDirectory()) {
            throw new GradleException("No LDLib2 assets folder at " + instance
                    + ". Set playground_mods_dir in local.properties to the mods folder of the instance.");
        }
        try {
            var report = new Mbd2Importer(instance, getModAssets().get().getAsFile().toPath(), getNamespace().get()).run();
            report.forEach(line -> getLogger().lifecycle(line));
        } catch (IOException e) {
            throw new GradleException("Import failed: " + e.getMessage(), e);
        }
    }
}
