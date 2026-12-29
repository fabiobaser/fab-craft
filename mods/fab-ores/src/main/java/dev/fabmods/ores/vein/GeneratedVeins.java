package dev.fabmods.ores.vein;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The veins that really are in a dimension, saved with it. Asking {@link VeinGrid} instead would be wrong for chunks
 * that are older than the mod or than a change of the veins.
 */
public final class GeneratedVeins extends SavedData {
    private static final String FILE = FabOres.MOD_ID + "_veins";
    private static final Factory<GeneratedVeins> FACTORY = new Factory<>(GeneratedVeins::new, GeneratedVeins::load);
    /** New veins from the threads that generate chunks, until the server thread takes them. */
    private static final Map<ServerLevel, Queue<Entry>> NEW = new ConcurrentHashMap<>();

    /**
     * @param vein   ID of the vein
     * @param middle its middle
     * @param shape  its shape. Worlds from before Fab Ores 0.2.0 do not have it
     */
    public record Entry(ResourceLocation vein, BlockPos middle, Optional<Shape> shape) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("vein").forGetter(Entry::vein),
                BlockPos.CODEC.fieldOf("middle").forGetter(Entry::middle),
                Shape.CODEC.optionalFieldOf("shape").forGetter(Entry::shape)
        ).apply(i, Entry::new));

        private boolean isAt(Entry other) {
            return vein.equals(other.vein) && middle.equals(other.middle);
        }
    }

    private final Map<Long, List<Entry>> byChunk = new HashMap<>();

    public static void register() {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && NEW.containsKey(level)) {
                of(level);
            }
        });
        // A stopping server finishes chunks after its last level tick, and saves the data of a level before this event.
        NeoForge.EVENT_BUS.addListener(LevelEvent.Save.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && NEW.containsKey(level)) {
                of(level);
                level.getDataStorage().save();
            }
        });
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> {
            if (event.getLevel() instanceof ServerLevel level) {
                NEW.remove(level);
            }
        });
    }

    /** From any thread. */
    static void add(ServerLevel level, PlacedVein vein) {
        // compute, so that the queue is not taken between getting it and adding to it
        NEW.compute(level, (key, queue) -> {
            Queue<Entry> entries = queue == null ? new ConcurrentLinkedQueue<>() : queue;
            entries.add(new Entry(vein.id(), vein.middle(), Optional.of(vein.shape())));
            return entries;
        });
    }

    /** The veins of a dimension. Only on the server thread. */
    public static GeneratedVeins of(ServerLevel level) {
        GeneratedVeins veins = level.getDataStorage().computeIfAbsent(FACTORY, FILE);
        Queue<Entry> added = NEW.remove(level);
        if (added != null) {
            added.forEach(veins::put);
            veins.setDirty();
        }
        return veins;
    }

    /** The veins whose middle is at most {@code radius} chunks from this one. */
    public List<Entry> around(ChunkPos chunk, int radius) {
        List<Entry> found = new ArrayList<>();
        ChunkPos.rangeClosed(chunk, radius).forEach(pos -> found.addAll(byChunk.getOrDefault(pos.toLong(), List.of())));
        return found;
    }

    /** Each chunk of a vein puts it again. */
    public void put(Entry vein) {
        List<Entry> veins = byChunk.computeIfAbsent(new ChunkPos(vein.middle).toLong(), key -> new ArrayList<>(1));
        if (!veins.contains(vein)) {
            veins.removeIf(vein::isAt); // without its shape
            veins.add(vein);
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        List<Entry> all = byChunk.values().stream().flatMap(Collection::stream).toList();
        tag.put("veins", Entry.CODEC.listOf().encodeStart(NbtOps.INSTANCE, all).getOrThrow());
        return tag;
    }

    private static GeneratedVeins load(CompoundTag tag, HolderLookup.Provider registries) {
        GeneratedVeins veins = new GeneratedVeins();
        Entry.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get("veins")).resultOrPartial(FabOres.LOGGER::error)
                .ifPresent(all -> all.forEach(veins::put));
        veins.setDirty(false);
        return veins;
    }
}
