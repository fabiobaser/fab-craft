package dev.fabmods.ores.vein;

import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Puts the part of all veins that is in one chunk there. A biome modifier adds it to every biome, once per chunk. It
 * never touches another chunk.
 */
public class VeinFeature extends Feature<NoneFeatureConfiguration> {
    public VeinFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ServerLevel serverLevel = level.getLevel();
        ChunkPos chunk = new ChunkPos(context.origin());
        BoundingBox area = new BoundingBox(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                chunk.getMaxBlockX(), level.getMaxBuildHeight() - 1, chunk.getMaxBlockZ());
        boolean placed = false;
        for (VeinGrid grid : VeinGrid.of(serverLevel)) {
            for (PlacedVein vein : grid.touching(area)) {
                int blocks = place(level, vein, area, grid.layer().value().replace());
                placed |= blocks > 0;
                // Known by the chunk of its middle. A vein that would be in the air there is none.
                if (blocks > 0 && generates(level) && chunk.equals(new ChunkPos(vein.middle()))) {
                    GeneratedVeins.add(serverLevel, vein);
                }
            }
        }
        return placed;
    }

    /**
     * Whether chunks are really generated here. Mods that draw far land from the seed, such as Voxy SeedGen, run the features in
     * a stand-in for the level: its veins are not in the world.
     */
    public static boolean generates(WorldGenLevel level) {
        return level instanceof WorldGenRegion || level instanceof ServerLevel;
    }

    /** Places the vein's blocks in this area and returns how many. */
    public static int place(WorldGenLevel level, PlacedVein vein, BoundingBox area, HolderSet<Block> replace) {
        int[] blocks = {0};
        vein.forEachOre(area, (pos, ore) -> {
            if (level.getBlockState(pos).is(replace)) {
                level.setBlock(pos, ore.defaultBlockState(), Block.UPDATE_CLIENTS);
                blocks[0]++;
            }
        });
        return blocks[0];
    }
}
