package dev.extremecrops.compat.jade;

import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.block.CropSticksBlockEntity;
import dev.extremecrops.genetics.AllelePair;
import dev.extremecrops.genetics.Climate;
import dev.extremecrops.genetics.Genome;
import dev.extremecrops.genetics.NumericGene;
import dev.extremecrops.genetics.Trait;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Lists the planted crop and, per gene, the expressed value followed by both alleles. */
public enum GenomeProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = ExtremeCrops.id("genome");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CropSticksBlockEntity sticks)) {
            return;
        }
        sticks.crop().ifPresent(crop ->
                tooltip.add(crop.seed().getDescription().copy().withStyle(ChatFormatting.GREEN)));
        sticks.genome().ifPresent(genome -> addGenome(tooltip, genome));
    }

    private static void addGenome(ITooltip tooltip, Genome genome) {
        addNumeric(tooltip, "growth", genome.growth());
        addNumeric(tooltip, "yield", genome.yield());
        addNumeric(tooltip, "fertility", genome.fertility());
        addNumeric(tooltip, "resilience", genome.resilience());
        add(tooltip, "climate", genome.climate(), Climate.express(genome.climate()).displayName(), Climate::displayName);
        add(tooltip, "trait", genome.trait(), Trait.express(genome.trait()).displayName(), Trait::displayName);
    }

    private static void addNumeric(ITooltip tooltip, String gene, AllelePair<Integer> alleles) {
        add(tooltip, gene, alleles, number(NumericGene.express(alleles)), GenomeProvider::number);
    }

    private static Component number(int value) {
        return Component.literal(Integer.toString(value));
    }

    private static <T> void add(
            ITooltip tooltip, String gene, AllelePair<T> alleles, Component expressed, Function<T, Component> name) {
        MutableComponent line = Component.translatable("gene.extremecrops." + gene)
                .append(": ")
                .append(expressed.copy().withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" [")
                        .append(name.apply(alleles.first()))
                        .append(" | ")
                        .append(name.apply(alleles.second()))
                        .append("]")
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(line);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
