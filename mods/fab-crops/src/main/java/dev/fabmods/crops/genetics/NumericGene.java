package dev.fabmods.crops.genetics;

import com.mojang.serialization.Codec;

/** Rules shared by the genes with a number as value: growth, yield, fertility and resilience. */
public final class NumericGene {
    public static final int MIN = 1;
    public static final int MAX = 10;
    /** Alleles from this value up are recessive, all lower ones are dominant. */
    public static final int RECESSIVE_FROM = 8;

    public static final Codec<AllelePair<Integer>> CODEC = AllelePair.codec(Codec.intRange(MIN, MAX));

    private NumericGene() {}

    public static boolean isRecessive(int allele) {
        return allele >= RECESSIVE_FROM;
    }

    /** The value that takes effect. See the table in the tests for examples. */
    public static int express(AllelePair<Integer> alleles) {
        int low = Math.min(alleles.first(), alleles.second());
        int high = Math.max(alleles.first(), alleles.second());
        if (isRecessive(low)) {
            return (low + high) / 2;
        }
        return isRecessive(high) ? low : high;
    }
}
