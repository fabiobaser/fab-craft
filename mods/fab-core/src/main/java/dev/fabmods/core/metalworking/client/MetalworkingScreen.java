package dev.fabmods.core.metalworking.client;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.metalworking.MetalworkingInput;
import dev.fabmods.core.metalworking.MetalworkingMenu;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The screen of the Metalworking Bench (mockup: docs/design/metalworking-bench). */
public class MetalworkingScreen extends AbstractContainerScreen<MetalworkingMenu> {
    private static final ResourceLocation BACKGROUND = FabCore.id("textures/gui/container/metalworking_bench.png");
    private static final ResourceLocation RECIPE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe");
    private static final ResourceLocation RECIPE_SELECTED = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_selected");
    private static final ResourceLocation RECIPE_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_highlighted");
    private static final ResourceLocation SCROLLER = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
    private static final ResourceLocation SCROLLER_DISABLED = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller_disabled");
    private static final int LIST_X = 52;
    private static final int LIST_Y = 15;
    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    private static final int BUTTON_W = 16;
    private static final int BUTTON_H = 18;
    private static final int SCROLLER_X = 119;
    private static final int SCROLLER_H = 54;

    private int startRow;
    private boolean scrolling;

    public MetalworkingScreen(MetalworkingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 176;
        // The line under the slots says what to do, so the inventory gets no label (as in the mockup).
        inventoryLabelY = Integer.MIN_VALUE / 2;
        menu.setListener(() -> startRow = Mth.clamp(startRow, 0, maxStartRow()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        int index = buttonAt(mouseX, mouseY);
        if (index >= 0) {
            graphics.renderComponentTooltip(font, recipeTooltip(menu.recipes().get(index).value()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int scrollerY = (int) ((SCROLLER_H - 15) * scrollFraction());
        graphics.blitSprite(maxStartRow() > 0 ? SCROLLER : SCROLLER_DISABLED, leftPos + SCROLLER_X, topPos + LIST_Y + scrollerY, 12, 15);
        List<RecipeHolder<MetalworkingRecipe>> recipes = menu.recipes();
        MetalworkingInput input = menu.currentInput();
        for (int i = 0; i < visibleCount(); i++) {
            int index = startRow * COLUMNS + i;
            int x = leftPos + LIST_X + (i % COLUMNS) * BUTTON_W;
            int y = topPos + LIST_Y + (i / COLUMNS) * BUTTON_H;
            boolean hovered = mouseX >= x && mouseY >= y && mouseX < x + BUTTON_W && mouseY < y + BUTTON_H;
            ResourceLocation sprite = index == menu.selectedIndex() ? RECIPE_SELECTED : hovered ? RECIPE_HIGHLIGHTED : RECIPE;
            graphics.blitSprite(sprite, x, y - 1, BUTTON_W, BUTTON_H);
            MetalworkingRecipe recipe = recipes.get(index).value();
            graphics.renderItem(recipe.result(), x, y);
            if (!recipe.matches(input, minecraft.level)) {
                graphics.fill(x, y - 1, x + BUTTON_W, y - 1 + BUTTON_H, 200, 0x88505050);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, infoLine(), 8, 72, 0x404040, false);
    }

    /** The line under the slots: what to do next, or the cost of the chosen form and its tool. */
    private Component infoLine() {
        ItemStack material = menu.materialSlot.getItem();
        if (material.isEmpty()) {
            return Component.translatable("gui.fabcore.metalworking_bench.empty");
        }
        if (menu.recipes().isEmpty()) {
            return Component.translatable("gui.fabcore.metalworking_bench.nothing");
        }
        RecipeHolder<MetalworkingRecipe> selected = menu.selectedRecipe();
        if (selected == null) {
            return Component.translatable("gui.fabcore.metalworking_bench.choose");
        }
        MetalworkingRecipe recipe = selected.value();
        Component cost = Component.translatable("gui.fabcore.metalworking_bench.cost", recipe.count(), material.getHoverName());
        if (!recipe.hasTool(menu.toolSlot.getItem())) {
            return cost.copy().append(", ").append(Component.translatable("gui.fabcore.metalworking_bench.needs", toolName(recipe))
                    .withStyle(ChatFormatting.DARK_RED));
        }
        if (material.getCount() < recipe.count()) {
            return cost.copy().withStyle(ChatFormatting.DARK_RED);
        }
        return cost.copy().append(", ").append(toolName(recipe));
    }

    private List<Component> recipeTooltip(MetalworkingRecipe recipe) {
        List<Component> lines = new ArrayList<>();
        lines.add(recipe.result().getHoverName());
        ItemStack material = menu.materialSlot.getItem();
        lines.add(Component.translatable("gui.fabcore.metalworking_bench.cost", recipe.count(), material.getHoverName())
                .withStyle(material.getCount() >= recipe.count() ? ChatFormatting.GRAY : ChatFormatting.RED));
        lines.add(Component.translatable("gui.fabcore.metalworking_bench.tool", toolName(recipe))
                .withStyle(recipe.hasTool(menu.toolSlot.getItem()) ? ChatFormatting.GRAY : ChatFormatting.RED));
        return lines;
    }

    private static Component toolName(MetalworkingRecipe recipe) {
        ItemStack[] tools = recipe.tool().getItems();
        return tools.length > 0 ? tools[0].getHoverName() : Component.literal("?");
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        scrolling = false;
        int index = buttonAt(mouseX, mouseY);
        if (index >= 0 && menu.clickMenuButton(minecraft.player, index)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
            return true;
        }
        double x = mouseX - (leftPos + SCROLLER_X);
        double y = mouseY - (topPos + LIST_Y);
        if (x >= 0 && y >= 0 && x < 12 && y < SCROLLER_H) {
            scrolling = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (scrolling && maxStartRow() > 0) {
            float fraction = ((float) mouseY - (topPos + LIST_Y) - 7.5F) / (SCROLLER_H - 15.0F);
            startRow = Mth.clamp(Math.round(Mth.clamp(fraction, 0, 1) * maxStartRow()), 0, maxStartRow());
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxStartRow() > 0) {
            startRow = Mth.clamp(startRow - (int) Math.signum(scrollY), 0, maxStartRow());
        }
        return true;
    }

    private int buttonAt(double mouseX, double mouseY) {
        for (int i = 0; i < visibleCount(); i++) {
            double x = mouseX - (leftPos + LIST_X + (i % COLUMNS) * BUTTON_W);
            double y = mouseY - (topPos + LIST_Y + (i / COLUMNS) * BUTTON_H);
            if (x >= 0 && y >= 0 && x < BUTTON_W && y < BUTTON_H) {
                return startRow * COLUMNS + i;
            }
        }
        return -1;
    }

    private int visibleCount() {
        return Math.max(0, Math.min(COLUMNS * ROWS, menu.recipes().size() - startRow * COLUMNS));
    }

    private int maxStartRow() {
        return Math.max(0, (menu.recipes().size() + COLUMNS - 1) / COLUMNS - ROWS);
    }

    private float scrollFraction() {
        return maxStartRow() > 0 ? (float) startRow / maxStartRow() : 0;
    }
}
