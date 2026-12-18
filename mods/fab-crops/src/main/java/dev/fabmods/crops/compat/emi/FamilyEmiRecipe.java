package dev.fabmods.crops.compat.emi;

import static dev.fabmods.crops.compat.emi.CropWidgets.DIM;
import static dev.fabmods.crops.compat.emi.CropWidgets.GOOD;
import static dev.fabmods.crops.compat.emi.CropWidgets.LINE_HEIGHT;
import static dev.fabmods.crops.compat.emi.CropWidgets.SLOT;
import static dev.fabmods.crops.compat.emi.CropWidgets.TEXT;
import static dev.fabmods.crops.compat.emi.CropWidgets.font;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import dev.fabmods.crops.genetics.GenomeText;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

/**
 * A crop family: its name, its chance and the tier rule at the top, then one row of seeds per tier. The tooltip of a
 * seed shows its tier, weight and the genes both parents need. All members are inputs and outputs, so the family shows
 * under "Uses" and "Recipes" of each of them.
 *
 * <p>A large family is split into pages of whole tiers, so that the view fits on small screens: see {@link #of}.
 */
class FamilyEmiRecipe extends BasicEmiRecipe {
    static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(FabCrops.id("family"), EmiStack.of(ModContent.CROP_STICKS_ITEM.get()));

    private static final int MIN_WIDTH = 140;
    private static final int SLOTS_PER_ROW = 9;
    /** The most rows of seeds on one page. A tier with more gets a page of its own. */
    private static final int ROWS_PER_PAGE = 3;
    private static final int ROW_GAP = 3;

    private final List<FormattedCharSequence> text;
    private final int separatorY;
    private final int labelWidth;
    /** The members by tier, lowest first. */
    private final Map<Integer, List<Holder.Reference<Crop>>> tiers = new TreeMap<>();

    /** The pages of a family: one, or more if its tiers need more than {@link #ROWS_PER_PAGE} rows. */
    static List<FamilyEmiRecipe> of(CropFamily family, Settings settings) {
        Map<Integer, List<Holder.Reference<Crop>>> all = new TreeMap<>();
        family.members().forEach(crop ->
                all.computeIfAbsent(crop.value().tier(), tier -> new ArrayList<>()).add(crop));
        List<Map<Integer, List<Holder.Reference<Crop>>>> pages = new ArrayList<>();
        Map<Integer, List<Holder.Reference<Crop>>> page = new TreeMap<>();
        int rows = 0;
        for (Map.Entry<Integer, List<Holder.Reference<Crop>>> tier : all.entrySet()) {
            int tierRows = rows(tier.getValue());
            if (!page.isEmpty() && rows + tierRows > ROWS_PER_PAGE) {
                pages.add(page);
                page = new TreeMap<>();
                rows = 0;
            }
            page.put(tier.getKey(), tier.getValue());
            rows += tierRows;
        }
        if (!page.isEmpty()) {
            pages.add(page);
        }
        List<FamilyEmiRecipe> recipes = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            recipes.add(new FamilyEmiRecipe(family, settings, pages.get(i), i + 1, pages.size()));
        }
        return recipes;
    }

    private static int rows(List<?> members) {
        return (members.size() + SLOTS_PER_ROW - 1) / SLOTS_PER_ROW;
    }

    private FamilyEmiRecipe(
            CropFamily family,
            Settings settings,
            Map<Integer, List<Holder.Reference<Crop>>> tiers,
            int page,
            int pages) {
        // EMI expects a path that starts with a slash for recipes that are not in the recipe manager.
        super(
                CATEGORY,
                family.key().location().withPrefix("/family/").withSuffix(page == 1 ? "" : "/" + page),
                MIN_WIDTH,
                0);
        this.tiers.putAll(tiers);

        Component name = pages == 1
                ? family.displayName()
                : Component.translatable("emi.fabcrops.family.page", family.displayName(), page, pages);
        List<Component> lines = List.of(
                name,
                Component.translatable(
                                "emi.fabcrops.family.chance",
                                Component.literal(CropWidgets.percent(settings.breeding().familyChance()) + "%")
                                        .withColor(GOOD))
                        .withColor(DIM),
                Component.translatable("emi.fabcrops.family.tier_rule").withColor(DIM));
        labelWidth = tiers.keySet().stream()
                        .mapToInt(tier -> font().width(tierLabel(tier)))
                        .max()
                        .orElse(0)
                + 4;
        int rowWidth = labelWidth
                + SLOT * Math.min(SLOTS_PER_ROW, tiers.values().stream().mapToInt(List::size).max().orElse(0));
        width = Math.max(
                Math.max(MIN_WIDTH, rowWidth), lines.stream().mapToInt(font()::width).max().orElse(0));
        text = lines.stream().flatMap(line -> CropWidgets.wrap(line, width).stream()).toList();
        separatorY = text.size() * LINE_HEIGHT + 2;
        int rows = tiers.values().stream().mapToInt(FamilyEmiRecipe::rows).sum();
        height = separatorY + 5 + rows * SLOT + (tiers.size() - 1) * ROW_GAP;

        tiers.values().stream().flatMap(List::stream).forEach(crop -> {
            EmiIngredient seeds = EmiIngredient.of(CrossbreedingEmiRecipe.allSeeds(crop));
            inputs.add(seeds);
            outputs.addAll(CrossbreedingEmiRecipe.allSeeds(crop));
        });
    }

    private static MutableComponent tierLabel(int tier) {
        return Component.translatable("emi.fabcrops.family.tier", tier);
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        CropWidgets.addLines(widgets, text, 0, 0, TEXT);
        CropWidgets.addSeparator(widgets, separatorY, width);
        int y = separatorY + 5;
        for (Map.Entry<Integer, List<Holder.Reference<Crop>>> tier : tiers.entrySet()) {
            widgets.addText(tierLabel(tier.getKey()), 0, y + 5, DIM, false);
            List<Holder.Reference<Crop>> members = tier.getValue();
            for (int i = 0; i < members.size(); i++) {
                Holder.Reference<Crop> crop = members.get(i);
                int x = labelWidth + (i % SLOTS_PER_ROW) * SLOT;
                int slotY = y + (i / SLOTS_PER_ROW) * SLOT;
                var slot = widgets.addSlot(EmiIngredient.of(CrossbreedingEmiRecipe.allSeeds(crop)), x, slotY)
                        .recipeContext(this);
                tooltip(crop.value()).forEach(slot::appendTooltip);
            }
            y += rows(members) * SLOT + ROW_GAP;
        }
    }

    /** Tier, weight and the genes both parents need. */
    private static List<Component> tooltip(Crop crop) {
        List<Component> lines = new ArrayList<>();
        lines.add(tierLabel(crop.tier()).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("emi.fabcrops.family.weight", CropWidgets.amount(crop.weight()))
                .withStyle(ChatFormatting.GRAY));
        List<Component> requirements = GenomeText.lines(crop.requires());
        if (!requirements.isEmpty()) {
            lines.add(Component.translatable("emi.fabcrops.crossbreeding.requires").withStyle(ChatFormatting.GRAY));
            requirements.forEach(line -> lines.add(
                    Component.literal(" ").append(line).withStyle(ChatFormatting.GRAY)));
        }
        return lines;
    }
}
