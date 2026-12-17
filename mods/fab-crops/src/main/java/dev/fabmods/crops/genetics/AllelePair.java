package dev.fabmods.crops.genetics;

import com.mojang.serialization.Codec;
import java.util.List;

/**
 * The two alleles a plant carries for one gene, one from each parent. They are kept in ascending order, because it does
 * not matter which parent gave which allele. Equal genomes are therefore always equal, and their seeds stack.
 */
public record AllelePair<T extends Comparable<T>>(T first, T second) {
    public AllelePair {
        if (first.compareTo(second) > 0) {
            T higher = first;
            first = second;
            second = higher;
        }
    }

    /** Reads and writes the pair as a list of two, for example {@code [5, 9]}. */
    public static <T extends Comparable<T>> Codec<AllelePair<T>> codec(Codec<T> alleleCodec) {
        return alleleCodec
                .listOf(2, 2)
                .xmap(list -> new AllelePair<>(list.get(0), list.get(1)), pair -> List.of(pair.first, pair.second));
    }

    public static <T extends Comparable<T>> AllelePair<T> purebred(T allele) {
        return new AllelePair<>(allele, allele);
    }

    public boolean isPurebred() {
        return first.equals(second);
    }
}
