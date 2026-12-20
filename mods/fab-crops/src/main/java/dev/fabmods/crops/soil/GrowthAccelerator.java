package dev.fabmods.crops.soil;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.crops.ModContent;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * A block that makes plants above it grow faster. Loaded from the data map
 * {@code data/fabcrops/data_maps/block/growth_accelerators.json}.
 *
 * @param bonus    extra growth speed, for example 0.5 for 50 %
 * @param range    how many blocks above it the soil may be; the block right below the soil is 1 away
 * @param maxCount how many blocks of this kind in one column count; more do nothing
 */
public record GrowthAccelerator(float bonus, int range, int maxCount) {
    public static final Codec<GrowthAccelerator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.floatRange(0, 1000).fieldOf("bonus").forGetter(GrowthAccelerator::bonus),
                    Codec.intRange(1, 256).fieldOf("range").forGetter(GrowthAccelerator::range),
                    Codec.intRange(1, 256).optionalFieldOf("max_count", 9).forGetter(GrowthAccelerator::maxCount))
            .apply(instance, GrowthAccelerator::new));

    /** The data map that {@link #lastMaxRange} was worked out for. */
    private static Map<ResourceKey<Block>, GrowthAccelerator> lastMap;

    /** The largest range of all accelerators, which is how far down a column is searched. */
    private static int lastMaxRange;

    /**
     * How many times as fast a plant grows on this soil: 1 plus the bonuses of all accelerators below it that reach it.
     * Gaps in the column do not matter. Of each kind, only the nearest {@code maxCount} count.
     */
    public static float factor(Level level, BlockPos soil) {
        Map<ResourceKey<Block>, GrowthAccelerator> accelerators =
                BuiltInRegistries.BLOCK.getDataMap(ModContent.GROWTH_ACCELERATORS);
        if (accelerators.isEmpty()) {
            return 1;
        }
        int maxRange = maxRange(accelerators);
        Map<Block, Integer> counted = new HashMap<>();
        float bonus = 0;
        BlockPos.MutableBlockPos pos = soil.mutable();
        for (int distance = 1; distance <= maxRange; distance++) {
            pos.move(0, -1, 0);
            if (pos.getY() < level.getMinBuildHeight()) {
                break;
            }
            Holder<Block> block = level.getBlockState(pos).getBlockHolder();
            GrowthAccelerator accelerator = block.getData(ModContent.GROWTH_ACCELERATORS);
            if (accelerator == null || distance > accelerator.range()) {
                continue;
            }
            int count = counted.merge(block.value(), 1, Integer::sum);
            if (count <= accelerator.maxCount()) {
                bonus += accelerator.bonus();
            }
        }
        return 1 + bonus;
    }

    private static synchronized int maxRange(Map<ResourceKey<Block>, GrowthAccelerator> accelerators) {
        // The map is a new object after each reload of the data.
        if (accelerators != lastMap) {
            lastMap = accelerators;
            lastMaxRange = accelerators.values().stream()
                    .mapToInt(GrowthAccelerator::range)
                    .max()
                    .orElse(0);
        }
        return lastMaxRange;
    }
}
