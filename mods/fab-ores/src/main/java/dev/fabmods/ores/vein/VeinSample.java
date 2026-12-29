package dev.fabmods.ores.vein;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;

/**
 * What a kind of vein is like, measured on a few veins made for it. So it is right whatever the settings of the vein are.
 *
 * @param shares  the part of each ore, from 0 to 1, the largest first
 * @param heights ore blocks at each height, from {@code -thickness} to {@code +thickness} around the middle of the vein
 * @param slice   the ores of a cut through the middle of one of the veins. x and y are from its middle, z is 0
 */
public record VeinSample(Map<Block, Double> shares, int[] heights, Map<BlockPos, Block> slice) {
    private static final int VEINS = 5;

    public static VeinSample of(Holder.Reference<Vein> type) {
        int thickness = type.value().thickness();
        Map<Block, Integer> counts = new HashMap<>();
        int[] heights = new int[2 * thickness + 1];
        Map<BlockPos, Block> slice = new HashMap<>();
        for (int i = 0; i < VEINS; i++) {
            boolean first = i == 0;
            var vein = new PlacedVein(type, 0, 0, RandomSource.create(i));
            int middleY = vein.middle().getY();
            vein.forEachOre(vein.box(), (pos, ore) -> {
                counts.merge(ore, 1, Integer::sum);
                heights[pos.getY() - middleY + thickness]++;
                if (first && pos.getZ() == 0) {
                    slice.put(pos.offset(0, -middleY, 0), ore);
                }
            });
        }
        double all = counts.values().stream().mapToInt(Integer::intValue).sum();
        Map<Block, Double> shares = new LinkedHashMap<>();
        counts.entrySet().stream().sorted(Map.Entry.<Block, Integer>comparingByValue().reversed())
                .forEach(ore -> shares.put(ore.getKey(), ore.getValue() / all));
        return new VeinSample(shares, heights, slice);
    }
}
