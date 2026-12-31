package dev.fabmods.core.metalworking.client;

import dev.fabmods.core.gui.FabGui;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The screen of the Metalworking Bench (mockup: docs/design/machine-ui). */
public class MetalworkingScreen extends AbstractContainerScreen<MetalworkingMenu> {
    private static final int ORANGE = 0xFFEE8526;
    private static final int LIST_X = 51;
    private static final int LIST_Y = 32;
    private static final int COLUMNS = 5;
    private static final int ROWS = 3;
    private static final int BUTTON = 18;
    private static final int SCROLLER_X = 143;
    private static final int SCROLLER_Y = 30;
    private static final int SCROLLER_H = 56;
    private static final int INFO_Y = 91;

    private int startRow;
    private boolean scrolling;

    public MetalworkingScreen(MetalworkingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = MetalworkingMenu.WIDTH;
        imageHeight = MetalworkingMenu.HEIGHT;
        titleLabelX = 9;
        titleLabelY = 9;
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
        FabGui.frame(graphics, leftPos, topPos, imageWidth, imageHeight);
        FabGui.lights(graphics, leftPos, topPos, imageWidth, imageHeight, FabGui.Light.WORKING);
        FabGui.header(graphics, leftPos, topPos, imageWidth);
        FabGui.divider(graphics, leftPos, topPos + 110, imageWidth);
        boolean ready = menu.resultSlot.hasItem();
        for (Slot slot : menu.slots) {
            if (slot == menu.resultSlot) {
                FabGui.well(graphics, leftPos + slot.x - 4, topPos + slot.y - 4, 24, 24);
                graphics.fill(leftPos + slot.x - 4, topPos + slot.y + 19, leftPos + slot.x + 20, topPos + slot.y + 20, ORANGE);
            } else if (slot == menu.materialSlot || slot == menu.toolSlot) {
                FabGui.slot(graphics, leftPos + slot.x - 1, topPos + slot.y - 1, slot == menu.materialSlot ? ORANGE : FabGui.DIM);
                FabGui.pipe(graphics, leftPos + slot.x + 19, topPos + slot.y + 6, 14, FabGui.ACTIVE, slot.hasItem());
            } else {
                FabGui.slot(graphics, leftPos + slot.x - 1, topPos + slot.y - 1);
            }
        }
        FabGui.pipe(graphics, leftPos + 152, topPos + menu.resultSlot.y + 6, 16, FabGui.ACTIVE, ready);
        FabGui.well(graphics, leftPos + LIST_X - 2, topPos + SCROLLER_Y, 93, SCROLLER_H);
        FabGui.scrollBar(graphics, leftPos + SCROLLER_X, topPos + SCROLLER_Y, SCROLLER_H, rows(), ROWS, startRow);
        FabGui.well(graphics, leftPos + 10, topPos + INFO_Y, imageWidth - 20, 15);
        if (menu.selectedRecipe() != null) {
            FabGui.lamp(graphics, leftPos + 16, topPos + INFO_Y + 5, ready);
        }

        List<RecipeHolder<MetalworkingRecipe>> recipes = menu.recipes();
        MetalworkingInput input = menu.currentInput();
        for (int i = 0; i < visibleCount(); i++) {
            int index = startRow * COLUMNS + i;
            int x = leftPos + LIST_X + (i % COLUMNS) * BUTTON;
            int y = topPos + LIST_Y + (i / COLUMNS) * BUTTON;
            MetalworkingRecipe recipe = recipes.get(index).value();
            FabGui.button(graphics, x, y, BUTTON, BUTTON, index == buttonAt(mouseX, mouseY), index == menu.selectedIndex());
            graphics.renderItem(recipe.result(), x + 1, y + 1);
            if (!recipe.matches(input, minecraft.level)) {
                graphics.fill(x + 1, y + 1, x + BUTTON - 1, y + BUTTON - 1, 200, 0xA0202024);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, FabGui.TEXT, true);
        renderInfo(graphics);
    }

    /** The line under the slots: what to do next, or the cost of the chosen form on the left and its tool on the right. */
    private void renderInfo(GuiGraphics graphics) {
        ItemStack material = menu.materialSlot.getItem();
        RecipeHolder<MetalworkingRecipe> selected = menu.selectedRecipe();
        int top = INFO_Y + 4;
        if (material.isEmpty() || selected == null) {
            String text = material.isEmpty() ? "empty" : menu.recipes().isEmpty() ? "nothing" : "choose";
            graphics.drawString(font, Component.translatable("gui.fabcore.metalworking_bench." + text), 16, top,
                    FabGui.DIM, false);
            return;
        }
        MetalworkingRecipe recipe = selected.value();
        boolean hasTool = recipe.hasTool(menu.toolSlot.getItem());
        Component tool = Component.translatable("gui.fabcore.metalworking_bench." + (hasTool ? "tool" : "needs"), toolName(recipe));
        int toolLeft = imageWidth - 15 - font.width(tool);
        graphics.drawString(font, tool, toolLeft, top, hasTool ? FabGui.DIM : FabGui.BAD, false);
        Component cost = Component.translatable("gui.fabcore.metalworking_bench.cost", recipe.count(), material.getHoverName());
        graphics.drawString(font, FabGui.fitting(cost, toolLeft - 28), 24, top,
                material.getCount() >= recipe.count() ? FabGui.TEXT : FabGui.BAD, false);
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
        double y = mouseY - (topPos + SCROLLER_Y);
        if (x >= 0 && y >= 0 && x < 7 && y < SCROLLER_H) {
            scrolling = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (scrolling && maxStartRow() > 0) {
            float fraction = ((float) mouseY - (topPos + SCROLLER_Y)) / SCROLLER_H;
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
            double x = mouseX - (leftPos + LIST_X + (i % COLUMNS) * BUTTON);
            double y = mouseY - (topPos + LIST_Y + (i / COLUMNS) * BUTTON);
            if (x >= 0 && y >= 0 && x < BUTTON && y < BUTTON) {
                return startRow * COLUMNS + i;
            }
        }
        return -1;
    }

    private int visibleCount() {
        return Math.max(0, Math.min(COLUMNS * ROWS, menu.recipes().size() - startRow * COLUMNS));
    }

    private int rows() {
        return (menu.recipes().size() + COLUMNS - 1) / COLUMNS;
    }

    private int maxStartRow() {
        return Math.max(0, rows() - ROWS);
    }
}
