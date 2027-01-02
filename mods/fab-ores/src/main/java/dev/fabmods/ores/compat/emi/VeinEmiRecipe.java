package dev.fabmods.ores.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.compat.page.PageCanvas;
import dev.fabmods.ores.compat.page.VeinPage;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A {@link VeinPage} in EMI. */
final class VeinEmiRecipe extends BasicEmiRecipe {
    static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(FabOres.id("vein"), EmiStack.of(ModContent.PROSPECTOR_HAMMER.get()));

    private final VeinPage page;

    VeinEmiRecipe(VeinPage page) {
        super(CATEGORY, RecipeLookup.id(page.vein()), page.width(), 0);
        this.page = page;
        page.ores().forEach(ore -> outputs.add(EmiStack.of(ore)));
    }

    @Override
    public int getDisplayHeight() {
        return page.height();
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        page.draw(new PageCanvas() {
            @Override
            public void ore(ItemStack ore, Component tooltip, int x, int y) {
                widgets.addSlot(EmiStack.of(ore), x, y).appendTooltip(tooltip).recipeContext(VeinEmiRecipe.this);
            }

            @Override
            public void text(Component text, int x, int y, int color) {
                widgets.addText(text, x, y, color, false);
            }

            @Override
            public void picture(Picture picture, int x, int y) {
                widgets.addDrawable(x, y, picture.width(), picture.height(), (graphics, mouseX, mouseY, delta) -> picture.draw(graphics))
                        .tooltip((mouseX, mouseY) -> picture.tooltip(mouseX - x, mouseY - y).stream()
                                .map(line -> ClientTooltipComponent.create(line.getVisualOrderText())).toList());
            }

            @Override
            public void tooltip(List<Component> lines, int x, int y, int width, int height) {
                widgets.addTooltipText(lines, x, y, width, height);
            }
        });
    }
}
