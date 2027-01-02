package dev.fabmods.crops.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.crops.compat.page.PageCanvas;
import dev.fabmods.crops.compat.page.PageParts;
import dev.fabmods.crops.compat.page.RecipePage;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** A {@link RecipePage} in EMI. */
final class PageEmiRecipe extends BasicEmiRecipe {
    private final RecipePage page;

    PageEmiRecipe(EmiRecipeCategory category, RecipePage page) {
        // EMI expects a path that starts with a slash for recipes that are not in the recipe manager.
        super(category, page.id().withPrefix("/"), page.width(), page.height());
        this.page = page;
        page.inputs().forEach(stacks -> inputs.add(ingredient(stacks)));
        for (RecipePage.Output output : page.outputs()) {
            EmiStack stack = EmiStack.of(output.stack());
            outputs.add(output.chance() < 1 ? stack.setChance(output.chance()) : stack);
        }
    }

    private static EmiIngredient ingredient(List<ItemStack> stacks) {
        return EmiIngredient.of(stacks.stream().map(EmiStack::of).toList());
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        page.draw(new Canvas(widgets));
    }

    private final class Canvas implements PageCanvas {
        private final WidgetHolder widgets;

        Canvas(WidgetHolder widgets) {
            this.widgets = widgets;
        }

        @Override
        public Slot slot(Role role, List<ItemStack> stacks, int x, int y) {
            SlotWidget slot = widgets.addSlot(ingredient(stacks), x, y);
            if (role == Role.OUTPUT) {
                slot.recipeContext(PageEmiRecipe.this);
            }
            return new Slot() {
                @Override
                public Slot tooltip(Component line) {
                    slot.appendTooltip(line);
                    return this;
                }

                @Override
                public Slot label(String text, int color) {
                    drawing(x, y, PageParts.SLOT, PageParts.SLOT, (graphics, delta) -> PageParts.drawLabel(graphics, text, color));
                    return this;
                }
            };
        }

        @Override
        public void text(FormattedCharSequence text, int x, int y, int color) {
            widgets.addText(text, x, y, color, false);
        }

        @Override
        public void arrow(int x, int y) {
            widgets.addTexture(EmiTexture.EMPTY_ARROW, x, y);
        }

        @Override
        public void drawing(int x, int y, int width, int height, Drawing drawing) {
            widgets.addDrawable(x, y, width, height, (graphics, mouseX, mouseY, delta) -> drawing.draw(graphics, delta));
        }

        @Override
        public void tooltip(List<Component> lines, int x, int y, int width, int height) {
            widgets.addTooltipText(lines, x, y, width, height);
        }
    }
}
