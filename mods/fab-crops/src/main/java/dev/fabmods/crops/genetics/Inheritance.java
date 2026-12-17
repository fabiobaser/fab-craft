package dev.fabmods.crops.genetics;

import java.util.function.Function;
import net.minecraft.util.RandomSource;

/**
 * Makes the genome of a child: for each gene it gets one random allele of each parent, and each of these can mutate.
 *
 * @param chance            chance that a passed allele mutates, except for the trait gene
 * @param traitChance       chance that a passed allele without a trait becomes a random trait
 * @param increaseChance    chance that the mutation of a number goes up instead of down
 * @param improvementFactor multiplies the chances of numbers that go up and of new traits, but of nothing else
 */
public record Inheritance(float chance, float traitChance, float increaseChance, float improvementFactor) {
    public Inheritance(float chance, float traitChance, float increaseChance) {
        this(chance, traitChance, increaseChance, 1);
    }

    /** The same with a higher chance of mutations that make the child better. */
    public Inheritance withImprovementFactor(float factor) {
        return new Inheritance(chance, traitChance, increaseChance, factor);
    }

    /** The same with all mutation chances multiplied, in both directions. */
    public Inheritance withMutationFactor(float factor) {
        return new Inheritance(Math.min(1, chance * factor), Math.min(1, traitChance * factor), increaseChance,
                improvementFactor);
    }

    public Genome child(Genome a, Genome b, RandomSource random) {
        return new Genome(
                pick(number(a.growth(), b.growth()), random),
                pick(number(a.yield(), b.yield()), random),
                pick(number(a.fertility(), b.fertility()), random),
                pick(number(a.resilience(), b.resilience()), random),
                pick(climate(a.climate(), b.climate()), random),
                pick(trait(a.trait(), b.trait()), random));
    }

    /** The sum of the chances is 1, but rounding can make it slightly less. */
    private static <T> T pick(Chances<T> chances, RandomSource random) {
        return chances.pick(random)
                .orElseGet(() -> chances.mostLikelyFirst().getFirst().getKey());
    }

    /** What a child can get for a gene with a number as value. */
    public Chances<AllelePair<Integer>> number(AllelePair<Integer> a, AllelePair<Integer> b) {
        return inherit(a, b, this::mutateNumber);
    }

    public Chances<AllelePair<Climate>> climate(AllelePair<Climate> a, AllelePair<Climate> b) {
        return inherit(a, b, this::mutateClimate);
    }

    public Chances<AllelePair<Trait>> trait(AllelePair<Trait> a, AllelePair<Trait> b) {
        return inherit(a, b, this::mutateTrait);
    }

    private static <T extends Comparable<T>> Chances<AllelePair<T>> inherit(
            AllelePair<T> a, AllelePair<T> b, Function<T, Chances<T>> mutation) {
        return passedBy(a, mutation).combine(passedBy(b, mutation), AllelePair::new);
    }

    /** The allele that one parent gives: one of its two, which can mutate. */
    private static <T extends Comparable<T>> Chances<T> passedBy(
            AllelePair<T> alleles, Function<T, Chances<T>> mutation) {
        return Chances.oneOf(mutation.apply(alleles.first()), mutation.apply(alleles.second()));
    }

    private Chances<Integer> mutateNumber(int allele) {
        double down = (double) chance * (1 - (double) increaseChance);
        double up = Math.min(1 - down, (double) chance * increaseChance * improvementFactor);
        return new Chances<Integer>()
                .add(allele, 1 - up - down)
                .add(Math.min(allele + 1, NumericGene.MAX), up)
                .add(Math.max(allele - 1, NumericGene.MIN), down);
    }

    /** One step: cold and hot become temperate, temperate becomes one of them. */
    private Chances<Climate> mutateClimate(Climate allele) {
        Chances<Climate> result = new Chances<Climate>().add(allele, 1 - (double) chance);
        return allele == Climate.TEMPERATE
                ? result.add(Climate.COLD, chance / 2.0).add(Climate.HOT, chance / 2.0)
                : result.add(Climate.TEMPERATE, chance);
    }

    private Chances<Trait> mutateTrait(Trait allele) {
        if (allele != Trait.NONE) {
            return Chances.certain(allele);
        }
        double any = Math.min(1, (double) traitChance * improvementFactor);
        Chances<Trait> result = new Chances<Trait>().add(Trait.NONE, 1 - any);
        for (Trait trait : Trait.values()) {
            if (trait != Trait.NONE) {
                result.add(trait, any / (Trait.values().length - 1));
            }
        }
        return result;
    }
}
