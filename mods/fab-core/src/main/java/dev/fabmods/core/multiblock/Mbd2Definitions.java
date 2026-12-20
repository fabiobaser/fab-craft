package dev.fabmods.core.multiblock;

import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.event.MBDRegistryEvent;
import dev.fabmods.core.FabCore;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

/**
 * Registers the Multiblocked2 recipe types and machines that a mod ships: Fab Core, and every mod that calls
 * {@link #register(IEventBus, ModContainer, Class)} (Fab Crops).
 *
 * <p>Multiblocked2 itself only reads definitions from {@code <game dir>/ldlib2/assets/mbd2}. A mod's definitions
 * are in its jar under {@code assets/<mod id>/mbd2/<folder>/}, one file per recipe type or machine, and are
 * registered here, in the same folders as Multiblocked2 uses.
 *
 * <p>Multiblocked2 reads its own folder first. A definition with the same ID there wins over the one in the jar, so
 * it can be changed in the editor of a test instance while the mod still ships the older version.
 */
public final class Mbd2Definitions {
    /** Machine definition types: name in Multiblocked2, folder and file suffix. */
    private static final List<MachineType> MACHINE_TYPES = List.of(
            new MachineType("multiblock", "multiblock", ".mb"),
            new MachineType("single_machine", "machine", ".sm"));

    private static final String RECIPE_TYPE_FOLDER = "recipe_type";
    private static final String RECIPE_TYPE_SUFFIX = ".rt";

    private record MachineType(String name, String folder, String suffix) {
    }

    private Mbd2Definitions() {
    }

    public static void register(IEventBus modEventBus, ModContainer container) {
        register(modEventBus, container, FabCore.class);
    }

    /**
     * Registers the definitions in the jar of {@code container}.
     *
     * @param anchor a class of that mod: its jar is where the definition files are read from
     */
    public static void register(IEventBus modEventBus, ModContainer container, Class<?> anchor) {
        modEventBus.addListener(MBDRegistryEvent.MBDRecipeType.class, event -> registerRecipeTypes(event, container, anchor));
        modEventBus.addListener(MBDRegistryEvent.Machine.class, event -> registerMachines(event, container, anchor));
    }

    private static void registerRecipeTypes(MBDRegistryEvent.MBDRecipeType event, ModContainer container, Class<?> anchor) {
        for (String path : list(container, RECIPE_TYPE_FOLDER, RECIPE_TYPE_SUFFIX)) {
            ResourceLocation id = readId(anchor, path, tag -> tag.getCompound("data").getCompound("recipe_type")
                    .getString("registryName"));
            if (takenFromInstance(id, MBDRegistries.RECIPE_TYPES.containKey(id), path)) {
                continue;
            }
            FabCore.LOGGER.info("Registering recipe type {} from {}", id, path);
            event.registerFromResource(anchor, path);
        }
    }

    private static void registerMachines(MBDRegistryEvent.Machine event, ModContainer container, Class<?> anchor) {
        for (MachineType type : MACHINE_TYPES) {
            for (String path : list(container, type.folder(), type.suffix())) {
                ResourceLocation id = readId(anchor, path, tag -> tag.getCompound("data").getCompound("definition")
                        .getString("id"));
                if (takenFromInstance(id, MBDRegistries.MACHINE_DEFINITIONS.containKey(id), path)) {
                    continue;
                }
                FabCore.LOGGER.info("Registering machine {} from {}", id, path);
                event.registerFromResource(anchor, type.name(), path);
            }
        }
    }

    private static boolean takenFromInstance(ResourceLocation id, boolean registered, String path) {
        if (id != null && registered) {
            FabCore.LOGGER.info("{} is taken from the instance's ldlib2/assets/mbd2 folder, not from {}", id, path);
            return true;
        }
        return false;
    }

    /** The ID in the definition file, or null if the file cannot be read. */
    private static ResourceLocation readId(Class<?> anchor, String path, Function<CompoundTag, String> idOf) {
        try (InputStream in = anchor.getResourceAsStream("/assets/" + path)) {
            if (in == null) {
                return null;
            }
            return ResourceLocation.tryParse(idOf.apply(NbtIo.read(new DataInputStream(in))));
        } catch (IOException e) {
            FabCore.LOGGER.error("Cannot read the ID from {}", path, e);
            return null;
        }
    }

    /** Paths below {@code assets/} of the definition files in {@code assets/<mod id>/mbd2/<folder>}. */
    private static List<String> list(ModContainer container, String folder, String suffix) {
        String dir = container.getNamespace() + "/mbd2/" + folder;
        Path path = container.getModInfo().getOwningFile().getFile().findResource(("assets/" + dir).split("/"));
        if (!Files.isDirectory(path)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(path)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(suffix))
                    .sorted()
                    .map(name -> dir + "/" + name)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot list " + dir, e);
        }
    }
}
