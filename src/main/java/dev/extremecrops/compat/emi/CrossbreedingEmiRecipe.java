package dev.extremecrops.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.ModContent;
import dev.extremecrops.breeding.CrossbreedingRecipe;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.crop.SeedItem;
import dev.extremecrops.genetics.GenomeText;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Shows both parents, the new crop, its chance and the genes that the parents need. */
class CrossbreedingEmiRecipe extends BasicEmiRecipe {
    static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(ExtremeCrops.id("crossbreeding"), EmiStack.of(ModContent.CROP_STICKS_ITEM.get()));

    private static final int WIDTH = 118;
    private static final int TEXT_TOP = 22;
    private static final int LINE_HEIGHT = 10;
    private static final int TEXT_COLOR = 0x404040;

    private final List<EmiStack> parents;
    private final List<Component> text;

    private CrossbreedingEmiRecipe(
            ResourceLocation id,
            List<Holder.Reference<Crop>> parents,
            Holder.Reference<Crop> result,
            List<Component> text) {
        super(CATEGORY, id, WIDTH, TEXT_TOP + text.size() * LINE_HEIGHT);
        this.parents = parents.stream().map(CrossbreedingEmiRecipe::seed).toList();
        this.text = text;
        parents.forEach(parent -> inputs.add(EmiIngredient.of(allSeeds(parent))));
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
        List<Component> text = new ArrayList<>();
        text.add(Component.translatable("emi.extremecrops.crossbreeding.chance", percent(recipe.chance())));
        List<Component> requirements = GenomeText.lines(recipe.requires());
        if (!requirements.isEmpty()) {
            text.add(Component.translatable("emi.extremecrops.crossbreeding.requires"));
            requirements.forEach(line -> text.add(Component.literal("  ").append(line)));
        }
        // EMI expects a path that starts with a slash for recipes that are not in the recipe manager.
        ResourceLocation id = holder.key().location().withPrefix("/crossbreeding/");
        return crops.get(recipe.result()).map(result -> new CrossbreedingEmiRecipe(id, parents, result, text));
    }

    /** For example "15" or "0.5". */
    private static String percent(float chance) {
        return new BigDecimal(Float.toString(chance))
                .movePointRight(2)
                .round(new MathContext(3))
                .stripTrailingZeros()
                .toPlainString();
    }

    private static EmiStack seed(Holder.Reference<Crop> crop) {
        return EmiStack.of(SeedItem.of(crop.key()));
    }

    /** The seed item, and the seed of vanilla or another mod, so that both lead to this recipe. */
    private static List<EmiStack> allSeeds(Holder.Reference<Crop> crop) {
        List<EmiStack> seeds = new ArrayList<>();
        seeds.add(seed(crop));
        crop.value().seed().ifPresent(item -> seeds.add(EmiStack.of(item)));
        return seeds;
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(parents.get(0), 0, 0);
        widgets.addTexture(EmiTexture.PLUS, 23, 3);
        widgets.addSlot(parents.get(1), 41, 0);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 66, 1);
        widgets.addSlot(outputs.getFirst(), 100, 0).recipeContext(this);
        for (int i = 0; i < text.size(); i++) {
            widgets.addText(text.get(i), 0, TEXT_TOP + i * LINE_HEIGHT, TEXT_COLOR, false);
        }
    }
}
