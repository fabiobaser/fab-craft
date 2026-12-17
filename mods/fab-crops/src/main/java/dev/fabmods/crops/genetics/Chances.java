package dev.fabmods.crops.genetics;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.util.RandomSource;

/**
 * All possible results of something random, with their chances. Breeding picks its results from these, and the Crop
 * Analyzer shows them, so both always follow the same rules.
 */
public final class Chances<T> {
    private final Map<T, Double> chances = new LinkedHashMap<>();

    public static <T> Chances<T> certain(T value) {
        return new Chances<T>().add(value, 1);
    }

    /** The results of one of two events, each with a chance of 50 %. */
    public static <T> Chances<T> oneOf(Chances<T> a, Chances<T> b) {
        Chances<T> result = new Chances<>();
        a.chances.forEach((value, chance) -> result.add(value, chance / 2));
        b.chances.forEach((value, chance) -> result.add(value, chance / 2));
        return result;
    }

    /** Adds to the chance of a result. */
    public Chances<T> add(T value, double chance) {
        if (chance > 0) {
            chances.merge(value, chance, Double::sum);
        }
        return this;
    }

    public double of(T value) {
        return chances.getOrDefault(value, 0.0);
    }

    /** Results that become the same have the sum of their chances. */
    public <R> Chances<R> map(Function<T, R> function) {
        Chances<R> result = new Chances<>();
        chances.forEach((value, chance) -> result.add(function.apply(value), chance));
        return result;
    }

    /** The results of two independent events together. */
    public <U, R> Chances<R> combine(Chances<U> other, BiFunction<T, U, R> function) {
        Chances<R> result = new Chances<>();
        chances.forEach((a, chanceA) ->
                other.chances.forEach((b, chanceB) -> result.add(function.apply(a, b), chanceA * chanceB)));
        return result;
    }

    /** Empty with the chance that is missing to 1. */
    public Optional<T> pick(RandomSource random) {
        double roll = random.nextDouble();
        for (Map.Entry<T, Double> entry : chances.entrySet()) {
            roll -= entry.getValue();
            if (roll < 0) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    public List<Map.Entry<T, Double>> mostLikelyFirst() {
        return chances.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .toList();
    }
}
