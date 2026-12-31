package dev.fabmods.crops.client;

import dev.fabmods.core.gui.FabGui;
import dev.fabmods.core.gui.FabSwitch;
import dev.fabmods.core.gui.FabTab;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.analyzer.AnalyzerMenu;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.breeding.Forecast;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.SeedItem;
import dev.fabmods.crops.soil.SoilValues;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * Shows what the child of two seeds can be, on two tabs: a table of the genes with the alleles of both parents, the
 * values of the child and the chance that it is better than both of them; and a list of the crops it can be. The soil
 * comes from crossed sticks between the two selected plants.
 */
public class AnalyzerScreen extends AbstractContainerScreen<AnalyzerMenu> {
    private static final int LEFT = 15;
    private static final int RIGHT = AnalyzerMenu.WIDTH - 15;
    private static final int CENTER = AnalyzerMenu.WIDTH / 2;

    private static final int SWITCH_LEFT = AnalyzerMenu.WIDTH - 43;
    private static final int SWITCH_TOP = 6;
    private static final int FERTILIZER_TOOLTIP_WIDTH = 190;

    private static final int PLUS_LEFT = 32;
    private static final int PLUS_TOP = 34;
    private static final int SOIL_LEFT = 90;
    private static final int SOIL_TOP = 28;
    private static final int SOIL_LINE_HEIGHT = 10;
    private static final int SOIL_TOOLTIP_WIDTH = 190;
    private static final int COPY_TOP = 33;

    private static final int TABLE_LEFT = 10;
    private static final int TABLE_TOP = 52;
    private static final int TABLE_HEIGHT = 84;

    private static final int ROWS = 6;
    private static final int ICON_SIZE = 8;
    private static final int NAME_LEFT = LEFT + ICON_SIZE + 2;
    private static final int NEEDS_LEFT = 82;
    private static final int BAR_RIGHT = RIGHT - 32;
    private static final int SCROLL_BAR_LEFT = AnalyzerMenu.WIDTH - TABLE_LEFT - 3;
    private static final int NEW_CROP = 0xFF62C45C;
    private static final int PARENT_CROP = 0xFF9FB3A8;
    private static final int OTHER_SOIL = 0xFFC9B458;

    private static final int HEADER_TOP = 56;
    private static final int GENES_TOP = 67;
    private static final int GENE_HEIGHT = 11;
    private static final int PARENTS_LEFT = 74;
    private static final int PARENT_WIDTH = 35;
    private static final int CHILD_LEFT = PARENTS_LEFT + AnalyzerMenu.PARENTS * PARENT_WIDTH;
    private static final int CHILD_WIDTH = 54;

    private static final int HINT_TOP = TABLE_TOP;
    private static final int HINT_HEIGHT = TABLE_HEIGHT;
    private static final int HINT_LINE_HEIGHT = 13;

    /** Less likely values are too small for the bar. The tooltip has them. */
    private static final double MIN_CHANCE_IN_BAR = 0.004;

    private static final int PALE = 0x80141418;

    private boolean fertilized;
    /** What the selected plants say. The player can choose something else until this changes. */
    private boolean plantsFertilized;
    /** Whether an infested plant is a parent. There is no button for it yet. */
    private boolean infested;

    private FabSwitch fertilizerSwitch;
    private List<Breeding.Plant> parents = List.of();
    private List<Map.Entry<Holder.Reference<Crop>, Double>> crops = List.of();
    private Optional<BlockState> soil = Optional.empty();
    /** The lines of the crops tab: the crops with their chances, then those that need another soil. */
    private List<CropLine> cropLines = List.of();
    private int scroll;
    private boolean cropsTab;
    private List<GeneRow> genes = List.of();
    private double averageSeconds;
    private boolean rendersOwnTooltip;

    public AnalyzerScreen(AnalyzerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = AnalyzerMenu.WIDTH;
        imageHeight = AnalyzerMenu.HEIGHT;
        titleLabelX = 9;
        titleLabelY = 9;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new FabTab(leftPos, topPos, 0, label("tab.genes"), () -> !cropsTab, () -> cropsTab = false));
        addRenderableWidget(new FabTab(leftPos, topPos, 1, label("tab.crops"), () -> cropsTab, () -> cropsTab = true));
        fertilizerSwitch = addRenderableWidget(new FabSwitch(
                leftPos + SWITCH_LEFT,
                topPos + SWITCH_TOP,
                label("fertilizer"),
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
                || menu.infested() != infested
                || !menu.soil().equals(soil)) {
            update();
            calculate();
        }
    }

