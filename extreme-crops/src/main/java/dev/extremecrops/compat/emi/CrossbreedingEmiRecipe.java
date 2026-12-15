package dev.extremecrops.compat.emi;

import static dev.extremecrops.compat.emi.CropWidgets.DIM;
import static dev.extremecrops.compat.emi.CropWidgets.GOOD;
import static dev.extremecrops.compat.emi.CropWidgets.LINE_HEIGHT;
import static dev.extremecrops.compat.emi.CropWidgets.SLOT;
import static dev.extremecrops.compat.emi.CropWidgets.TEXT;
import static dev.extremecrops.compat.emi.CropWidgets.font;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.ModContent;
import dev.extremecrops.breeding.CrossbreedingRecipe;
import dev.extremecrops.client.CrossbreedingScene;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.crop.SeedItem;
import dev.extremecrops.genetics.AllelePair;
import dev.extremecrops.genetics.Climate;
import dev.extremecrops.genetics.Genome;
import dev.extremecrops.genetics.GenomeText;
import dev.extremecrops.genetics.NumericGene;
import dev.extremecrops.genetics.Trait;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/**
 * Where a seed comes from: the parents on the left and right, the child seed with its soil and subsoil in the middle.
 * The chance, the genes both parents need and the biome are to the right of them, so that the view stays low enough
 * for small screens. The default genome of the new crop is below. With LDLib2 installed, a turning 3D scene of the
 * setup is on the right.
 */
class CrossbreedingEmiRecipe extends BasicEmiRecipe {
    static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(ExtremeCrops.id("crossbreeding"), EmiStack.of(ModContent.CROP_STICKS_ITEM.get()));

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
    private final List<EmiIngredient> parents;
    private final List<FormattedCharSequence> text;
    private final GenomeGrid grid;
    private final int separatorY;
    /** The width without the scene. */
    private final int contentWidth;
    private final int gridTop;

    private CrossbreedingEmiRecipe(
            ResourceLocation id, List<Holder.Reference<Crop>> parents, Holder.Reference<Crop> result,
            CrossbreedingRecipe recipe) {
        super(CATEGORY, id, MIN_WIDTH, 0);
        this.result = result;
        this.parentCrops = parents;
        this.grid = new GenomeGrid(result.value().genome());
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(
                "emi.extremecrops.crossbreeding.chance",
                Component.literal(CropWidgets.percent(recipe.chance()) + "%").withColor(GOOD)));
        List<Component> requirements = GenomeText.lines(recipe.requires());
        if (!requirements.isEmpty()) {
            lines.add(Component.translatable("emi.extremecrops.crossbreeding.requires"));
            requirements.forEach(line -> lines.add(Component.literal(" ").append(line)));
        }
        lines.add(CropWidgets.biome());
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

        this.parents = parents.stream().map(parent -> EmiIngredient.of(allSeeds(parent))).toList();
        inputs.addAll(this.parents);
        outputs.addAll(allSeeds(result));
    }

    /** Empty if a data pack removed one of the crops, or the mod it belongs to is missing. */
    static Optional<CrossbreedingEmiRecipe> of(
            Holder.Reference<CrossbreedingRecipe> holder, HolderLookup.RegistryLookup<Crop> crops) {
        CrossbreedingRecipe recipe = holder.value();
        List<Holder.Reference<Crop>> parents =
                recipe.parents().stream().flatMap(key -> crops.get(key).stream()).toList();
        if (parents.size() < recipe.parents().size()) {
            return Optional.empty();
        }
        // EMI expects a path that starts with a slash for recipes that are not in the recipe manager.
        ResourceLocation id = holder.key().location().withPrefix("/crossbreeding/");
        return crops.get(recipe.result()).map(result -> new CrossbreedingEmiRecipe(id, parents, result, recipe));
    }

    /** The seed item, and the seed of vanilla or another mod, so that both lead to this recipe. */
    static List<EmiStack> allSeeds(Holder.Reference<Crop> crop) {
        List<EmiStack> seeds = new ArrayList<>();
        seeds.add(EmiStack.of(SeedItem.of(crop.key())));
        crop.value().seed().ifPresent(item -> seeds.add(EmiStack.of(item)));
        return seeds;
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int x = 0;
        widgets.addSlot(parents.get(0), x, 0);
        CropWidgets.addSmallArrow(widgets, x + SLOT + 3, 5, false);
        int childX = x + SLOT + 3 + 8 + 3;
        widgets.addSlot(EmiStack.of(SeedItem.of(result.key())), childX, 0).recipeContext(this);
        CropWidgets.addSoilSlots(widgets, result.value(), childX, SLOT);
        CropWidgets.addSmallArrow(widgets, childX + SLOT + 3, 5, true);
        widgets.addSlot(parents.get(1), childX + SLOT + 3 + 8 + 3, 0);

        CropWidgets.addLines(widgets, text, TEXT_X, 1, TEXT);
        CropWidgets.addSeparator(widgets, separatorY, contentWidth);
        widgets.addText(Component.translatable("emi.extremecrops.default_genome"), 0, gridTop, TEXT, false);
        grid.addTo(widgets, gridTop + LINE_HEIGHT);
        if (scene == null) {
            scene = CrossbreedingScene.create(parentCrops, result);
        }
        scene.ifPresent(setup -> widgets.add(
                new SceneWidget(setup, contentWidth + SCENE_GAP, 0, SCENE_WIDTH, height)));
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
                    .map(gene -> (Component) Component.translatable("gene.extremecrops." + gene))
                    .toList();
            values = numbers.stream().map(pair -> "" + NumericGene.express(pair)).toList();
            alleles = numbers.stream()
                    .map(pair -> "[" + pair.first() + "|" + pair.second() + "]")
                    .toList();
            rightColumn = List.of(
                    Component.translatable("gene.extremecrops.climate").append(":"),
                    Climate.express(genome.climate()).displayName(),
                    Component.translatable("gene.extremecrops.trait").append(":"),
                    Trait.express(genome.trait()).displayName());
            valueX = names.stream().mapToInt(font()::width).max().orElse(0) + 4;
            allelesX = valueX + values.stream().mapToInt(font()::width).max().orElse(0) + 4;
            rightX = allelesX + alleles.stream().mapToInt(font()::width).max().orElse(0) + COLUMN_GAP;
            width = rightX + rightColumn.stream().mapToInt(font()::width).max().orElse(0) + 4;
        }

        int width() {
            return width;
        }

        void addTo(WidgetHolder widgets, int top) {
            for (int row = 0; row < ROWS; row++) {
                int y = top + row * LINE_HEIGHT;
                widgets.addText(names.get(row), 0, y, TEXT, false);
                widgets.addText(Component.literal(values.get(row)), valueX, y, TEXT, false);
                widgets.addText(Component.literal(alleles.get(row)), allelesX, y, DIM, false);
                boolean isName = row % 2 == 0;
                widgets.addText(rightColumn.get(row), rightX + (isName ? 0 : 4), y, isName ? TEXT : DIM, false);
            }
        }
    }
}
