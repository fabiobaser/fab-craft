package dev.fabmods.ores.vein;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/**
 * The grid of a layer with the vein of each cell. A cell's vein follows from the world seed and the veins of the data
 * packs alone: no chunk is read, so it also answers for land that does not exist yet, and on any thread.
 */
public final class VeinGrid {
    /** The y where the biome of a cell is looked up: above the cave biomes, below most mountains. */
    private static final int BIOME_Y = 64;

    private final ServerLevel level;
    private final Holder.Reference<Layer> layer;
    /** The veins of the layer, by ID: the order of the registry may differ between two starts. */
    private final List<Holder.Reference<Vein>> veins;
    private final boolean needsBiome;
    private final int maxRadius;

    /** @param veins the veins of the layer, always in the same order */
    public VeinGrid(ServerLevel level, Holder.Reference<Layer> layer, List<Holder.Reference<Vein>> veins) {
        this.level = level;
        this.layer = layer;
        this.veins = veins;
        needsBiome = veins.stream().anyMatch(vein -> !vein.value().biomeWeights().isEmpty());
        maxRadius = veins.stream().mapToInt(vein -> vein.value().diameter().max()).max().orElse(0) / 2 + 1;
    }

    /** The grids of all layers in this dimension that have veins. */
    public static List<VeinGrid> of(ServerLevel level) {
        RegistryAccess registries = level.registryAccess();
        List<VeinGrid> grids = new ArrayList<>();
        registries.lookupOrThrow(Layer.REGISTRY).listElements()
                .filter(layer -> layer.value().dimension() == level.dimension())
                .sorted(Comparator.comparing(layer -> layer.key().location()))
                .forEach(layer -> {
                    List<Holder.Reference<Vein>> veins = registries.lookupOrThrow(Vein.REGISTRY).listElements()
                            .filter(vein -> vein.value().layer().is(layer.key()))
                            .sorted(Comparator.comparing(vein -> vein.key().location()))
                            .toList();
                    if (!veins.isEmpty()) {
                        grids.add(new VeinGrid(level, layer, veins));
                    }
                });
        return grids;
    }

    public Holder.Reference<Layer> layer() {
        return layer;
    }

    /** The cell that a block is in, for x or z. */
    public int cell(int block) {
        return Math.floorDiv(block, 16 * layer.value().spacing());
    }

    /** The vein of a cell, or null if it stays empty. */
    @Nullable
    public PlacedVein vein(int cellX, int cellZ) {
        Layer values = layer.value();
        RandomSource random = new XoroshiroRandomSource(PlacedVein.mix(level.getSeed() + layer.key().location().toString().hashCode()),
                PlacedVein.mix(ChunkPos.asLong(cellX, cellZ)));
        int side = 16 * values.spacing();
        int x = cellX * side + side / 2 + random.nextIntBetweenInclusive(-values.offset(), values.offset());
        int z = cellZ * side + side / 2 + random.nextIntBetweenInclusive(-values.offset(), values.offset());
        Holder<Biome> biome = needsBiome ? biome(x, z) : null;
        int[] weights = veins.stream().mapToInt(vein -> biome == null ? vein.value().weight() : vein.value().weightIn(biome)).toArray();
        int sum = values.emptyWeight();
        for (int weight : weights) {
            sum += weight;
        }
        if (sum == 0) {
            return null;
        }
        int pick = random.nextInt(sum);
        for (int i = 0; i < weights.length; i++) {
            pick -= weights[i];
            if (pick < 0) {
                return new PlacedVein(veins.get(i), x, z, random);
            }
        }
        return null;
    }

    /** The veins that may have blocks in this area. */
    public List<PlacedVein> touching(BoundingBox area) {
        int reach = maxRadius + layer.value().offset();
        List<PlacedVein> found = new ArrayList<>();
        for (int x = cell(area.minX() - reach); x <= cell(area.maxX() + reach); x++) {
            for (int z = cell(area.minZ() - reach); z <= cell(area.maxZ() + reach); z++) {
                PlacedVein vein = vein(x, z);
                if (vein != null && vein.box().intersects(area)) {
                    found.add(vein);
                }
            }
        }
        return found;
    }

    /** The veins whose middle is at most {@code radius} chunks from this one. */
    public List<PlacedVein> around(ChunkPos chunk, int radius) {
        int reach = 16 * radius + layer.value().offset();
        List<PlacedVein> found = new ArrayList<>();
        for (int x = cell(chunk.getMinBlockX() - reach); x <= cell(chunk.getMaxBlockX() + reach); x++) {
            for (int z = cell(chunk.getMinBlockZ() - reach); z <= cell(chunk.getMaxBlockZ() + reach); z++) {
                PlacedVein vein = vein(x, z);
                if (vein != null && chunk.getChessboardDistance(new ChunkPos(vein.middle())) <= radius) {
                    found.add(vein);
                }
            }
        }
        return found;
    }

    private Holder<Biome> biome(int x, int z) {
        var chunks = level.getChunkSource();
        return chunks.getGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(BIOME_Y),
                QuartPos.fromBlock(z), chunks.randomState().sampler());
    }
}
