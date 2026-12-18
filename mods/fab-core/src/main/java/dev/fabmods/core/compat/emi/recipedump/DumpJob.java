package dev.fabmods.core.compat.emi.recipedump;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeManager;
import dev.emi.emi.runtime.EmiReloadManager;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * One export run.
 *
 * <p>Phase 1 (client thread, spread over ticks): every EMI recipe is converted into a detached
 * Gson tree. Game objects (registries, codecs, EMI stacks) are only touched here. If EMI starts a
 * reload, the world changes or the connection drops in between, the run is aborted and no file is
 * written.
 *
 * <p>Phase 2 (client thread, once per tick, only for {@link IconMode#ANIMATED}): animated icons are found and recorded, see
 * {@link StackVisuals#animate()}.
 *
 * <p>Phase 3 (writer thread): canonicalising, sorting and streaming the detached data to disk.
 */
final class DumpJob {
    /** Time budget per client tick for phase 1, so the game keeps rendering during the export. */
    private static final long TICK_BUDGET_NANOS = 15_000_000L;

    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "recipedump-writer");
        t.setDaemon(true);
        return t;
    });

    // Both fields are only read and written on the client thread.
    private static DumpJob active;
    private static boolean writing;

    private final EmiRecipeManager manager;
    private final ClientPacketListener connection;
    private final List<EmiRecipe> recipes;
    private final IconMode iconMode;
    private final StackVisuals visuals;
    private final RecipeExtractor extractor;
    private final Instant startedAt = Instant.now();
    private int index;
    /** Set once all recipes are read; the animation phase runs from then on. */
    private List<JsonObject> categories;

    private DumpJob(EmiRecipeManager manager, ClientPacketListener connection, List<EmiRecipe> recipes,
            IconMode iconMode) {
        this.iconMode = iconMode;
        this.visuals = new StackVisuals(iconMode);
        this.manager = manager;
        this.connection = connection;
        this.recipes = recipes;
        this.extractor = new RecipeExtractor(connection.registryAccess(), visuals);
    }

    /** Entry point of the command. Runs on the client thread. */
    static int start(IconMode iconMode) {
        Minecraft mc = Minecraft.getInstance();
        if (active != null || writing) {
            Chat.error("An export is already running. Please wait.");
            return 0;
        }
        ClientPacketListener connection = mc.getConnection();
        if (mc.level == null || connection == null) {
            Chat.error("No world loaded. Join a world or a server first.");
            return 0;
        }
        if (!EmiReloadManager.isLoaded()) {
            Chat.error("EMI has not finished loading (status " + EmiReloadManager.getStatus()
                    + "). Wait until EMI is done (also after /reload) and try again. "
                    + "Nothing was written.");
            return 0;
        }
        EmiRecipeManager manager = EmiApi.getRecipeManager();
        List<EmiRecipe> snapshot = new ArrayList<>(manager.getRecipes());
        if (snapshot.isEmpty()) {
            Chat.error("EMI reports 0 recipes, so it is probably not ready yet. Nothing was written.");
            return 0;
        }
        active = new DumpJob(manager, connection, snapshot, iconMode);
        Chat.info("Reading " + snapshot.size() + " recipes from EMI ...");
        return 1;
    }

    /** Entry point of {@code /recipedump clear}. Runs on the client thread. */
    static int clear(boolean keepLatest) {
        if (active != null || writing) {
            Chat.error("An export or a clear is already running. Please wait.");
            return 0;
        }
        // Blocks exports until the files are gone.
        writing = true;
        Minecraft mc = Minecraft.getInstance();
        Path dir = dumpDir();
        WRITER.execute(() -> {
            try {
                DumpCleaner.Result result = DumpCleaner.clear(dir, keepLatest);
                RecipeDump.LOGGER.info("Cleared {}: {} files, {} bytes, {} failed",
                        dir, result.deleted(), result.bytes(), result.failed());
                mc.execute(() -> {
                    writing = false;
                    Chat.info(String.format(Locale.ROOT, "Deleted %d files (%.1f MB).",
                            result.deleted(), result.bytes() / 1_000_000.0));
                    if (result.failed() > 0) {
                        Chat.error(result.failed() + " files could not be deleted. "
                                + "Are they open in another program?");
                    }
                });
            } catch (Throwable t) {
                RecipeDump.LOGGER.error("Could not clear {}", dir, t);
                mc.execute(() -> {
                    writing = false;
                    Chat.error("Clearing failed: " + t);
                });
            }
        });
        return 1;
    }

    /** Called every client tick (client thread). */
    static void tick() {
        if (active != null) {
            active.step();
        }
    }

    private void step() {
        String invalid = invalidReason();
        if (invalid != null) {
            active = null;
            visuals.close();
            Chat.error("Export aborted: " + invalid + " Es wurde nichts geschrieben.");
            RecipeDump.LOGGER.warn("Recipe dump aborted: {}", invalid);
            return;
        }
        if (categories == null) {
            readRecipes();
            return;
        }
        // Textures do not advance while the game is paused.
        if (iconMode != IconMode.ANIMATED || (!Minecraft.getInstance().isPaused() && visuals.animate())) {
            write();
        }
    }

    private void readRecipes() {
        long deadline = System.nanoTime() + TICK_BUDGET_NANOS;
        visuals.begin();
        try {
            while (index < recipes.size() && System.nanoTime() < deadline) {
                extractor.extract(recipes.get(index++));
            }
        } finally {
            visuals.end();
        }
        if (index < recipes.size()) {
            return;
        }
        // Category names need the English language too, their icons the render target.
        visuals.begin();
        try {
            categories = extractor.categories();
        } finally {
            visuals.end();
        }
        if (iconMode == IconMode.ANIMATED) {
            Chat.info("Recording animated icons (takes at least a few seconds; do not pause the game) ...");
        }
    }

    private void write() {
        // Still on the client thread: hand detached data to the writer.
        Map<String, String> files = visuals.finish();
        extractor.recipes().forEach(r -> RecipeExtractor.resolveIcons(r, files));
        categories.forEach(c -> RecipeExtractor.resolveIcons(c, files));
        RecipeDump.LOGGER.info("Recorded {} animated icons", visuals.animatedCount());
        active = null;
        writing = true;
        visuals.close();
        JsonObject meta = buildMeta();
        DumpWriter.Input input = new DumpWriter.Input(
                dumpDir(),
                meta, categories, extractor.recipes(), extractor.errors(), startedAt, visuals.icons());
        Minecraft mc = Minecraft.getInstance();
        Chat.info("Writing the file in the background ...");
        WRITER.execute(() -> {
            try {
                DumpWriter.Result result = DumpWriter.write(input);
                RecipeDump.LOGGER.info("Recipe dump written to {} ({} recipes, {} errors)",
                        result.file(), result.recipeCount(), result.errorCount());
                if (result.latestError() != null) {
                    RecipeDump.LOGGER.warn("Could not replace {}: {}", result.latest(), result.latestError());
                }
                mc.execute(() -> {
                    writing = false;
                    Chat.success(result.file(), result.recipeCount(), result.errorCount());
                    if (result.latestError() != null) {
                        Chat.error("latest.json could not be replaced and is still the old dump. "
                                + "Is it open in another program (such as the wiki dev server)? "
                                + result.latestError());
                    }
                });
            } catch (Throwable t) {
                RecipeDump.LOGGER.error("Recipe dump failed while writing", t);
                mc.execute(() -> {
                    writing = false;
                    Chat.error("Writing failed: " + t + ". No file was replaced.");
                });
            }
        });
    }

    private String invalidReason() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.getConnection() != connection) {
            return "The world or the connection changed.";
        }
        if (!EmiReloadManager.isLoaded() || EmiApi.getRecipeManager() != manager) {
            return "EMI is reloading (for example after /reload).";
        }
        return null;
    }

    private static JsonObject buildMeta() {
        JsonObject meta = new JsonObject();
        meta.addProperty("timestamp", Instant.now().toString());
        meta.addProperty("minecraftVersion", SharedConstants.getCurrentVersion().getName());
        meta.addProperty("neoforgeVersion", modVersion("neoforge"));
        JsonObject exporter = new JsonObject();
        exporter.addProperty("id", RecipeDump.EXPORTER_ID);
        exporter.addProperty("version", modVersion(RecipeDump.EXPORTER_ID));
        meta.add("exporter", exporter);
        List<IModInfo> mods = new ArrayList<>(ModList.get().getMods());
        mods.sort(Comparator.comparing(IModInfo::getModId));
        JsonArray modArray = new JsonArray();
        for (IModInfo info : mods) {
            JsonObject m = new JsonObject();
            m.addProperty("id", info.getModId());
            m.addProperty("name", info.getDisplayName());
            m.addProperty("version", info.getVersion().toString());
            modArray.add(m);
        }
        meta.add("mods", modArray);
        return meta;
    }

    private static String modVersion(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("unknown");
    }

    private static Path dumpDir() {
        return FMLPaths.GAMEDIR.get().resolve("recipe-dumps");
    }
}
