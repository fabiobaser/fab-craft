package dev.fabmods.crops.compat.emi;

import static dev.fabmods.crops.compat.emi.CropWidgets.DIM;
import static dev.fabmods.crops.compat.emi.CropWidgets.SLOT;
import static dev.fabmods.crops.compat.emi.CropWidgets.TEXT;
import static dev.fabmods.crops.compat.emi.CropWidgets.font;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import dev.fabmods.crops.crop.Product;
import dev.fabmods.crops.genetics.NumericGene;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Items;

/**
 * What a crop produces: seed, soil and subsoil, an arrow and the harvest items, then the name, biome, nutrient demand
 * and the time to ripe. It is the recipe of the harvest items.
 */
class CropEmiRecipe extends BasicEmiRecipe {
    static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(FabCrops.id("crop"), EmiStack.of(Items.WHEAT));

    private static final int MIN_WIDTH = 140;
    private static final int ARROW_X = SLOT + 6;
    private static final int PRODUCTS_X = ARROW_X + 24 + 6;
    private static final int PRODUCTS_PER_ROW = 5;
    private static final int TEXT_TOP = 3 * SLOT + 4;
    private static final int RARE_COLOR = 0xFFFF55;
    private static final int AMOUNT_COLOR = 0xFFFFFF;

    private final Holder.Reference<Crop> crop;
    private final EmiIngredient seeds;
    private final List<Product> products;
    private final List<FormattedCharSequence> text;
    /** The families of the crop beside the subsoil slot, if they fit there. */
    private FormattedCharSequence families;

    CropEmiRecipe(Holder.Reference<Crop> crop, Settings settings, List<CropFamily> families) {
        // EMI expects a path that starts with a slash for recipes that are not in the recipe manager.
        super(CATEGORY, crop.key().location().withPrefix("/crop/"), MIN_WIDTH, 0);
        this.crop = crop;
        this.seeds = EmiIngredient.of(CrossbreedingEmiRecipe.allSeeds(crop));
        this.products = crop.value().harvest();

        int growth = NumericGene.express(crop.value().genome().growth());
        int seconds = Math.round(crop.value().growthSeconds() / settings.growth().speed(growth));
        List<Component> lines = new ArrayList<>(List.of(
                Crop.displayName(crop.key()),
                CropWidgets.biome().copy().withColor(DIM),
                Component.translatable(
                                "emi.fabcrops.nutrient_demand",
                                settings.soil().nutrientDemand(crop.value().genome()),
                                settings.soil().naturalNutrients())
                        .withColor(DIM),
                Component.translatable("emi.fabcrops.time_to_ripe", seconds, growth)
                        .withColor(DIM)));
        List<Component> familyNames = families.stream()
                .filter(family -> family.contains(crop))
                .map(CropFamily::displayName)
                .toList();
        int columns = Math.min(products.size(), PRODUCTS_PER_ROW);
        width = Math.max(
                Math.max(MIN_WIDTH, PRODUCTS_X + columns * SLOT),
                lines.stream().mapToInt(font()::width).max().orElse(0));
        if (!familyNames.isEmpty()) {
            Component names = ComponentUtils.formatList(familyNames, Component.literal(", "));
            Component familiesLine = Component.translatable("emi.fabcrops.families", names).withColor(DIM);
            // Beside the subsoil slot there is room, as long as the products fill only one row. There the line does not
            // make the view higher, which matters on small screens.
            boolean fitsBesideSoil = products.size() <= PRODUCTS_PER_ROW
                    && font().width(familiesLine) <= width - ARROW_X;
            if (fitsBesideSoil) {
                this.families = familiesLine.getVisualOrderText();
            } else {
                lines.add(familiesLine);
            }
        }
        text = lines.stream().flatMap(line -> CropWidgets.wrap(line, width).stream()).toList();
        height = TEXT_TOP + text.size() * CropWidgets.LINE_HEIGHT - 1;

        inputs.add(seeds);
        inputs.add(CropWidgets.soil(crop.value()));
        products.forEach(product -> outputs.add(stack(product)));
    }

    /**
     * Whole amounts are drawn by EMI. A product that comes only sometimes gets its chance, and other fractions are the
     * average amount.
     */
    private static EmiStack stack(Product product) {
        float count = product.count();
        if (count >= 1 && count == Math.floor(count)) {
            return EmiStack.of(product.item(), (long) count);
        }
        EmiStack stack = EmiStack.of(product.item());
        if (count < 1) {
            stack.setChance(count);
        }
        return stack;
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(seeds, 0, 0);
        CropWidgets.addSoilSlots(widgets, crop.value(), 0, SLOT);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, ARROW_X, SLOT);
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            int x = PRODUCTS_X + (i % PRODUCTS_PER_ROW) * SLOT;
            int y = SLOT + (i / PRODUCTS_PER_ROW) * SLOT;
            var slot = widgets.addSlot(outputs.get(i), x, y).recipeContext(this);
            float count = product.count();
            if (count < 1) {
                CropWidgets.addSlotLabel(widgets, CropWidgets.percent(count) + "%", RARE_COLOR, x, y);
            } else if (count != Math.floor(count)) {
                String amount = CropWidgets.amount(count);
                CropWidgets.addSlotLabel(widgets, amount, AMOUNT_COLOR, x, y);
                slot.appendTooltip(Component.translatable("emi.fabcrops.average", amount)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        CropWidgets.addLines(widgets, text, 0, TEXT_TOP, TEXT);
        if (families != null) {
            widgets.addText(families, ARROW_X, 2 * SLOT + 5, DIM, false);
        }
    }
}