    private void update() {
        parents = menu.parents();
        infested = menu.infested();
        soil = menu.soil();
        if (menu.fertilized() != plantsFertilized) {
            plantsFertilized = menu.fertilized();
            fertilized = plantsFertilized;
            fertilizerSwitch.setOn(fertilized);
        }
    }

    private void calculate() {
        if (parents.isEmpty()) {
            crops = List.of();
            cropLines = List.of();
            genes = List.of();
            return;
        }
        Forecast forecast = Forecast.of(minecraft.level.registryAccess(), parents, fertilized, infested, soil);
        crops = forecast.crops().mostLikelyFirst();
        averageSeconds = forecast.averageSeconds();
        genes = GeneRow.all(parents, forecast);
        cropLines = cropLines(forecast);
        scroll = Math.min(scroll, maxScroll());
    }

    /** A crop with its chance, or a line of text. */
    private record CropLine(Optional<Holder.Reference<Crop>> crop, double chance, Component text, int color) {
        static CropLine of(Map.Entry<Holder.Reference<Crop>, Double> entry) {
            return new CropLine(Optional.of(entry.getKey()), entry.getValue(), Component.empty(), 0);
        }

        static CropLine text(Component text, int color) {
            return new CropLine(Optional.empty(), 0, text, color);
        }
    }

    private List<CropLine> cropLines(Forecast forecast) {
        List<CropLine> lines = new ArrayList<>(crops.stream().map(CropLine::of).toList());
        if (forecast.otherSoil().isEmpty()) {
            return lines;
        }
        lines.add(CropLine.text(label("other_soil"), AnalyzerText.DIM));
        Map<String, List<Holder.Reference<Crop>>> bySoil = forecast.otherSoil().stream()
                .collect(Collectors.groupingBy(
                        crop -> soilName(crop.value()).getString(), LinkedHashMap::new, Collectors.toList()));
        bySoil.forEach((soilName, cropsOfSoil) -> {
            lines.add(CropLine.text(Component.literal(soilName + ":"), AnalyzerText.NORMAL));
            String names = cropsOfSoil.stream()
                    .map(crop -> shortName(crop.key()))
                    .collect(Collectors.joining(", "));
            font.getSplitter().splitLines(names, RIGHT - LEFT - 4, Style.EMPTY).forEach(
                    line -> lines.add(CropLine.text(Component.literal(line.getString()), OTHER_SOIL)));
        });
        return lines;
    }

    /** The name of the first block of the soil of a crop, for example "Prudentium Farmland". */
    private static Component soilName(Crop crop) {
        return crop.soil().stream()
                .findFirst()
                .map(block -> (Component) block.value().getName())
                .orElse(Component.literal("?"));
    }

    /** "Air" instead of "Air Seeds". */
    private static String shortName(ResourceKey<Crop> crop) {
        String name = Crop.displayName(crop).getString();
        return name.endsWith(" Seeds") ? name.substring(0, name.length() - " Seeds".length()) : name;
    }

