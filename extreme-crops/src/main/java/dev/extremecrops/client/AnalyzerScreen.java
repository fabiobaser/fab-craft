package dev.extremecrops.client;

import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.Settings;
import dev.extremecrops.analyzer.AnalyzerMenu;
import dev.extremecrops.breeding.Breeding;
import dev.extremecrops.breeding.Forecast;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.crop.SeedItem;
import dev.extremecrops.soil.SoilValues;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * Shows what the child of two seeds can be: its crop, and a table of the genes with the alleles of both parents, the
 * values of the child and the chance that it is better than both of them.
 */
public class AnalyzerScreen extends AbstractContainerScreen<AnalyzerMenu> {
    private static final ResourceLocation BACKGROUND = ExtremeCrops.id("textures/gui/crop_analyzer.png");

    private static final int LEFT = 9;
    private static final int RIGHT = AnalyzerMenu.WIDTH - 9;
    private static final int CENTER = AnalyzerMenu.WIDTH / 2;

    private static final int FERTILIZER_LEFT = 131;
    private static final int FERTILIZER_TOP = 4;
    private static final int FERTILIZER_WIDTH = 109;
    private static final int FERTILIZER_HEIGHT = 13;
    private static final int FERTILIZER_TOOLTIP_WIDTH = 190;

    private static final int PLUS_LEFT = 33;
    private static final int PLUS_TOP = 28;
    private static final int CROPS_LEFT = 104;
    private static final int CROPS_TOP = 21;
    private static final int CROP_WIDTH = 40;
    private static final int TIME_TOP = 44;
    private static final int COPY_LEFT = 140;
    private static final int COPY_TOP = 26;

    private static final int HEADER_TOP = 54;
    private static final int GENES_TOP = 64;
    private static final int GENE_HEIGHT = 11;
    private static final int PARENTS_LEFT = 62;
    private static final int PARENT_WIDTH = 38;
    private static final int CHILD_LEFT = PARENTS_LEFT + AnalyzerMenu.PARENTS * PARENT_WIDTH;
    private static final int CHILD_WIDTH = 66;

    private static final int HINT_TOP = 60;
    private static final int HINT_HEIGHT = 64;
    private static final int HINT_LINE_HEIGHT = 13;

    /** Less likely values are too small for the bar. The tooltip has them. */
    private static final double MIN_CHANCE_IN_BAR = 0.004;

    private static final int CASE_TEXT = 0xFF3A170C;
    private static final int LINE = 0xFF2F5A48;
    private static final int HINT_SHADOW = 0xFF0A1511;
    private static final int HINT_FILL = 0xFF1A3329;
    private static final int SECOND_ROW = 0x1A8FF09A;
    private static final int HOVERED_ROW = 0x408FF09A;
    private static final int PALE = 0x801D382D;

    private boolean fertilized;
    /** What the selected plants say. The player can choose something else until this changes. */
    private boolean plantsFertilized;
    /** Whether an infested plant is a parent. There is no button for it yet. */
    private boolean infested;

    private FertilizerButton fertilizerButton;
    private List<Breeding.Plant> parents = List.of();
    private List<Map.Entry<Holder.Reference<Crop>, Double>> crops = List.of();
    private List<GeneRow> genes = List.of();
    private double averageSeconds;
    private boolean rendersOwnTooltip;

    public AnalyzerScreen(AnalyzerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = AnalyzerMenu.WIDTH;
        imageHeight = AnalyzerMenu.HEIGHT;
        titleLabelX = LEFT;
        titleLabelY = 7;
        inventoryLabelX = AnalyzerMenu.INVENTORY_LEFT - 1;
        inventoryLabelY = AnalyzerMenu.INVENTORY_TOP - 10;
    }

