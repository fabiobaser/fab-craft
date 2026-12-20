package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import dev.fabmods.core.FabCore;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * The ID namespaces of the Multiblocked2 machines that get Fab Core's machine screen and hatch handling: always
 * {@code fabcore}, and every namespace in the files {@code data/<namespace>/fabcore/machine_namespaces.json}
 * ({@code {"namespaces": ["fabcrops"]}}) of all data packs together. The client gets a copy, because the machine screen
 * is built on both sides.
 */
public final class MachineNamespaces {
    private static final String FILE = "machine_namespaces";
    private static final Gson GSON = new GsonBuilder().create();
    private static final Codec<List<String>> FILE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.STRING.listOf().fieldOf("namespaces").forGetter(l -> l))
            .apply(instance, l -> l));

    private static volatile Set<String> namespaces = Set.of(FabCore.MOD_ID);

    private MachineNamespaces() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToClient(Sync.TYPE, Sync.CODEC, (payload, context) -> set(payload.namespaces())));
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, e -> {
            Sync sync = new Sync(List.copyOf(namespaces));
            // Fake players (game tests) have no connection that takes the payload.
            e.getRelevantPlayers().filter(p -> p.connection.hasChannel(Sync.TYPE))
                    .forEach(p -> PacketDistributor.sendToPlayer(p, sync));
        });
    }

    /** Whether the machine gets Fab Core's machine screen and hatch handling. */
    public static boolean covers(MBDMachine machine) {
        return covers(machine.getDefinition().id());
    }

    public static boolean covers(ResourceLocation machine) {
        return namespaces.contains(machine.getNamespace());
    }

    public static Set<String> all() {
        return namespaces;
    }

    private static void set(List<String> loaded) {
        Set<String> all = new LinkedHashSet<>();
        all.add(FabCore.MOD_ID);
        all.addAll(loaded);
        namespaces = Set.copyOf(all);
    }

    private record Sync(List<String> namespaces) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(FabCore.id("machine_namespaces"));
        static final StreamCodec<ByteBuf, Sync> CODEC = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())
                .map(Sync::new, Sync::namespaces);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, FabCore.MOD_ID);
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Set<String> loaded = new LinkedHashSet<>();
            files.forEach((file, json) -> {
                if (file.getPath().equals(FILE)) {
                    FILE_CODEC.parse(JsonOps.INSTANCE, json)
                            .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read {}: {}", file, error))
                            .ifPresent(loaded::addAll);
                }
            });
            set(List.copyOf(loaded));
            FabCore.LOGGER.info("Machine namespaces: {}", namespaces);
        }
    }
}
