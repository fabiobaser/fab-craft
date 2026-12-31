package dev.fabmods.ores.prospecting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * What a {@link ProspectorItem} can do: the data map {@code fabores:prospector}
 * ({@code data/<namespace>/data_maps/item/prospector.json}). It is synced, because the client shows range and energy.
 *
 * @param radius   chunks around the player's chunk it searches: 2 are 5×5 chunks
 * @param show     whether it lists the veins in the chat or marks them on the map
 * @param step     blocks a listed distance is rounded to
 * @param energy   FE per use, 0 for a prospector without energy
 * @param capacity FE it holds
 * @param cooldown ticks between two uses
 * @param minShare for one that searches a single ore: how much of it a vein needs to count, against the vein with the
 *                 largest share of it
 * @param allEnergy for one that searches a single ore: FE per use when it searches for all of them, {@code energy} if missing
 */
public record Prospector(int radius, Show show, int step, int energy, int capacity, int cooldown, float minShare, Optional<Integer> allEnergy) {
    public enum Show implements StringRepresentable {
        LIST("list"), MAP("map");

        static final Codec<Show> CODEC = StringRepresentable.fromEnum(Show::values);
        private final String name;

        Show(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final Codec<Prospector> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, 16).fieldOf("radius").forGetter(Prospector::radius),
            Show.CODEC.fieldOf("show").forGetter(Prospector::show),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("step", 1).forGetter(Prospector::step),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("energy", 0).forGetter(Prospector::energy),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("capacity", 0).forGetter(Prospector::capacity),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("cooldown", 20).forGetter(Prospector::cooldown),
            Codec.floatRange(0, 1).optionalFieldOf("min_share", 0F).forGetter(Prospector::minShare),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("all_energy").forGetter(Prospector::allEnergy)
    ).apply(i, Prospector::new));

    public static final DataMapType<Item, Prospector> DATA_MAP = DataMapType
            .builder(FabOres.id("prospector"), Registries.ITEM, CODEC)
            .synced(CODEC, true)
            .build();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(DATA_MAP));
    }

    /** The settings of this item, or null if the data map has none (then it does nothing). */
    public static Prospector of(ItemStack stack) {
        return stack.getItemHolder().getData(DATA_MAP);
    }

    /** Chunks along one side of the searched square. */
    public int side() {
        return 2 * radius + 1;
    }

    /** The distance as a listed one: rounded to {@link #step}. */
    public int rounded(double distance) {
        return (int) Math.round(distance / step) * step;
    }
}