    @Override
    protected void init() {
        super.init();
        fertilizerButton = addRenderableWidget(new FertilizerButton(
                leftPos + FERTILIZER_LEFT,
                topPos + FERTILIZER_TOP,
                FERTILIZER_WIDTH,
                FERTILIZER_HEIGHT,
                fertilized,
                value -> {
                    fertilized = value;
                    calculate();
                }));
        update();
        calculate();
    }

    @Override
    protected void containerTick() {
        if (!menu.parents().equals(parents)
                || menu.fertilized() != plantsFertilized
                || menu.infested() != infested) {
            update();
            calculate();
        }
    }

    private void update() {
        parents = menu.parents();
        infested = menu.infested();
        if (menu.fertilized() != plantsFertilized) {
            plantsFertilized = menu.fertilized();
            fertilized = plantsFertilized;
            fertilizerButton.setOn(fertilized);
        }
    }

    private void calculate() {
        if (parents.isEmpty()) {
            crops = List.of();
            genes = List.of();
            return;
        }
        Forecast forecast = Forecast.of(minecraft.level.registryAccess(), parents, fertilized, infested);
        crops = forecast.crops().mostLikelyFirst();
        averageSeconds = forecast.averageSeconds();
        genes = GeneRow.all(parents, forecast);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (menu.getCarried().isEmpty()) {
            rendersOwnTooltip = true;
            renderOwnTooltip(graphics, mouseX, mouseY);
            rendersOwnTooltip = false;
        }
    }

