package dev.extremecrops.genetics;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Describes a genome to the player, one line per gene. */
public final class GenomeText {
    private GenomeText() {}

    /** @param showAlleles whether to show both alleles after the expressed value, for example "Growth: 5 [5 | 9]" */
    public static List<Component> lines(Genome genome, boolean showAlleles) {
        return List.of(
                numeric("growth", genome.growth(), showAlleles),
                numeric("yield", genome.yield(), showAlleles),
                numeric("fertility", genome.fertility(), showAlleles),
                numeric("resilience", genome.resilience(), showAlleles),
                line("climate", genome.climate(), Climate::express, Climate::displayName, showAlleles),
                line("trait", genome.trait(), Trait::express, Trait::displayName, showAlleles));
    }

    /** One line per required gene, for example "Resilience: 6+". */
    public static List<Component> lines(GeneRequirements requirements) {
        List<Component> lines = new ArrayList<>();
        addRange(lines, "growth", requirements.growth());
        addRange(lines, "yield", requirements.yield());
        addRange(lines, "fertility", requirements.fertility());
        addRange(lines, "resilience", requirements.resilience());
        requirements.climate().ifPresent(climate -> lines.add(line("climate", climate.displayName())));
        requirements.trait().ifPresent(trait -> lines.add(line("trait", trait.displayName())));
        return lines;
    }

    private static void addRange(List<Component> lines, String gene, MinMaxBounds.Ints range) {
        if (range.isAny()) {
            return;
        }
        int min = range.min().orElse(NumericGene.MIN);
        int max = range.max().orElse(NumericGene.MAX);
        String text = min == max ? "" + min : max >= NumericGene.MAX ? min + "+" : min + "-" + max;
        lines.add(line(gene, Component.literal(text)));
    }

    private static MutableComponent line(String gene, Component value) {
        return Component.translatable("gene.extremecrops." + gene).append(": ").append(value);
    }

    private static Component numeric(String gene, AllelePair<Integer> alleles, boolean showAlleles) {
        return line(gene, alleles, NumericGene::express, value -> Component.literal(value.toString()), showAlleles);
    }

    private static <T extends Comparable<T>> Component line(
            String gene,
            AllelePair<T> alleles,
            Function<AllelePair<T>, T> express,
            Function<T, Component> name,
            boolean showAlleles) {
        MutableComponent line =
                line(gene, name.apply(express.apply(alleles)).copy().withStyle(ChatFormatting.WHITE));
        if (showAlleles) {
            line.append(" [")
                    .append(name.apply(alleles.first()))
                    .append(" | ")
                    .append(name.apply(alleles.second()))
                    .append("]");
        }
        return line.withStyle(ChatFormatting.GRAY);
    }
}
