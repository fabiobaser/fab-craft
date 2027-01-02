package dev.fabmods.crops.compat.page;

import static dev.fabmods.crops.compat.page.PageParts.DIM;
import static dev.fabmods.crops.compat.page.PageParts.GOOD;
import static dev.fabmods.crops.compat.page.PageParts.LINE_HEIGHT;
import static dev.fabmods.crops.compat.page.PageParts.SLOT;
import static dev.fabmods.crops.compat.page.PageParts.TEXT;
import static dev.fabmods.crops.compat.page.PageParts.font;

import dev.fabmods.crops.breeding.CrossbreedingRecipe;
import dev.fabmods.crops.client.CrossbreedingScene;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.SeedItem;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.GenomeText;
import dev.fabmods.crops.genetics.NumericGene;
import dev.fabmods.crops.genetics.Trait;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * Where a seed comes from: the parents on the left and right, the child seed with its soil and subsoil in the middle.
 * The chance, the genes both parents need and the biome are to the right of them, so that the view stays low enough
 * for small screens. The default genome of the new crop is below. With LDLib2 installed, a turning 3D scene of the
 * setup is on the right.
 */
public final class CrossbreedingPage extends RecipePage {
    private static final int MIN_WIDTH = 140;
    /** Parent, arrow, child column, arrow, parent. */
    private static final int TOP_WIDTH = SLOT + 3 + 8 + 3 + SLOT + 3 + 8 + 3 + SLOT;
    private static final int TEXT_X = TOP_WIDTH + 8;
    private static final int COLUMN_GAP = 10;
    /** The 3D scene of the setup, to the right of everything else and as high as the view. */
    private static final int SCENE_WIDTH = 80;
    private static final int SCENE_GAP = 6;

    private static final String[] NUMERIC_GENES = {"growth", "yield", "fertility", "resilience"};

    private final Holder.Reference<Crop> result;
    private final List<Holder.Reference<Crop>> parentCrops;
    /** Created when the view is first shown; empty without LDLib2. */
    private Optional<CrossbreedingScene> scene;
    private final List<List<ItemStack>> parents;
    private final List<FormattedCharSequence> text;
    private final GenomeGrid grid;
    private final int separatorY;
    /** The width without the scene. */
    private final int contentWidth;
    private final int gridTop;

    private CrossbreedingPage(
            ResourceLocation id, List<Holder.Reference<Crop>> parents, Holder.Reference<Crop> result,
            CrossbreedingRecipe recipe) {
        super(id);
        this.result = result;
        this.parentCrops = parents;
        this.grid = new GenomeGrid(result.value().genome());
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(
                "emi.fabcrops.crossbreeding.chance",
                Component.literal(PageParts.percent(recipe.chance()) + "%").withColor(GOOD)));
        List<Component> requirements = GenomeText.lines(recipe.requires());
        if (!requirements.isEmpty()) {
            lines.add(Component.translatable("emi.fabcrops.crossbreeding.requires"));
            requirements.forEach(line -> lines.add(Component.literal(" ").append(line)));
        }
        lines.add(PageParts.biome());
        int textWidth = lines.stream().mapToInt(font()::width).max().orElse(0);
        width = Math.max(Math.max(MIN_WIDTH, TEXT_X + textWidth), grid.width());
        this.contentWidth = width;
        if (CrossbreedingScene.isAvailable()) {
            width += SCENE_GAP + SCENE_WIDTH;
        }
        this.text = lines.stream().map(Component::getVisualOrderText).toList();
        int topHeight = Math.max(3 * SLOT, text.size() * LINE_HEIGHT);
        this.separatorY = topHeight + 3;
        this.gridTop = separatorY + 5;
        height = gridTop + LINE_HEIGHT + GenomeGrid.ROWS * LINE_HEIGHT - 1;

