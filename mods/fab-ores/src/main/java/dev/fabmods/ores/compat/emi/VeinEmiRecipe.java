package dev.fabmods.ores.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.vein.Layer;
import dev.fabmods.ores.vein.Vein;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

/** A vein: its name, its ores with their part in the tooltip, and where it is. Shows under "Recipes" of each ore. */
class VeinEmiRecipe extends BasicEmiRecipe {
    static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(FabOres.id("vein"), EmiStack.of(ModContent.PROSPECTOR_HAMMER.get()));
    private static final int TEXT = 0x404040;
    private static final int DIM = 0x707070;
    private static final int LINE = 10;
    private static final int SLOTS_Y = 12;

    private final Component name;
    private final Map<EmiStack, String> ores = new LinkedHashMap<>();
    private final List<Component> lines = new ArrayList<>();

    VeinEmiRecipe(Holder.Reference<Vein> vein, List<Holder.Reference<Vein>> all) {
        // EMI expects a path that starts with a slash for recipes that are not in the recipe manager.
        super(CATEGORY, vein.key().location().withPrefix("/ore_vein/"), 150, 0);
        Vein values = vein.value();
        name = Vein.name(vein.key().location());
        addOre(values.ores().main(), "main");
        values.ores().second().ifPresent(ore -> addOre(ore, "second"));
        values.ores().between().ifPresent(ore -> addOre(ore, "between"));
        values.ores().rare().ifPresent(ore -> addOre(ore, "rare"));

        int sum = values.layer().value().emptyWeight() + all.stream()
                .filter(other -> other.value().layer().equals(values.layer()))
                .mapToInt(other -> other.value().weight())
                .sum();
        lines.add(Layer.name(values.layer()));
        lines.add(Component.translatable("emi.fabores.vein.height", values.middleY().min(), values.middleY().max()));
        lines.add(Component.translatable("emi.fabores.vein.size", values.diameter().min(), values.diameter().max(), values.thickness()));
        if (sum > 0) {
            lines.add(Component.translatable("emi.fabores.vein.share", Math.round(100F * values.weight() / sum) + "%"));
        }
        if (values.biomeWeights().stream().anyMatch(biomes -> biomes.add() > 0)) {
            lines.add(Component.translatable("emi.fabores.vein.biomes"));
        }
        var font = Minecraft.getInstance().font;
        width = Math.max(width, Math.max(font.width(name), lines.stream().mapToInt(font::width).max().orElse(0)));
        height = SLOTS_Y + 21 + lines.size() * LINE;
    }

    /** An ore with two parts gets one slot, with the first part in its tooltip. */
    private void addOre(Block block, String part) {
        EmiStack ore = EmiStack.of(block);
        if (outputs.stream().noneMatch(other -> other.isEqual(ore))) {
            outputs.add(ore);
            ores.put(ore, part);
        }
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addText(name, 0, 0, TEXT, false);
        int x = 0;
        for (Map.Entry<EmiStack, String> ore : ores.entrySet()) {
            widgets.addSlot(ore.getKey(), x, SLOTS_Y)
                    .appendTooltip(Component.translatable("emi.fabores.vein." + ore.getValue()).withStyle(ChatFormatting.GRAY))
                    .recipeContext(this);
            x += 20;
        }
        for (int i = 0; i < lines.size(); i++) {
            widgets.addText(lines.get(i), 0, SLOTS_Y + 21 + i * LINE, DIM, false);
        }
    }
}
