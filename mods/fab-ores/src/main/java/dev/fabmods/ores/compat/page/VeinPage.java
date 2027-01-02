package dev.fabmods.ores.compat.page;

import dev.fabmods.ores.vein.Layer;
import dev.fabmods.ores.vein.Vein;
import dev.fabmods.ores.vein.VeinSample;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

/**
 * A vein: its ores with their shares, a cut through it, the heights it is at, and where it is. Shows under "Recipes" of
 * each ore.
 */
public final class VeinPage {
    private static final int TEXT = 0x404040;
    private static final int DIM = 0x707070;
    private static final int LINE = 10;
    private static final int GAP = 2;
    /** The height of the screen that the recipe viewer does not give to a page. */
    private static final int AROUND_PAGE = 136;
    private static final int WIDTH = 160;
    /** From one ore to the next, wide enough for a slot and its share. */
    private static final int ORE_WIDTH = 40;
    private static final int ORES_Y = 11;
    private static final int SLICE_Y = ORES_Y + 18 + GAP;

    /** @param part where in the vein it is */
    private record Ore(ItemStack stack, Component share, Component part) {
    }

    private final ResourceLocation id;
    private final int width;
    private final Component name;
    private final List<Ore> ores = new ArrayList<>();
    private final Vein vein;
    private final VeinSample sample;
    private final HeightChart chart;
    private final List<Component> lines = new ArrayList<>();
    private final List<Component> biomes = new ArrayList<>();

    VeinPage(Holder.Reference<Vein> vein, List<Holder.Reference<Vein>> all) {
        id = vein.key().location();
        Vein values = vein.value();
        this.vein = values;
        name = Vein.name(vein.key().location());
        sample = VeinSample.of(vein);
        sample.shares().forEach((ore, share) -> {
            ores.add(new Ore(new ItemStack(ore), Component.literal(share < 0.01 ? "<1%" : Math.round(100 * share) + "%"),
                    Component.translatable("emi.fabores.vein." + part(values.ores(), ore)).withStyle(ChatFormatting.GRAY)));
        });

        var sameDimension = all.stream().map(Holder::value)
                .filter(other -> other.layer().value().dimension() == values.layer().value().dimension()).toList();
        chart = new HeightChart(values, sample,
                sameDimension.stream().mapToInt(other -> other.middleY().min() - other.thickness() / 2 - 1).min().orElseThrow(),
                sameDimension.stream().mapToInt(other -> other.middleY().max() + other.thickness() / 2 + 1).max().orElseThrow());

        int sum = values.layer().value().emptyWeight() + all.stream()
                .filter(other -> other.value().layer().equals(values.layer()))
                .mapToInt(other -> other.value().weight())
                .sum();
        lines.add(Component.translatable("emi.fabores.vein.size", chart.first(), chart.last(), values.diameter().min(), values.diameter().max(), values.thickness()));
        lines.add(sum == 0 ? Layer.name(values.layer())
                : Component.translatable("emi.fabores.vein.share", Layer.name(values.layer()), Math.round(100F * values.weight() / sum) + "%"));
        var more = values.biomeWeights().stream().filter(biome -> biome.add() > 0).map(Vein.BiomeWeight::biomes).toList();
        if (!more.isEmpty()) {
            lines.add(Component.translatable("emi.fabores.vein.biomes",
                    ComponentUtils.formatList(more.stream().flatMap(set -> names(set).stream()).toList(), Component.literal(", "))));
            more.stream().flatMap(HolderSet::stream).distinct().map(VeinPage::name)
                    .sorted(Comparator.comparing(Component::getString)).forEach(biomes::add);
        }
        var font = Minecraft.getInstance().font;
        width = Math.max(Math.max(WIDTH, ores.size() * ORE_WIDTH),
                Math.max(font.width(name), lines.stream().mapToInt(font::width).max().orElse(0)));
    }

    /** The pages of all veins, by layer. */
    public static List<VeinPage> all(HolderLookup.Provider registries) {
        List<Holder.Reference<Vein>> veins = registries.lookupOrThrow(Vein.REGISTRY).listElements()
                .sorted(Comparator.comparing((Holder.Reference<Vein> vein) -> vein.value().layer().getRegisteredName())
                        .thenComparing(vein -> vein.key().location()))
                .toList();
        return veins.stream().map(vein -> new VeinPage(vein, veins)).toList();
    }

    public ResourceLocation vein() {
        return id;
    }

    public List<ItemStack> ores() {
        return ores.stream().map(Ore::stack).toList();
    }

    public int width() {
        return width;
    }

    /** An ore can be in several parts. Then the first counts. */
    private static String part(Vein.Ores ores, Block ore) {
        if (ore == ores.main()) {
            return "main";
        }
        return ores.second().equals(Optional.of(ore)) ? "second" : ores.between().equals(Optional.of(ore)) ? "between" : "rare";
    }

    /** The name of the biome tag, or the names of the biomes. */
    private static List<Component> names(HolderSet<Biome> biomes) {
        return biomes.unwrapKey()
                .map(tag -> List.<Component>of(Component.translatableWithFallback(Tags.getTagTranslationKey(tag), "#" + tag.location())))
                .orElseGet(() -> biomes.stream().map(VeinPage::name).toList());
    }

    private static Component name(Holder<Biome> biome) {
        return Component.translatable(biome.unwrapKey().orElseThrow().location().toLanguageKey("biome"));
    }

    /** As large as the page still fits on the screen. */
    private SlicePicture slice() {
        int free = Minecraft.getInstance().getWindow().getGuiScaledHeight() - AROUND_PAGE;
        SlicePicture slice = new SlicePicture(vein, sample, 3, WIDTH);
        for (int block = 2; block > 0 && height(slice) > free; block--) {
            slice = new SlicePicture(vein, sample, block, WIDTH);
        }
        return slice;
    }

    private int height(SlicePicture slice) {
        return linesY(slice) + lines.size() * LINE;
    }

    private static int linesY(SlicePicture slice) {
        return SLICE_Y + slice.height() + GAP + HeightChart.HEIGHT + GAP;
    }

    /** Depends on the height of the screen. */
    public int height() {
        return height(slice());
    }

    public void draw(PageCanvas canvas) {
        SlicePicture slice = slice();
        int linesY = linesY(slice);
        canvas.text(name, 0, 0, TEXT);
        for (int i = 0; i < ores.size(); i++) {
            Ore ore = ores.get(i);
            canvas.ore(ore.stack, ore.part, i * ORE_WIDTH, ORES_Y);
            canvas.text(ore.share, i * ORE_WIDTH + 20, ORES_Y + 5, TEXT);
        }
        canvas.picture(slice, (width - slice.width()) / 2, SLICE_Y);
        canvas.picture(chart.picture(width), 0, SLICE_Y + slice.height() + GAP);
        for (int i = 0; i < lines.size(); i++) {
            canvas.text(lines.get(i), 0, linesY + i * LINE, DIM);
        }
        if (!biomes.isEmpty()) {
            canvas.tooltip(biomes, 0, linesY + (lines.size() - 1) * LINE, width, LINE);
        }
    }
}
