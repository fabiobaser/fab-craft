package dev.fabmods.crops.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.MinMaxBounds;

/** The expressed values a plant must have. Genes that are not named can have any value. */
public record GeneRequirements(
        MinMaxBounds.Ints growth,
        MinMaxBounds.Ints yield,
        MinMaxBounds.Ints fertility,
        MinMaxBounds.Ints resilience,
        Optional<Climate> climate,
        Optional<Trait> trait) {
    public static final GeneRequirements NONE = new GeneRequirements(
            MinMaxBounds.Ints.ANY,
            MinMaxBounds.Ints.ANY,
            MinMaxBounds.Ints.ANY,
            MinMaxBounds.Ints.ANY,
            Optional.empty(),
            Optional.empty());

    public static final Codec<GeneRequirements> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    range("growth").forGetter(GeneRequirements::growth),
                    range("yield").forGetter(GeneRequirements::yield),
                    range("fertility").forGetter(GeneRequirements::fertility),
                    range("resilience").forGetter(GeneRequirements::resilience),
                    Climate.CODEC.optionalFieldOf("climate").forGetter(GeneRequirements::climate),
                    Trait.CODEC.optionalFieldOf("trait").forGetter(GeneRequirements::trait))
            .apply(instance, GeneRequirements::new));

    /** A number, or an object with {@code min}, {@code max} or both. */
    private static MapCodec<MinMaxBounds.Ints> range(String gene) {
        return MinMaxBounds.Ints.CODEC.optionalFieldOf(gene, MinMaxBounds.Ints.ANY);
    }

    public boolean areMetBy(Genome genome) {
        return growth.matches(NumericGene.express(genome.growth()))
                && yield.matches(NumericGene.express(genome.yield()))
                && fertility.matches(NumericGene.express(genome.fertility()))
                && resilience.matches(NumericGene.express(genome.resilience()))
                && climate.filter(required -> required != Climate.express(genome.climate())).isEmpty()
                && trait.filter(required -> required != Trait.express(genome.trait())).isEmpty();
    }
}
