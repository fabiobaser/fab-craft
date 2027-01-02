package dev.fabmods.crops.compat.jei;

import dev.fabmods.crops.compat.page.CropPages;
import dev.fabmods.crops.compat.page.PageCanvas;
import dev.fabmods.crops.compat.page.PageParts;
import dev.fabmods.crops.compat.page.RecipePage;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * The {@link RecipePage}s of one category in JEI. JEI has one size for all pages of a category, so it gets the size of the
 * largest; narrower pages are in the middle of it.
 */
final class PageCategory extends AbstractRecipeCategory<RecipePage> {
    private final List<RecipePage> pages;

    PageCategory(IGuiHelper gui, CropPages.Category category, List<RecipePage> pages) {
        super(new RecipeType<>(category.id(), RecipePage.class), category.title(), gui.createDrawableItemLike(category.icon()),
                pages.stream().mapToInt(RecipePage::width).max().orElse(1),
                pages.stream().mapToInt(RecipePage::height).max().orElse(1));
        this.pages = pages;
    }

    List<RecipePage> pages() {
        return pages;
    }

    @Override
    public ResourceLocation getRegistryName(RecipePage page) {
        return page.id();
    }

    private int left(RecipePage page) {
        return (getWidth() - page.width()) / 2;
    }

    /** JEI asks for the slots here and for everything else in {@link #createRecipeExtras}, so the page is drawn twice. */
    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipePage page, IFocusGroup focuses) {
        page.draw(new Slots(builder, left(page)));
        // What the recipe is found through, also if its slots do not show it, such as the seeds of other mods
        page.inputs().forEach(stacks -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStacks(stacks));
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
                .addItemStacks(page.outputs().stream().map(RecipePage.Output::stack).toList());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipePage page, IFocusGroup focuses) {
        page.draw(new Extras(builder, left(page)));
    }

    private record Slots(IRecipeLayoutBuilder builder, int left) implements PageCanvas {
        @Override
        public Slot slot(Role role, List<ItemStack> stacks, int x, int y) {
            IRecipeSlotBuilder slot = builder.addSlot(switch (role) {
                case INPUT -> RecipeIngredientRole.INPUT;
                case OUTPUT -> RecipeIngredientRole.OUTPUT;
                case DISPLAY -> RecipeIngredientRole.RENDER_ONLY;
            }, left + x + 1, y + 1).setStandardSlotBackground().addItemStacks(stacks);
            return new Slot() {
                @Override
                public Slot tooltip(Component line) {
                    slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(line));
                    return this;
                }

                @Override
                public Slot label(String text, int color) {
                    slot.setOverlay(new Label(text, color), -1, -1);
                    return this;
                }
            };
        }

        @Override
        public void text(FormattedCharSequence text, int x, int y, int color) {}

        @Override
        public void arrow(int x, int y) {}

        @Override
        public void drawing(int x, int y, int width, int height, Drawing drawing) {}

        @Override
        public void tooltip(List<Component> lines, int x, int y, int width, int height) {}
    }

    private record Extras(IRecipeExtrasBuilder builder, int left) implements PageCanvas {
        private static final Slot NO_SLOT = new Slot() {
            @Override
            public Slot tooltip(Component line) {
                return this;
            }

            @Override
            public Slot label(String text, int color) {
                return this;
            }
        };

        @Override
        public Slot slot(Role role, List<ItemStack> stacks, int x, int y) {
            return NO_SLOT;
        }

        @Override
        public void text(FormattedCharSequence text, int x, int y, int color) {
            drawing(x, y, 0, 0, (graphics, delta) -> graphics.drawString(PageParts.font(), text, 0, 0, color, false));
        }

        @Override
        public void arrow(int x, int y) {
            builder.addRecipeArrowWidget().setPosition(left + x, y);
        }

        @Override
        public void drawing(int x, int y, int width, int height, Drawing drawing) {
            builder.addWidget(new DrawingWidget(new ScreenPosition(left + x, y), drawing));
        }

        @Override
        public void tooltip(List<Component> lines, int x, int y, int width, int height) {
            builder.addWidget(new TooltipWidget(new ScreenPosition(left + x, y), width, height, lines));
        }
    }

    /** JEI moves the widget to its position before it draws. */
    private record DrawingWidget(ScreenPosition position, PageCanvas.Drawing drawing) implements IRecipeWidget {
        @Override
        public ScreenPosition getPosition() {
            return position;
        }

        @Override
        public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
            drawing.draw(graphics, Minecraft.getInstance().getTimer().getRealtimeDeltaTicks());
        }
    }

    private record TooltipWidget(ScreenPosition position, int width, int height, List<Component> lines) implements IRecipeWidget {
        @Override
        public ScreenPosition getPosition() {
            return position;
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
            if (mouseX >= 0 && mouseY >= 0 && mouseX < width && mouseY < height) {
                tooltip.addAll(lines);
            }
        }
    }

    private record Label(String text, int color) implements IDrawable {
        @Override
        public int getWidth() {
            return PageParts.SLOT;
        }

        @Override
        public int getHeight() {
            return PageParts.SLOT;
        }

        @Override
        public void draw(GuiGraphics graphics, int x, int y) {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0);
            PageParts.drawLabel(graphics, text, color);
            graphics.pose().popPose();
        }
    }
}