    private void renderOwnTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (fertilizerButton.isHovered()) {
            float cost = Settings.get(minecraft.level.registryAccess()).breeding().fertilizerCost();
            Component text = Component.translatable(
                    "screen.extremecrops.analyzer.fertilizer.tooltip", AnalyzerText.percent(cost / SoilValues.MAX));
            graphics.renderTooltip(font, font.split(text, FERTILIZER_TOOLTIP_WIDTH), mouseX, mouseY);
        }
        for (int i = 0; i < AnalyzerMenu.PARENTS; i++) {
            Slot slot = menu.getSlot(i);
            if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
                selectedSeed(i).ifPresent(seed -> {
                    List<Component> tooltip = new ArrayList<>(getTooltipFromItem(minecraft, seed));
                    tooltip.add(Component.translatable("screen.extremecrops.analyzer.selected")
                            .withColor(AnalyzerText.NORMAL));
                    graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
                });
            }
        }
        for (int i = 0; i < genes.size(); i++) {
            if (isOverGene(i, mouseX, mouseY)) {
                graphics.renderComponentTooltip(font, geneTooltip(genes.get(i), mouseX), mouseX, mouseY);
            }
        }
        for (int i = 0; i < crops.size(); i++) {
            if (isHovering(cropLeft(i), CROPS_TOP, 16, 16, mouseX, mouseY)) {
                graphics.renderTooltip(font, Crop.displayName(crops.get(i).getKey().key()), mouseX, mouseY);
            }
        }
    }

    /** The alleles of a parent in its column, and those of the child everywhere else. */
    private List<Component> geneTooltip(GeneRow gene, int mouseX) {
        int column = Math.floorDiv(mouseX - leftPos - PARENTS_LEFT, PARENT_WIDTH);
        return column >= 0 && column < gene.parents().size()
                ? gene.parents().get(column).tooltip()
                : gene.childTooltip();
    }

    /** The tooltips of this screen have the colors of the analyzer. Those of items in the inventory do not change. */
    static void colorTooltip(RenderTooltipEvent.Color event) {
        if (Minecraft.getInstance().screen instanceof AnalyzerScreen screen && screen.rendersOwnTooltip) {
            event.setBackground(AnalyzerText.TOOLTIP_BACKGROUND);
            event.setBorderStart(AnalyzerText.DIM);
            event.setBorderEnd(AnalyzerText.DIM);
        }
    }

    private Optional<ItemStack> selectedSeed(int slot) {
        return menu.selectedPlant(slot)
                .map(plant -> plant.crop().value().seedWith(plant.crop().key(), plant.genome()));
    }

    private boolean isOverGene(int index, int mouseX, int mouseY) {
        // One pixel less on each side, because isHovering adds it.
        return isHovering(
                LEFT, GENES_TOP + index * GENE_HEIGHT + 1, RIGHT - LEFT, GENE_HEIGHT - 2, mouseX, mouseY);
    }

    /** More crops than fit move closer together. */
    private int cropLeft(int index) {
        return CROPS_LEFT + index * Math.min(CROP_WIDTH, (RIGHT - CROPS_LEFT) / crops.size());
    }

    private static int parentLeft(int index) {
        return PARENTS_LEFT + index * PARENT_WIDTH;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        // Selected plants look pale, because their seeds are not really in the slots.
        for (int i = 0; i < AnalyzerMenu.PARENTS; i++) {
            int left = leftPos + menu.getSlot(i).x;
            int top = topPos + menu.getSlot(i).y;
            selectedSeed(i).ifPresent(seed -> {
                graphics.renderFakeItem(seed, left, top);
                graphics.fill(RenderType.guiGhostRecipeOverlay(), left, top, left + 16, top + 16, PALE);
            });
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        draw(graphics, title, titleLabelX, titleLabelY, CASE_TEXT);
        draw(graphics, playerInventoryTitle, inventoryLabelX, inventoryLabelY, CASE_TEXT);
        draw(graphics, Component.literal("+"), PLUS_LEFT, PLUS_TOP, AnalyzerText.DIM);
        if (parents.isEmpty()) {
            renderHint(graphics);
            return;
        }
        renderCrops(graphics);
        renderHeader(graphics);
        for (int i = 0; i < genes.size(); i++) {
            int top = GENES_TOP + i * GENE_HEIGHT;
            if (isOverGene(i, mouseX, mouseY)) {
                graphics.fill(LEFT, top, RIGHT, top + GENE_HEIGHT, HOVERED_ROW);
            } else if (i % 2 == 1) {
                graphics.fill(LEFT, top, RIGHT, top + GENE_HEIGHT, SECOND_ROW);
            }
            renderGene(graphics, genes.get(i), top);
        }
    }

    private void renderHint(GuiGraphics graphics) {
        int bottom = HINT_TOP + HINT_HEIGHT;
        graphics.fill(LEFT, HINT_TOP, RIGHT, bottom, HINT_SHADOW);
        graphics.fill(LEFT + 1, HINT_TOP + 1, RIGHT, bottom, LINE);
        graphics.fill(LEFT + 1, HINT_TOP + 1, RIGHT - 1, bottom - 1, HINT_FILL);
        int top = HINT_TOP + (HINT_HEIGHT - 2 * HINT_LINE_HEIGHT - font.lineHeight) / 2 + 1;
        drawCentered(graphics, label("hint.plants"), CENTER, top, AnalyzerText.NORMAL);
        drawCentered(graphics, label("hint.or"), CENTER, top + HINT_LINE_HEIGHT, AnalyzerText.DIM);
        drawCentered(graphics, label("hint.seeds"), CENTER, top + 2 * HINT_LINE_HEIGHT, AnalyzerText.NORMAL);
    }

    private void renderCrops(GuiGraphics graphics) {
        for (int i = 0; i < crops.size(); i++) {
            graphics.renderItem(SeedItem.of(crops.get(i).getKey().key()), cropLeft(i), CROPS_TOP);
            Component chance = Component.literal(AnalyzerText.percent(crops.get(i).getValue()));
            drawCentered(graphics, chance, cropLeft(i) + 8, CROPS_TOP + 18, AnalyzerText.NORMAL);
        }
        if (parents.size() == 1) {
            draw(graphics, label("copy"), COPY_LEFT, COPY_TOP, AnalyzerText.DIM);
        } else {
            draw(graphics, label("time", Math.round(averageSeconds)), LEFT, TIME_TOP, AnalyzerText.DIM);
        }
    }

    private void renderHeader(GuiGraphics graphics) {
        draw(graphics, label("header.gene"), LEFT, HEADER_TOP, AnalyzerText.DIM);
        for (int i = 0; i < parents.size(); i++) {
            Component name = Crop.displayName(parents.get(i).crop().key());
            draw(graphics, fitting(name, PARENT_WIDTH - 2), parentLeft(i), HEADER_TOP, AnalyzerText.DIM);
        }
        draw(graphics, label("header.child"), CHILD_LEFT, HEADER_TOP, AnalyzerText.DIM);
        drawRight(graphics, label("header.better"), HEADER_TOP, AnalyzerText.DIM);
        graphics.fill(LEFT, GENES_TOP - 1, RIGHT, GENES_TOP, LINE);
    }

    private void renderGene(GuiGraphics graphics, GeneRow gene, int top) {
        int textTop = top + 2;
        draw(graphics, gene.name(), LEFT, textTop, AnalyzerText.NORMAL);
        for (int i = 0; i < gene.parents().size(); i++) {
            draw(graphics, gene.parents().get(i).alleles(), parentLeft(i), textTop, AnalyzerText.DIM);
        }
        renderBar(graphics, gene.child(), top + 1);
        if (gene.better().isPresent()) {
            Component better = Component.literal(AnalyzerText.percent(gene.better().getAsDouble()));
            drawRight(graphics, better, textTop, AnalyzerText.BRIGHT);
        } else {
            drawRight(graphics, Component.literal("-"), textTop, AnalyzerText.DIM);
        }
    }

    /** Each value of the child is as wide as it is likely. */
    private void renderBar(GuiGraphics graphics, List<GeneRow.Value> values, int top) {
        List<GeneRow.Value> shown =
                values.stream().filter(value -> value.chance() >= MIN_CHANCE_IN_BAR).toList();
        double sum = shown.stream().mapToDouble(GeneRow.Value::chance).sum();
        // Each value has at least one pixel, with one between two of them. The chances share the rest.
        int rest = CHILD_WIDTH - 2 * shown.size() + 1;
        double before = 0;
        for (int i = 0; i < shown.size(); i++) {
            GeneRow.Value value = shown.get(i);
            int left = CHILD_LEFT + 2 * i + (int) Math.round(before / sum * rest);
            before += value.chance();
            int right = CHILD_LEFT + 2 * i + 1 + (int) Math.round(before / sum * rest);
            graphics.fill(left, top, right, top + GENE_HEIGHT - 2, value.color());
            Component name = fitting(value.name(), right - left - 1);
            int nameLeft = left + (right - left - font.width(name) + 1) / 2;
            draw(graphics, name, nameLeft, top + 1, AnalyzerText.ON_BAR);
        }
    }

    private static Component label(String id, Object... arguments) {
        return Component.translatable("screen.extremecrops.analyzer." + id, arguments);
    }

    private void draw(GuiGraphics graphics, Component text, int left, int top, int color) {
        graphics.drawString(font, text, left, top, color, false);
    }

    private void drawCentered(GuiGraphics graphics, Component text, int center, int top, int color) {
        draw(graphics, text, center - font.width(text) / 2, top, color);
    }

    private void drawRight(GuiGraphics graphics, Component text, int top, int color) {
        draw(graphics, text, RIGHT - font.width(text), top, color);
    }

    /**
     * As many words of the text as fit, for example "Wheat" of "Wheat Seeds". If not even the first one fits, its start
     * with a dot, or nothing if that would be a single letter.
     */
    private Component fitting(Component text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        String words = text.getString();
        for (int end = words.lastIndexOf(' '); end > 0; end = words.lastIndexOf(' ')) {
            words = words.substring(0, end);
            if (font.width(words) <= width) {
                return Component.literal(words);
            }
        }
        String start = font.plainSubstrByWidth(words, width - font.width("."));
        return start.length() < 2 ? Component.empty() : Component.literal(start + ".");
    }
}
