package dev.fabmods.core.anchor;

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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * What the Orbital Anchor asks for and gives, from {@code data/fabcore/orbital_anchor/settings.json}.
 *
 * @param phases   the phases in their order
 * @param interval ticks between two steps of delivery and charging
 * @param buffer   ticks of the minimum power the hatches must hold before charging (re)starts
 * @param landing  where the capsules come down
 */
public record AnchorSettings(List<Phase> phases, int interval, int buffer, Landing landing) {
    private static final Codec<Long> POSITIVE_LONG = Codec.LONG.validate(v -> v > 0
            ? com.mojang.serialization.DataResult.success(v)
            : com.mojang.serialization.DataResult.error(() -> "Must be positive: " + v));

    /**
     * Items the phase needs before it charges.
     *
     * @param items any of these
     * @param count how many in all
     * @param keep  the Anchor only has to see them and does not take them
     */
    public record Delivery(List<Item> items, int count, boolean keep) {
        private static final Codec<List<Item>> ONE_OR_MORE = Codec.withAlternative(
                ExtraCodecs.nonEmptyList(BuiltInRegistries.ITEM.byNameCodec().listOf()), BuiltInRegistries.ITEM.byNameCodec(), List::of);
        static final Codec<Delivery> CODEC = RecordCodecBuilder.create(i -> i.group(
                ONE_OR_MORE.fieldOf("item").forGetter(Delivery::items),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(Delivery::count),
                Codec.BOOL.optionalFieldOf("keep", false).forGetter(Delivery::keep)
        ).apply(i, Delivery::new));

        /** The item that stands for them all. */
        public Item item() {
            return items.getFirst();
        }

        String key() {
            return BuiltInRegistries.ITEM.getKey(item()).toString();
        }
    }

    /**
     * The capsule a phase opens. The first one is free, but the player calls it too.
     *
     * @param component what every capsule holds for certain
     * @param loot      the loot table of the rest
     * @param energy    the FE for each further capsule, charged at the phase's minimum power or more
     */
    public record Capsule(ItemStack component, Optional<ResourceLocation> loot, long energy) {
        static final Codec<Capsule> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.fieldOf("component").forGetter(Capsule::component),
                ResourceLocation.CODEC.optionalFieldOf("loot").forGetter(Capsule::loot),
                POSITIVE_LONG.fieldOf("energy").forGetter(Capsule::energy)
        ).apply(i, Capsule::new));
    }

    /**
     * @param name       part of the translation key {@code fabcore.orbital_anchor.phase.<name>}
     * @param deliveries the items, at most {@value AnchorScreen#SLOTS}
     * @param energy     the FE of the phase
     * @param minPower   FE per tick below which charging pauses
     * @param capsule    what the ship drops at the end
     * @param landing    where capsules come down once this phase is done, also those of earlier phases
     * @param ship       whether the ship herself comes down at the end
     */
    public record Phase(String name, List<Delivery> deliveries, long energy, long minPower, Optional<Capsule> capsule,
                        Optional<Accuracy> landing, boolean ship) {
        static final Codec<Phase> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("name").forGetter(Phase::name),
                Delivery.CODEC.listOf(0, AnchorScreen.SLOTS).fieldOf("deliveries").forGetter(Phase::deliveries),
                POSITIVE_LONG.fieldOf("energy").forGetter(Phase::energy),
                POSITIVE_LONG.fieldOf("min_energy_per_tick").forGetter(Phase::minPower),
                Capsule.CODEC.optionalFieldOf("capsule").forGetter(Phase::capsule),
                Accuracy.CODEC.optionalFieldOf("landing").forGetter(Phase::landing),
                Codec.BOOL.optionalFieldOf("ship", false).forGetter(Phase::ship)
        ).apply(i, Phase::new));

        public String key() {
            return "fabcore.orbital_anchor.phase." + name;
        }
    }

    /**
     * @param minDistance   least distance from the Anchor, in blocks
     * @param maxDistance   greatest distance
     * @param positionError how far off the position the Anchor tells may be, on each axis
     * @param pad           whether the capsule comes down on the landing pad instead
     */
    public record Accuracy(int minDistance, int maxDistance, int positionError, boolean pad) {
        static final Codec<Accuracy> CODEC = RecordCodecBuilder.<Accuracy>create(i -> i.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("min_distance").forGetter(Accuracy::minDistance),
                ExtraCodecs.POSITIVE_INT.fieldOf("max_distance").forGetter(Accuracy::maxDistance),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("position_error").forGetter(Accuracy::positionError),
                Codec.BOOL.optionalFieldOf("pad", false).forGetter(Accuracy::pad)
        ).apply(i, Accuracy::new)).validate(l -> l.minDistance <= l.maxDistance
                ? com.mojang.serialization.DataResult.success(l)
                : com.mojang.serialization.DataResult.error(() -> "min_distance is larger than max_distance"));
    }

    /**
     * @param attempts      chunks to try before the capsule comes down beside the Anchor
     * @param chunkTimeout  ticks to wait for a chunk to load
     * @param messageRange  players this close to the Anchor are told of the landing
     */
    public record Landing(int attempts, int chunkTimeout, int messageRange) {
        static final Codec<Landing> CODEC = RecordCodecBuilder.create(i -> i.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("attempts").forGetter(Landing::attempts),
                ExtraCodecs.POSITIVE_INT.fieldOf("chunk_timeout").forGetter(Landing::chunkTimeout),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("message_range").forGetter(Landing::messageRange)
        ).apply(i, Landing::new));
    }

    public static final Codec<AnchorSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Phase.CODEC.listOf(1, 16).fieldOf("phases").forGetter(AnchorSettings::phases),
            Codec.intRange(1, 200).fieldOf("interval").forGetter(AnchorSettings::interval),
            ExtraCodecs.POSITIVE_INT.fieldOf("buffer").forGetter(AnchorSettings::buffer),
            Landing.CODEC.fieldOf("landing").forGetter(AnchorSettings::landing)
    ).apply(i, AnchorSettings::new));

    /** Where a capsule comes down when {@code done} phases are finished. */
    Accuracy accuracy(int done) {
        for (int i = Math.min(done, phases.size()) - 1; i >= 0; i--) {
            if (phases.get(i).landing().isPresent()) {
                return phases.get(i).landing().get();
            }
        }
        return new Accuracy(0, 1, 0, false);
    }

    private static final ResourceLocation FILE = FabCore.id("settings");
    private static volatile AnchorSettings current;

    /** The settings, or null if the file is missing or broken (then the Anchor stands still). */
    public static AnchorSettings get() {
        return current;
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader(e.getRegistryAccess())));
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private static final Gson GSON = new GsonBuilder().create();
        private final net.minecraft.core.HolderLookup.Provider registries;

        Loader(net.minecraft.core.HolderLookup.Provider registries) {
            super(GSON, "orbital_anchor");
            this.registries = registries;
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            JsonElement json = files.get(FILE);
            current = json == null ? null : CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read orbital_anchor {}: {}", FILE, error))
                    .orElse(null);
        }
    }
}
