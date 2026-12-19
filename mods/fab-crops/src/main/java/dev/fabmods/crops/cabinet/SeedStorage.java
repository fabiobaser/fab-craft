package dev.fabmods.crops.cabinet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.crops.ModContent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * The seeds in a Seed Cabinet: any number of each kind. Seeds are the same kind if their stacks would stack, so each
 * genome of a crop is a kind of its own.
 */
public final class SeedStorage {
    /** One kind of seed and how many of it are stored. */
    public record Entry(ItemStack seed, long count) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        ItemStack.SINGLE_ITEM_CODEC.fieldOf("seed").forGetter(Entry::seed),
                        Codec.LONG.fieldOf("count").forGetter(Entry::count))
                .apply(instance, Entry::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Entry::seed, ByteBufCodecs.VAR_LONG, Entry::count, Entry::new);
    }

    public static final Codec<List<Entry>> LIST_CODEC = Entry.CODEC.listOf();
    public static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> LIST_STREAM_CODEC =
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list());

    /** Compares stacks by item and components, like stacking does. */
    private record Kind(ItemStack seed) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Kind kind && ItemStack.isSameItemSameComponents(seed, kind.seed);
        }

        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(seed);
        }
    }

    private final Map<Kind, Long> counts = new LinkedHashMap<>();
    private final Runnable onChange;

    /** @param onChange called after every change */
    public SeedStorage(Runnable onChange) {
        this.onChange = onChange;
    }

    /** Whether the cabinet takes this item: the items of the tag {@code fabcrops:seed_cabinet}. */
    public static boolean accepts(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModContent.SEED_CABINET_ITEMS);
    }

    /** Stores the whole stack if the cabinet takes it. Does not change the stack. */
    public boolean insert(ItemStack stack) {
        if (!accepts(stack)) {
            return false;
        }
        counts.merge(new Kind(stack.copyWithCount(1)), (long) stack.getCount(), Long::sum);
        onChange.run();
        return true;
    }

    /** Takes up to {@code amount} seeds of this kind out, and returns how many it took. */
    public long remove(ItemStack seed, long amount) {
        Kind kind = new Kind(seed);
        long stored = counts.getOrDefault(kind, 0L);
        long removed = Math.min(stored, Math.max(0, amount));
        if (removed == 0) {
            return 0;
        }
        if (removed == stored) {
            counts.remove(kind);
        } else {
            counts.put(kind, stored - removed);
        }
        onChange.run();
        return removed;
    }

    public long count(ItemStack seed) {
        return counts.getOrDefault(new Kind(seed), 0L);
    }

    public long total() {
        return counts.values().stream().mapToLong(Long::longValue).sum();
    }

    public boolean isEmpty() {
        return counts.isEmpty();
    }

    /** All kinds, in the order they came in. */
    public List<Entry> entries() {
        List<Entry> entries = new ArrayList<>(counts.size());
        counts.forEach((kind, count) -> entries.add(new Entry(kind.seed.copy(), count)));
        return entries;
    }

    /** Replaces the content. */
    public void load(List<Entry> entries) {
        counts.clear();
        for (Entry entry : entries) {
            if (entry.count() > 0 && !entry.seed().isEmpty()) {
                counts.merge(new Kind(entry.seed().copyWithCount(1)), entry.count(), Long::sum);
            }
        }
        onChange.run();
    }
}