    private int maxScroll() {
        return Math.max(0, cropLines.size() - ROWS);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (cropsTab && isHovering(LEFT, GENES_TOP, RIGHT - LEFT, ROWS * GENE_HEIGHT, mouseX, mouseY)) {
            scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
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
        if (fertilizerSwitch.isHovered()) {
            float cost = Settings.get(minecraft.level.registryAccess()).breeding().fertilizerCost();
            Component text = Component.translatable(
                    "screen.fabcrops.analyzer.fertilizer.tooltip", AnalyzerText.percent(cost / SoilValues.MAX));
            graphics.renderTooltip(font, font.split(text, FERTILIZER_TOOLTIP_WIDTH), mouseX, mouseY);
        }
        for (int i = 0; i < AnalyzerMenu.PARENTS; i++) {
            Slot slot = menu.getSlot(i);
            if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
                selectedSeed(i).ifPresent(seed -> {
                    List<Component> tooltip = new ArrayList<>(getTooltipFromItem(minecraft, seed));
                    tooltip.add(Component.translatable("screen.fabcrops.analyzer.selected")
                            .withColor(AnalyzerText.NORMAL));
                    graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
                });
            }
        }
        if (parents.size() == AnalyzerMenu.PARENTS
                && isHovering(SOIL_LEFT, SOIL_TOP, AnalyzerMenu.WIDTH - TABLE_LEFT - SOIL_LEFT, 2 * SOIL_LINE_HEIGHT, mouseX, mouseY)) {
            graphics.renderTooltip(
                    font, font.split(label("soil.tooltip"), SOIL_TOOLTIP_WIDTH), mouseX, mouseY);
        }
        if (cropsTab) {
            for (int row = 0; row < ROWS && scroll + row < cropLines.size(); row++) {
                CropLine line = cropLines.get(scroll + row);
                if (line.crop().isPresent() && isOverGene(row, mouseX, mouseY)) {
                    Crop crop = line.crop().get().value();
                    graphics.renderComponentTooltip(
                            font,
                            List.of(
                                    Crop.displayName(line.crop().get().key()),
                                    label("needs", soilName(crop)).withColor(AnalyzerText.NORMAL)),
                            mouseX,
                            mouseY);
                }
            }
            return;
        }
        for (int i = 0; i < genes.size(); i++) {
            if (isOverGene(i, mouseX, mouseY)) {
                graphics.renderComponentTooltip(font, geneTooltip(genes.get(i), mouseX), mouseX, mouseY);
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

    private static int parentLeft(int index) {
        return PARENTS_LEFT + index * PARENT_WIDTH;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        FabGui.frame(graphics, leftPos, topPos, imageWidth, imageHeight);
        FabGui.lights(graphics, leftPos, topPos, imageWidth, imageHeight, FabGui.Light.ENERGY);
        FabGui.header(graphics, leftPos, topPos, imageWidth);
        FabGui.well(graphics, leftPos + TABLE_LEFT, topPos + TABLE_TOP, imageWidth - 2 * TABLE_LEFT, TABLE_HEIGHT);
        FabGui.divider(graphics, leftPos, topPos + AnalyzerMenu.INVENTORY_TOP - 8, imageWidth);
        for (Slot slot : menu.slots) {
            if (slot.index < AnalyzerMenu.PARENTS) {
                FabGui.slot(graphics, leftPos + slot.x - 1, topPos + slot.y - 1, AnalyzerText.GREEN);
            } else {
                FabGui.slot(graphics, leftPos + slot.x - 1, topPos + slot.y - 1);
            }
        }
        FabGui.pipe(graphics, leftPos + 64, topPos + AnalyzerMenu.PARENTS_TOP + 6, 20, FabGui.GOOD, !parents.isEmpty());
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
        graphics.drawString(font, title, titleLabelX, titleLabelY, AnalyzerText.BRIGHT, true);
        Component fertilizer = label("fertilizer");
        draw(graphics, fertilizer, SWITCH_LEFT - 5 - font.width(fertilizer), titleLabelY, fertilized ? FabGui.GOOD : AnalyzerText.DIM);
        draw(graphics, Component.literal("+"), PLUS_LEFT, PLUS_TOP, AnalyzerText.DIM);
        if (parents.isEmpty()) {
            renderHint(graphics);
            return;
        }
        renderTop(graphics);
        if (cropsTab) {
            renderCropList(graphics, mouseX, mouseY);
            return;
        }
        renderHeader(graphics);
        for (int i = 0; i < genes.size(); i++) {
            int top = GENES_TOP + i * GENE_HEIGHT;
            if (isOverGene(i, mouseX, mouseY)) {
                graphics.fill(LEFT, top, RIGHT, top + GENE_HEIGHT, FabGui.HOVERED_ROW);
            } else if (i % 2 == 1) {
                graphics.fill(LEFT, top, RIGHT, top + GENE_HEIGHT, FabGui.SECOND_ROW);
            }
            renderGene(graphics, genes.get(i), top);
        }
    }

    private void renderHint(GuiGraphics graphics) {
        int top = HINT_TOP + (HINT_HEIGHT - 2 * HINT_LINE_HEIGHT - font.lineHeight) / 2 + 1;
        drawCentered(graphics, label("hint.plants"), CENTER, top, AnalyzerText.NORMAL);
        drawCentered(graphics, label("hint.or"), CENTER, top + HINT_LINE_HEIGHT, AnalyzerText.DIM);
        drawCentered(graphics, label("hint.seeds"), CENTER, top + 2 * HINT_LINE_HEIGHT, AnalyzerText.NORMAL);
    }

    /** The soil and the average time, or that one parent gives an exact copy. */
    private void renderTop(GuiGraphics graphics) {
        if (parents.size() == 1) {
            draw(graphics, label("copy"), SOIL_LEFT, COPY_TOP, AnalyzerText.DIM);
            return;
        }
        Component time = label("time", Math.round(averageSeconds));
        int timeLeft = AnalyzerMenu.WIDTH - TABLE_LEFT - font.width(time);
        draw(graphics, time, timeLeft, SOIL_TOP, FabGui.GOOD);
        int width = AnalyzerMenu.WIDTH - TABLE_LEFT - SOIL_LEFT;
        int soilWidth = timeLeft - SOIL_LEFT - 4;
        Component soilName = soil.map(state -> (Component) state.getBlock().getName()).orElse(label("soil.unknown"));
        Component soilText = label("soil", soilName);
        // A long name goes without "Soil:".
        draw(graphics, fitting(font.width(soilText) <= soilWidth ? soilText : soilName, soilWidth), SOIL_LEFT, SOIL_TOP, AnalyzerText.BRIGHT);
        Component hint = label(soil.isPresent() ? "soil.known" : "soil.hint");
        draw(graphics, fitting(hint, width), SOIL_LEFT, SOIL_TOP + SOIL_LINE_HEIGHT, AnalyzerText.DIM);
    }

    private void renderCropList(GuiGraphics graphics, int mouseX, int mouseY) {
        boolean needs = soil.isEmpty() && parents.size() == AnalyzerMenu.PARENTS;
        int barLeft = needs ? 160 : 112;
        draw(graphics, label("header.crop"), LEFT, HEADER_TOP, AnalyzerText.DIM);
        if (needs) {
            draw(graphics, label("header.needs"), NEEDS_LEFT, HEADER_TOP, AnalyzerText.DIM);
        }
        draw(graphics, label("header.chance"), barLeft, HEADER_TOP, AnalyzerText.DIM);
        graphics.fill(LEFT, GENES_TOP - 1, RIGHT, GENES_TOP, FabGui.RULE);
        for (int row = 0; row < ROWS && scroll + row < cropLines.size(); row++) {
            CropLine line = cropLines.get(scroll + row);
            int top = GENES_TOP + row * GENE_HEIGHT;
            int textTop = top + 2;
            if (line.crop().isEmpty()) {
                draw(graphics, fitting(line.text(), RIGHT - LEFT), LEFT, textTop, line.color());
                continue;
            }
            if (isOverGene(row, mouseX, mouseY)) {
                graphics.fill(LEFT, top, RIGHT, top + GENE_HEIGHT, FabGui.HOVERED_ROW);
            } else if (row % 2 == 1) {
                graphics.fill(LEFT, top, RIGHT, top + GENE_HEIGHT, FabGui.SECOND_ROW);
            }
            Holder.Reference<Crop> crop = line.crop().get();
            graphics.pose().pushPose();
            graphics.pose().translate(LEFT, top + 1.5F, 0);
            graphics.pose().scale(0.5F, 0.5F, 1);
            graphics.renderItem(SeedItem.of(crop.key()), 0, 0);
            graphics.pose().popPose();
            int nameRight = needs ? NEEDS_LEFT : barLeft;
            draw(graphics, fitting(Component.literal(shortName(crop.key())), nameRight - NAME_LEFT - 2), NAME_LEFT, textTop,
                    AnalyzerText.BRIGHT);
            if (needs) {
                draw(graphics, fitting(soilName(crop.value()), barLeft - NEEDS_LEFT - 2), NEEDS_LEFT, textTop,
                        AnalyzerText.NORMAL);
            }
            graphics.fill(barLeft, top + 2, BAR_RIGHT, top + GENE_HEIGHT - 2, FabGui.HOVERED_ROW);
            int barWidth = Math.max(1, (int) Math.round(line.chance() * (BAR_RIGHT - barLeft)));
            boolean parentCrop = parents.stream().anyMatch(parent -> parent.crop().is(crop.key()));
            graphics.fill(barLeft, top + 2, barLeft + barWidth, top + GENE_HEIGHT - 2,
                    parentCrop ? PARENT_CROP : NEW_CROP);
            drawRight(graphics, Component.literal(AnalyzerText.percent(line.chance())), textTop, AnalyzerText.BRIGHT);
        }
        if (cropLines.size() > ROWS) {
            int trackTop = GENES_TOP;
            int trackHeight = ROWS * GENE_HEIGHT;
            int thumbHeight = Math.max(4, trackHeight * ROWS / cropLines.size());
            int thumbTop = trackTop + (trackHeight - thumbHeight) * scroll / maxScroll();
            graphics.fill(SCROLL_BAR_LEFT, trackTop, SCROLL_BAR_LEFT + 2, trackTop + trackHeight, FabGui.HOVERED_ROW);
            graphics.fill(SCROLL_BAR_LEFT, thumbTop, SCROLL_BAR_LEFT + 2, thumbTop + thumbHeight, AnalyzerText.DIM);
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
        graphics.fill(LEFT, GENES_TOP - 1, RIGHT, GENES_TOP, FabGui.RULE);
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
            drawRight(graphics, better, textTop, FabGui.GOOD);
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

    private static MutableComponent label(String id, Object... arguments) {
        return Component.translatable("screen.fabcrops.analyzer." + id, arguments);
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
