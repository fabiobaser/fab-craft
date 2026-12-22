package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * The {@link MachineSettings} a machine starts with, until the player changes them on its screen:
 * {@code data/<namespace>/machine_defaults/<name>.json}. The Jumbo Dynamo voids fluids by default, so it runs on without
 * a pipe that takes its water back.
 */
public final class MachineDefaults {
    /**
     * @param machine the machine definition's ID
     * @param voids   the kinds of outputs whose void mode is on
     */
    public record Defaults(ResourceLocation machine, List<MachineSettings.Void> voids) {
        public static final Codec<Defaults> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Defaults::machine),
                MachineSettings.Void.CODEC.listOf().optionalFieldOf("void", List.of()).forGetter(Defaults::voids)
        ).apply(i, Defaults::new));
    }

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<ResourceLocation, Defaults> defaults = Map.of();

    private MachineDefaults() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
    }

    static boolean voids(MBDMachine machine, MachineSettings.Void type) {
        return voids(machine.getDefinition().id(), type);
    }

    public static boolean voids(ResourceLocation machine, MachineSettings.Void type) {
        Defaults d = defaults.get(machine);
        return d != null && d.voids().contains(type);
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "machine_defaults");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Defaults> loaded = new HashMap<>();
            files.forEach((file, json) -> Defaults.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read machine_defaults {}: {}", file, error))
                    .ifPresent(d -> loaded.put(d.machine(), d)));
            defaults = Map.copyOf(loaded);
        }
    }
}
