package dev.fabmods.ores.compat.jei;

import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.compat.page.PageCanvas;
import dev.fabmods.ores.compat.page.VeinPage;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The {@link VeinPage}s in JEI. JEI has one size for all of them: that of the largest. Narrower ones are in the middle of it. */
final class VeinCategory implements IRecipeCategory<VeinPage> {
    static final RecipeType<VeinPage> TYPE = new RecipeType<>(FabOres.id("vein"), VeinPage.class);

    private final List<VeinPage> pages;
    private final IDrawable icon;
    private final int width;

    VeinCategory(IGuiHelper gui, List<VeinPage> pages) {
        this.pages = pages;
        icon = gui.createDrawableItemLike(ModContent.PROSPECTOR_HAMMER.get());
        width = pages.stream().mapToInt(VeinPage::width).max().orElse(1);
    }

    List<VeinPage> pages() {
        return pages;
    }

    @Override
    public RecipeType<VeinPage> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("emi.category.fabores.vein");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return width;
    }

    /** The pages depend on the size of the screen. */
    @Override
    public int getHeight() {
        return pages.stream().mapToInt(VeinPage::height).max().orElse(1);
    }

    @Override
    public ResourceLocation getRegistryName(VeinPage page) {
        return page.vein();
    }

    private int left(VeinPage page) {
        return (width - page.width()) / 2;
    }

    /** JEI asks for the slots here and for everything else in {@link #createRecipeExtras}, so the page is drawn twice. */
    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, VeinPage page, IFocusGroup focuses) {
        int left = left(page);
        page.draw(new PageCanvas() {
            @Override
            public void ore(ItemStack ore, Component tooltip, int x, int y) {
                builder.addOutputSlot(left + x + 1, y + 1).setStandardSlotBackground().addItemStack(ore)
                        .addRichTooltipCallback((slot, lines) -> lines.add(tooltip));
            }

            @Override
            public void text(Component text, int x, int y, int color) {
            }

            @Override
            public void picture(Picture picture, int x, int y) {
            }

            @Override
            public void tooltip(List<Component> lines, int x, int y, int width, int height) {
            }
        });
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, VeinPage page, IFocusGroup focuses) {
        int left = left(page);
        page.draw(new PageCanvas() {
            @Override
            public void ore(ItemStack ore, Component tooltip, int x, int y) {
            }

            @Override
            public void text(Component text, int x, int y, int color) {
                builder.addWidget(new IRecipeWidget() {
                    @Override
                    public ScreenPosition getPosition() {
                        return new ScreenPosition(left + x, y);
                    }

                    @Override
                    public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
                        graphics.drawString(Minecraft.getInstance().font, text, 0, 0, color, false);
                    }
                });
            }

            @Override
            public void picture(Picture picture, int x, int y) {
                builder.addWidget(new PictureWidget(new ScreenPosition(left + x, y), picture));
            }

            @Override
            public void tooltip(List<Component> lines, int x, int y, int width, int height) {
                picture(new Picture() {
                    @Override
                    public int width() {
                        return width;
                    }

                    @Override
                    public int height() {
                        return height;
                    }

                    @Override
                    public void draw(GuiGraphics graphics) {
                    }

                    @Override
                    public List<Component> tooltip(int mouseX, int mouseY) {
                        return lines;
                    }
                }, x, y);
            }
        });
    }

    /** JEI moves the widget to its position, and counts the mouse from there. */
    private record PictureWidget(ScreenPosition position, PageCanvas.Picture picture) implements IRecipeWidget {
        @Override
        public ScreenPosition getPosition() {
            return position;
        }

        @Override
        public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
            picture.draw(graphics);
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
            if (mouseX >= 0 && mouseY >= 0 && mouseX < picture.width() && mouseY < picture.height()) {
                tooltip.addAll(picture.tooltip((int) mouseX, (int) mouseY));
            }
        }
    }
}
