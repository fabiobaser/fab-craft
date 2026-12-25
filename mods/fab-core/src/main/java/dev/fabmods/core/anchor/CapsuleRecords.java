package dev.fabmods.core.anchor;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The capsules of a level that nobody has opened yet, so an Anchor knows it without loading their chunks. */
public final class CapsuleRecords extends SavedData {
    private static final String NAME = "fabcore_capsules";
    private final LongSet unopened = new LongOpenHashSet();

    private static CapsuleRecords of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(CapsuleRecords::new, CapsuleRecords::load), NAME);
    }

    private static CapsuleRecords load(CompoundTag tag, HolderLookup.Provider registries) {
        CapsuleRecords records = new CapsuleRecords();
        for (long pos : tag.getLongArray("unopened")) {
            records.unopened.add(pos);
        }
        return records;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("unopened", unopened.toLongArray());
        return tag;
    }

    static void landed(ServerLevel level, BlockPos pos) {
        CapsuleRecords records = of(level);
        if (records.unopened.add(pos.asLong())) {
            records.setDirty();
        }
    }

    static void opened(ServerLevel level, BlockPos pos) {
        CapsuleRecords records = of(level);
        if (records.unopened.remove(pos.asLong())) {
            records.setDirty();
        }
    }

    /** Whether the capsule was opened or broken (or its level is gone). */
    static boolean found(MinecraftServer server, AnchorState.Landed capsule) {
        ResourceLocation id = ResourceLocation.tryParse(capsule.dimension());
        ServerLevel level = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        return level == null || !of(level).unopened.contains(capsule.pos().asLong());
    }
}