        this.parents = parents.stream().map(parent -> allSeeds(parent)).toList();
    }

    @Override
    public List<List<ItemStack>> inputs() {
        return parents;
    }

    @Override
    public List<Output> outputs() {
        return allSeeds(result).stream().map(Output::new).toList();
    }

    /** Empty if a data pack removed one of the crops, or the mod it belongs to is missing. */
    static Optional<CrossbreedingPage> of(
            Holder.Reference<CrossbreedingRecipe> holder, HolderLookup.RegistryLookup<Crop> crops) {
        CrossbreedingRecipe recipe = holder.value();
        List<Holder.Reference<Crop>> parents =
                recipe.parents().stream().flatMap(key -> crops.get(key).stream()).toList();
        if (parents.size() < recipe.parents().size()) {
            return Optional.empty();
        }
        ResourceLocation id = holder.key().location().withPrefix("crossbreeding/");
        return crops.get(recipe.result()).map(result -> new CrossbreedingPage(id, parents, result, recipe));
    }

    /** The seed item, and the seed of vanilla or another mod, so that both lead to this recipe. */
    static List<ItemStack> allSeeds(Holder.Reference<Crop> crop) {
        List<ItemStack> seeds = new ArrayList<>();
        seeds.add(SeedItem.of(crop.key()));
        crop.value().seed().ifPresent(item -> seeds.add(new ItemStack(item)));
        return seeds;
    }

    @Override
    public void draw(PageCanvas canvas) {
        int x = 0;
        canvas.slot(PageCanvas.Role.INPUT, parents.get(0), x, 0);
        PageParts.addSmallArrow(canvas, x + SLOT + 3, 5, false);
        int childX = x + SLOT + 3 + 8 + 3;
        canvas.slot(PageCanvas.Role.OUTPUT, List.of(SeedItem.of(result.key())), childX, 0);
        PageParts.addSoilSlots(canvas, PageCanvas.Role.DISPLAY, result.value(), childX, SLOT);
        PageParts.addSmallArrow(canvas, childX + SLOT + 3, 5, true);
        canvas.slot(PageCanvas.Role.INPUT, parents.get(1), childX + SLOT + 3 + 8 + 3, 0);

        PageParts.addLines(canvas, text, TEXT_X, 1, TEXT);
        PageParts.addSeparator(canvas, separatorY, contentWidth);
        canvas.text(Component.translatable("emi.fabcrops.default_genome"), 0, gridTop, TEXT);
        grid.addTo(canvas, gridTop + LINE_HEIGHT);
        if (scene == null) {
            scene = CrossbreedingScene.create(parentCrops, result);
        }
        scene.ifPresent(setup -> canvas.drawing(
                contentWidth + SCENE_GAP, 0, SCENE_WIDTH, height,
                (graphics, delta) -> setup.render(graphics, 0, 0, SCENE_WIDTH, height, delta)));
    }

    /**
     * The genome in two columns: the number genes with their value and alleles on the left, Climate and Trait on the
     * right, each with its name above its value.
     */
    private static final class GenomeGrid {
        static final int ROWS = 4;

        private final List<Component> names;
        private final List<String> values;
        private final List<String> alleles;
        private final List<Component> rightColumn;
        private final int valueX;
        private final int allelesX;
        private final int rightX;
        private final int width;

        GenomeGrid(Genome genome) {
            List<AllelePair<Integer>> numbers =
                    List.of(genome.growth(), genome.yield(), genome.fertility(), genome.resilience());
            names = Stream.of(NUMERIC_GENES)
                    .map(gene -> (Component) Component.translatable("gene.fabcrops." + gene))
                    .toList();
            values = numbers.stream().map(pair -> "" + NumericGene.express(pair)).toList();
            alleles = numbers.stream()
                    .map(pair -> "[" + pair.first() + "|" + pair.second() + "]")
                    .toList();
            rightColumn = List.of(
                    Component.translatable("gene.fabcrops.climate").append(":"),
                    Climate.express(genome.climate()).displayName(),
                    Component.translatable("gene.fabcrops.trait").append(":"),
                    Trait.express(genome.trait()).displayName());
            valueX = names.stream().mapToInt(font()::width).max().orElse(0) + 4;
            allelesX = valueX + values.stream().mapToInt(font()::width).max().orElse(0) + 4;
            rightX = allelesX + alleles.stream().mapToInt(font()::width).max().orElse(0) + COLUMN_GAP;
            width = rightX + rightColumn.stream().mapToInt(font()::width).max().orElse(0) + 4;
        }

        int width() {
            return width;
        }

        void addTo(PageCanvas canvas, int top) {
            for (int row = 0; row < ROWS; row++) {
                int y = top + row * LINE_HEIGHT;
                canvas.text(names.get(row), 0, y, TEXT);
                canvas.text(Component.literal(values.get(row)), valueX, y, TEXT);
                canvas.text(Component.literal(alleles.get(row)), allelesX, y, DIM);
                boolean isName = row % 2 == 0;
                canvas.text(rightColumn.get(row), rightX + (isName ? 0 : 4), y, isName ? TEXT : DIM);
            }
        }
    }
}
