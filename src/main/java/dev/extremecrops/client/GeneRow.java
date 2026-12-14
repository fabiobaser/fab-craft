package dev.extremecrops.client;

import dev.extremecrops.breeding.Breeding;
import dev.extremecrops.breeding.Forecast;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.genetics.AllelePair;
import dev.extremecrops.genetics.Chances;
import dev.extremecrops.genetics.Climate;
import dev.extremecrops.genetics.Genome;
import dev.extremecrops.genetics.NumericGene;
import dev.extremecrops.genetics.Trait;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.network.chat.Component;

/**
 * A line in the table of the Crop Analyzer.
 *
 * @param child  the values that the child can have, in the order of the bar
 * @param better the chance that the child is better than both parents, for genes where higher is better
 */
record GeneRow(
        Component name, List<Parent> parents, List<Value> child, OptionalDouble better, List<Component> childTooltip) {
    private static final int MAX_TOOLTIP_LINES = 6;

    private static final int WORSE_COLOR = 0xFFD98A4B;
    private static final int SAME_COLOR = 0xFF9FB3A8;
    private static final int BETTER_COLOR = 0xFF62C45C;
    private static final int OTHER_COLOR = 0xFFC9B458;

    /** The alleles in short, where the one that takes effect is bright, and in full in the tooltip. */
    record Parent(Component alleles, List<Component> tooltip) {}

    record Value(Component name, double chance, int color) {}

    /** How a gene turns its alleles into a value, and how both are written. */
    private record Rules<T extends Comparable<T>>(
            Component gene,
            Function<AllelePair<T>, T> express,
            Function<T, Component> name,
            Function<T, String> shortName) {}

    static List<GeneRow> all(List<Breeding.Plant> parents, Forecast forecast) {
        Rules<Climate> climate = new Rules<>(
                geneName("climate"),
                Climate::express,
                Climate::displayName,
                value -> firstLetter(value.displayName()));
        Rules<Trait> trait = new Rules<>(
                geneName("trait"),
                Trait::express,
                Trait::displayName,
                value -> value == Trait.NONE ? "-" : firstLetter(value.displayName()));
        return List.of(
                number("growth", parents, Genome::growth, forecast.growth()),
                number("yield", parents, Genome::yield, forecast.yield()),
                number("fertility", parents, Genome::fertility, forecast.fertility()),
                number("resilience", parents, Genome::resilience, forecast.resilience()),
                property(climate, parents, Genome::climate, forecast.climate()),
                property(trait, parents, Genome::trait, forecast.trait()));
    }

    private static Component geneName(String id) {
        return Component.translatable("gene.extremecrops." + id);
    }

    private static String firstLetter(Component name) {
        String text = name.getString();
        return text.substring(0, Math.min(1, text.length()));
    }

    /** A gene where a higher number is better. The bar goes from the lowest to the highest. */
    private static GeneRow number(
            String id,
            List<Breeding.Plant> parents,
            Function<Genome, AllelePair<Integer>> gene,
            Chances<AllelePair<Integer>> chances) {
        Rules<Integer> rules = new Rules<>(
                geneName(id),
                NumericGene::express,
                value -> Component.literal(value.toString()),
                value -> value.toString());
        ToIntFunction<Breeding.Plant> express = parent -> NumericGene.express(gene.apply(parent.genome()));
        int worst = parents.stream().mapToInt(express).min().orElseThrow();
        int best = parents.stream().mapToInt(express).max().orElseThrow();
        List<Map.Entry<Integer, Double>> values = chances.map(rules.express).mostLikelyFirst();
        List<Value> bar = values.stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new Value(
                        rules.name.apply(entry.getKey()),
                        entry.getValue(),
                        entry.getKey() > best ? BETTER_COLOR : entry.getKey() < worst ? WORSE_COLOR : SAME_COLOR))
                .toList();
        // A copy is never better, so there is nothing to compare.
        OptionalDouble better = parents.size() == 1
                ? OptionalDouble.empty()
                : OptionalDouble.of(values.stream()
                        .filter(entry -> entry.getKey() > best)
                        .mapToDouble(Map.Entry::getValue)
                        .sum());
        return new GeneRow(rules.gene, parents(rules, parents, gene), bar, better, childTooltip(rules, chances));
    }

    /** A gene without better or worse. The most likely value is the first in the bar. */
    private static <T extends Comparable<T>> GeneRow property(
            Rules<T> rules,
            List<Breeding.Plant> parents,
            Function<Genome, AllelePair<T>> gene,
            Chances<AllelePair<T>> chances) {
        List<Value> bar = new ArrayList<>();
        for (Map.Entry<T, Double> entry : chances.map(rules.express).mostLikelyFirst()) {
            int color = bar.isEmpty() ? SAME_COLOR : OTHER_COLOR;
            bar.add(new Value(rules.name.apply(entry.getKey()), entry.getValue(), color));
        }
        return new GeneRow(
                rules.gene,
                parents(rules, parents, gene),
                bar,
                OptionalDouble.empty(),
                childTooltip(rules, chances));
    }

    private static <T extends Comparable<T>> List<Parent> parents(
            Rules<T> rules, List<Breeding.Plant> parents, Function<Genome, AllelePair<T>> gene) {
        List<Parent> result = new ArrayList<>();
        for (Breeding.Plant parent : parents) {
            AllelePair<T> alleles = gene.apply(parent.genome());
            Component title = Component.translatable(
                            "screen.extremecrops.analyzer.of_parent",
                            rules.gene,
                            Crop.displayName(parent.crop().key()))
                    .withColor(AnalyzerText.BRIGHT);
            result.add(new Parent(shortAlleles(rules, alleles), List.of(title, valueWithAlleles(rules, alleles))));
        }
        return result;
    }

    private static <T extends Comparable<T>> Component shortAlleles(Rules<T> rules, AllelePair<T> alleles) {
        T value = rules.express.apply(alleles);
        boolean first = alleles.first().equals(value);
        boolean second = alleles.second().equals(value);
        // Two different alleles can also act together, for example [8 | 10] gives 9. Two different traits do nothing.
        boolean together = !first && !second && value != Trait.NONE;
        return Component.empty()
                .append(allele(rules, alleles.first(), first || together))
                .append(Component.literal(" | ").withColor(AnalyzerText.DIM))
                .append(allele(rules, alleles.second(), !first && second || together));
    }

    private static <T extends Comparable<T>> Component allele(Rules<T> rules, T allele, boolean bright) {
        return Component.literal(rules.shortName.apply(allele))
                .withColor(bright ? AnalyzerText.BRIGHT : AnalyzerText.DIM);
    }

    /** For example "5 [5 | 9]". */
    private static <T extends Comparable<T>> Component valueWithAlleles(Rules<T> rules, AllelePair<T> alleles) {
        return Component.empty()
                .withColor(AnalyzerText.NORMAL)
                .append(rules.name.apply(rules.express.apply(alleles)).copy().withColor(AnalyzerText.BRIGHT))
                .append(" [")
                .append(rules.name.apply(alleles.first()))
                .append(" | ")
                .append(rules.name.apply(alleles.second()))
                .append("]");
    }

    private static <T extends Comparable<T>> List<Component> childTooltip(
            Rules<T> rules, Chances<AllelePair<T>> chances) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("screen.extremecrops.analyzer.of_child", rules.gene)
                .withColor(AnalyzerText.BRIGHT));
        List<Map.Entry<AllelePair<T>, Double>> pairs = chances.mostLikelyFirst();
        for (Map.Entry<AllelePair<T>, Double> entry : pairs.subList(0, Math.min(pairs.size(), MAX_TOOLTIP_LINES))) {
            tooltip.add(Component.literal(AnalyzerText.percent(entry.getValue()) + " ")
                    .withColor(AnalyzerText.NORMAL)
                    .append(valueWithAlleles(rules, entry.getKey())));
        }
        if (pairs.size() > MAX_TOOLTIP_LINES) {
            tooltip.add(Component.translatable("screen.extremecrops.analyzer.more", pairs.size() - MAX_TOOLTIP_LINES)
                    .withColor(AnalyzerText.DIM));
        }
        return tooltip;
    }
}
