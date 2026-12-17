package dev.fabmods.crops.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** All genes of one plant. */
public record Genome(
        AllelePair<Integer> growth,
        AllelePair<Integer> yield,
        AllelePair<Integer> fertility,
        AllelePair<Integer> resilience,
        AllelePair<Climate> climate,
        AllelePair<Trait> trait) {
    public static final Codec<Genome> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    NumericGene.CODEC.fieldOf("growth").forGetter(Genome::growth),
                    NumericGene.CODEC.fieldOf("yield").forGetter(Genome::yield),
                    NumericGene.CODEC.fieldOf("fertility").forGetter(Genome::fertility),
                    NumericGene.CODEC.fieldOf("resilience").forGetter(Genome::resilience),
                    AllelePair.codec(Climate.CODEC)
                            .optionalFieldOf("climate", AllelePair.purebred(Climate.TEMPERATE))
                            .forGetter(Genome::climate),
                    AllelePair.codec(Trait.CODEC)
                            .optionalFieldOf("trait", AllelePair.purebred(Trait.NONE))
                            .forGetter(Genome::trait))
            .apply(instance, Genome::new));
}
