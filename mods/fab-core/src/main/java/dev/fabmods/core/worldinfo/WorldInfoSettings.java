package dev.fabmods.core.worldinfo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * What the server tells the overlay, from {@code data/fabcore/world_info/settings.json}.
 *
 * @param serverRows the rows from the server that players may see
 * @param stages the stages of the modpack in their order; the last one that is reached is the current one
 */
public record WorldInfoSettings(List<InfoRow> serverRows, List<Stage> stages) {
    public static final Codec<WorldInfoSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            InfoRow.CODEC.listOf().fieldOf("server_rows").forGetter(WorldInfoSettings::serverRows),
            Stage.CODEC.listOf().optionalFieldOf("stages", List.of()).forGetter(WorldInfoSettings::stages)
    ).apply(instance, WorldInfoSettings::new));

    private static final WorldInfoSettings NOTHING = new WorldInfoSettings(List.of(), List.of());
    private static final ResourceLocation FILE = FabCore.id("settings");
    private static volatile WorldInfoSettings current = NOTHING;

    /** The settings; without a readable file the server tells nothing. */
    public static WorldInfoSettings get() {
        return current;
    }

    /** The name of the last stage that is reached. */
    public Optional<Component> currentStage(Predicate<Stage> reached) {
        for (int i = stages.size() - 1; i >= 0; i--) {
            if (reached.test(stages.get(i))) {
                return Optional.of(stages.get(i).name());
            }
        }
        return Optional.empty();
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader(e.getRegistryAccess())));
    }

    /**
     * A stage of the modpack, reached with a stage of the quest book or with a completed quest. With neither it is where
     * everyone starts.
     */
    public record Stage(Component name, Optional<String> stage, Optional<String> quest) {
        static final Codec<Stage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.fieldOf("name").forGetter(Stage::name),
                Codec.STRING.optionalFieldOf("stage").forGetter(Stage::stage),
                Codec.STRING.optionalFieldOf("quest").forGetter(Stage::quest)
        ).apply(instance, Stage::new));
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private static final Gson GSON = new GsonBuilder().create();
        private final HolderLookup.Provider registries;

        Loader(HolderLookup.Provider registries) {
            super(GSON, "world_info");
            this.registries = registries;
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            JsonElement json = files.get(FILE);
            current = json == null ? NOTHING : CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read world_info {}: {}", FILE, error))
                    .orElse(NOTHING);
        }
    }
}
