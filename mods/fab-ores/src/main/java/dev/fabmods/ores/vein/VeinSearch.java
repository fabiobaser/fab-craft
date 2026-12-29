package dev.fabmods.ores.vein;

import dev.fabmods.ores.FabOres;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * Finds veins in a large area, also in land that does not exist yet. Where there is land, the list of its veins counts
 * ({@link GeneratedVeins}), elsewhere the grid. No chunk is loaded or generated for it.
 */
public final class VeinSearch {
    /** Blocks from the middle of a vein, in x and z, where the search looks for rock. */
    private static final int[] ROCK_STEPS = {0, -6, 6};

    private VeinSearch() {
    }

    /**
     * Only on the server thread, and the answer comes there too, a moment later: the chunks on the disk are asked whether
     * they exist.
     *
     * @param grids  the grids of the level
     * @param radius chunks around the middle one: 16 are 33×33 chunks
     * @param wanted IDs of the veins to look for
     */
    public static CompletableFuture<List<GeneratedVeins.Entry>> find(ServerLevel level, List<VeinGrid> grids, ChunkPos middle, int radius,
                                                                     Set<ResourceLocation> wanted) {
        List<GeneratedVeins.Entry> found = new ArrayList<>(GeneratedVeins.of(level).around(middle, radius).stream()
                .filter(vein -> wanted.contains(vein.vein())).toList());
        List<CompletableFuture<Optional<GeneratedVeins.Entry>>> expected = new ArrayList<>();
        for (VeinGrid grid : grids) {
            for (PlacedVein vein : grid.around(middle, radius)) {
                if (wanted.contains(vein.id()) && found.stream().noneMatch(other -> other.middle().equals(vein.middle())) && isInRock(level, vein)) {
                    var entry = new GeneratedVeins.Entry(vein.id(), vein.middle(), Optional.of(vein.shape()));
                    expected.add(hasFeatures(level, new ChunkPos(vein.middle())).thenApply(exists -> exists ? Optional.empty() : Optional.of(entry)));
                }
            }
        }
        return CompletableFuture.allOf(expected.toArray(CompletableFuture[]::new)).thenApplyAsync(done -> {
            expected.forEach(vein -> vein.join().ifPresent(found::add));
            return found;
        }, level.getServer());
    }

    /** Whether a chunk already got its veins. */
    private static CompletableFuture<Boolean> hasFeatures(ServerLevel level, ChunkPos chunk) {
        if (level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null) {
            return CompletableFuture.completedFuture(true);
        }
        var status = new CollectFields(new FieldSelector(StringTag.TYPE, "Status"));
        return level.getChunkSource().chunkScanner().scanChunk(chunk, status).handle((done, error) -> {
            if (error != null) {
                FabOres.LOGGER.warn("Cannot read chunk {}", chunk, error);
            }
            return status.getResult() instanceof CompoundTag tag && tag.contains("Status")
                    && ChunkStatus.byName(tag.getString("Status")).isOrAfter(ChunkStatus.FEATURES);
        });
    }

    /**
     * Whether there will be rock around the middle of the vein, and not the void of the End or the air of a Nether cave. Like
     * {@link VeinFeature}, only the chunk of its middle counts.
     */
    private static boolean isInRock(ServerLevel level, PlacedVein vein) {
        var chunks = level.getChunkSource();
        BlockPos middle = vein.middle();
        ChunkPos chunk = new ChunkPos(middle);
        int height = vein.vein().value().thickness() / 3;
        for (int i = 0; i < 9; i++) {
            BlockPos pos = middle.offset(ROCK_STEPS[i % 3], 0, ROCK_STEPS[i / 3]);
            if (!chunk.equals(new ChunkPos(pos))) {
                continue;
            }
            NoiseColumn column = chunks.getGenerator().getBaseColumn(pos.getX(), pos.getZ(), level, chunks.randomState());
            for (int y = pos.getY() - height; y <= pos.getY() + height; y++) {
                BlockState state = column.getBlock(y);
                if (!state.isAir() && state.getFluidState().isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }
}
