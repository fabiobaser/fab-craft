package dev.fabmods.ores.vein;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/**
 * A kind of ore vein: {@code data/<namespace>/fabores/vein/<name>.json}. Its name is the translation
 * {@code ore_vein.<namespace>.<name>}.
 *
 * @param layer        the rock it is in
 * @param weight       how likely it is in a cell of the layer's grid, against the other veins of the layer
 * @param biomeWeights weight added in some biomes
 * @param middleY      lowest and highest y of its middle
 * @param diameter     smallest and largest diameter in blocks. Length and width are picked on their own
 * @param thickness    height in blocks, at its middle
 * @param density      share of ore among its blocks, less towards its rim
 * @param ores         what it is made of
 * @param color        its color on maps and in charts
 */
public record Vein(Holder<Layer> layer, int weight, List<BiomeWeight> biomeWeights, Range middleY, Range diameter, int thickness,
                   float density, Ores ores, int color) {
    public static final ResourceKey<Registry<Vein>> REGISTRY = ResourceKey.createRegistryKey(FabOres.id("vein"));
    /** The largest diameter. A chunk looks for veins in all cells this could reach from. */
    private static final int MAX_DIAMETER = 256;

    public static final Codec<Vein> CODEC = RecordCodecBuilder.create(i -> i.group(
            RegistryFixedCodec.create(Layer.REGISTRY).fieldOf("layer").forGetter(Vein::layer),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(Vein::weight),
            BiomeWeight.CODEC.listOf().optionalFieldOf("biome_weights", List.of()).forGetter(Vein::biomeWeights),
            Range.codec(-2048, 2048).fieldOf("middle_y").forGetter(Vein::middleY),
            Range.codec(1, MAX_DIAMETER).fieldOf("diameter").forGetter(Vein::diameter),
            Codec.intRange(1, 256).fieldOf("thickness").forGetter(Vein::thickness),
            Codec.floatRange(0, 1).fieldOf("density").forGetter(Vein::density),
            Ores.CODEC.fieldOf("ores").forGetter(Vein::ores),
            TextColor.CODEC.xmap(TextColor::getValue, TextColor::fromRgb).optionalFieldOf("color", 0xE0E0E0).forGetter(Vein::color)
    ).apply(i, Vein::new));

    /** @param add the weight added in these biomes */
    public record BiomeWeight(HolderSet<Biome> biomes, int add) {
        static final Codec<BiomeWeight> CODEC = RecordCodecBuilder.create(i -> i.group(
                RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(BiomeWeight::biomes),
                Codec.INT.fieldOf("add").forGetter(BiomeWeight::add)
        ).apply(i, BiomeWeight::new));
    }

    public record Range(int min, int max) {
        static Codec<Range> codec(int lowest, int highest) {
            Codec<Integer> bound = Codec.intRange(lowest, highest);
            return RecordCodecBuilder.<Range>create(i -> i.group(
                    bound.fieldOf("min").forGetter(Range::min),
                    bound.fieldOf("max").forGetter(Range::max)
            ).apply(i, Range::new)).validate(range -> range.min <= range.max ? DataResult.success(range)
                    : DataResult.error(() -> "min " + range.min + " is above max " + range.max));
        }

        /** The value at a place between the two, from 0 to below 1. */
        double at(double place) {
            return min + place * (max - min);
        }
    }

    /**
     * The ores and where they are.
     *
     * @param main         the upper part
     * @param second       the lower part, the same as {@code main} if left out
     * @param between      every second ore block around the border of the two
     * @param rare         single blocks everywhere
     * @param secondShare  share of the height that has the second ore
     * @param betweenShare share of the height that has the ore in between
     * @param rareChance   chance of an ore block to be the rare ore
     */
    public record Ores(Block main, Optional<Block> second, Optional<Block> between, Optional<Block> rare,
                       float secondShare, float betweenShare, float rareChance) {
        private static final Codec<Block> BLOCK = BuiltInRegistries.BLOCK.byNameCodec();
        private static final Codec<Float> SHARE = Codec.floatRange(0, 1);

        static final Codec<Ores> CODEC = RecordCodecBuilder.create(i -> i.group(
                BLOCK.fieldOf("main").forGetter(Ores::main),
                BLOCK.optionalFieldOf("second").forGetter(Ores::second),
                BLOCK.optionalFieldOf("between").forGetter(Ores::between),
                BLOCK.optionalFieldOf("rare").forGetter(Ores::rare),
                SHARE.optionalFieldOf("second_share", 0.35F).forGetter(Ores::secondShare),
                SHARE.optionalFieldOf("between_share", 0.25F).forGetter(Ores::betweenShare),
                SHARE.optionalFieldOf("rare_chance", 0.03F).forGetter(Ores::rareChance)
        ).apply(i, Ores::new));

        /** All of them, each once. */
        public Stream<Block> blocks() {
            return Stream.concat(Stream.of(main), Stream.of(second, between, rare).flatMap(Optional::stream)).distinct();
        }

        /**
         * The ore of a block.
         *
         * @param height 0 at the bottom of the vein, 1 at the top
         * @param pick   a random number from 0 to below 1
         */
        Block at(double height, double pick) {
            if (rare.isPresent() && pick < rareChance) {
                return rare.get();
            }
            if (between.isPresent() && Math.abs(height - secondShare) < betweenShare / 2 && pick >= (1 + rareChance) / 2) {
                return between.get();
            }
            return height < secondShare ? second.orElse(main) : main;
        }
    }

    /** The weight at a place with this biome. */
    int weightIn(Holder<Biome> biome) {
        int sum = weight;
        for (BiomeWeight extra : biomeWeights) {
            if (extra.biomes.contains(biome)) {
                sum += extra.add;
            }
        }
        return Math.max(0, sum);
    }

    public static Component name(ResourceLocation id) {
        return Component.translatable(id.toLanguageKey("ore_vein"));
    }
}
