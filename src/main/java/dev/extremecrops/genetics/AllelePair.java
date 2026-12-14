package dev.extremecrops.genetics;

import com.mojang.serialization.Codec;
import java.util.List;

/** The two alleles a plant carries for one gene, one from each parent. */
public record AllelePair<T>(T first, T second) {
    /** Reads and writes the pair as a list of two, for example {@code [5, 9]}. */
    public static <T> Codec<AllelePair<T>> codec(Codec<T> alleleCodec) {
        return alleleCodec
                .listOf(2, 2)
                .xmap(list -> new AllelePair<>(list.get(0), list.get(1)), pair -> List.of(pair.first, pair.second));
    }

    public static <T> AllelePair<T> purebred(T allele) {
        return new AllelePair<>(allele, allele);
    }

    public boolean isPurebred() {
        return first.equals(second);
    }
}
