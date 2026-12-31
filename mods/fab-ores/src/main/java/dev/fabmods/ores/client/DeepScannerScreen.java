package dev.fabmods.ores.client;

import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.prospecting.DeepScannerItem;
import dev.fabmods.ores.prospecting.Prospector;
import dev.fabmods.ores.vein.OreTypes;
import dev.fabmods.ores.vein.Vein;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Chooses what a Deep Scanner searches for: one of the ores of the veins in this dimension, or all. It has the look of
 * Fab Core's machine screens (mockup: docs/design), but draws it itself, because Fab Ores also runs without Fab Core.
 */
public class DeepScannerScreen extends Screen {
    private static final int TEXT = 0xFFEBEBEF;
    private static final int LABEL = 0xFFC9CAD1;
    private static final int DIM = 0xFF8D8F98;
    private static final int OUTLINE = 0xFF141418;
    private static final int METAL_LIGHT = 0xFF5C5C64;
    private static final int METAL = 0xFF4C4850;
    private static final int PANEL = 0xFF2C2C30;
    private static final int LINE = 0xFF3C3840;
    private static final int CHOSEN = 0xFF36D695;
    private static final int CHOSEN_TEXT = 0xFFA8FFD8;
    private static final int[] LIGHT = {0xFF0F4A36, 0xFF1C8A62, CHOSEN};

    private static final int COLUMNS = 9;
    private static final int SLOT_SIZE = 20;
    private static final int PANEL_WIDTH = 206;
    private static final int MARGIN = 10;
    private static final int LIST_TOP = 41;
    private static final int INFO_HEIGHT = 27;
    private static final int INFO_SPACE = PANEL_WIDTH - 2 * MARGIN - 13;

    private final InteractionHand hand;
    private final List<Block> ores;
    private int left;
    private int top;
    private int panelHeight;
    private int infoTop;

    private DeepScannerScreen(InteractionHand hand, List<Block> ores) {
        super(ModContent.DEEP_SCANNER.get().getDescription());
        this.hand = hand;
        this.ores = ores;
    }

    public static void open(InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        List<Block> ores = OreTypes.of(veins(minecraft)).stream().sorted(Comparator.comparing(ore -> ore.getName().getString())).toList();
        if (ores.isEmpty()) {
            minecraft.player.displayClientMessage(Component.translatable("fabores.deep_scanner.no_veins"), true);
        } else {
            minecraft.setScreen(new DeepScannerScreen(hand, ores));
        }
    }

    private static List<Holder.Reference<Vein>> veins(Minecraft minecraft) {
        return OreTypes.veins(minecraft.level.registryAccess(), minecraft.level.dimension());
    }

    @Override
    protected void init() {
        int rows = (ores.size() + COLUMNS - 1) / COLUMNS;
        int listHeight = rows * SLOT_SIZE + 4;
        panelHeight = LIST_TOP + listHeight + 4 + INFO_HEIGHT + 9;
        left = (width - PANEL_WIDTH) / 2;
        top = (height - panelHeight) / 2;
        infoTop = top + LIST_TOP + listHeight + 4;
        addRenderableWidget(new AllButton(left + PANEL_WIDTH - MARGIN - 54, top + 25));
        for (int i = 0; i < ores.size(); i++) {
            addRenderableWidget(new OreButton(left + MARGIN + 3 + i % COLUMNS * SLOT_SIZE,
                    top + LIST_TOP + 2 + i / COLUMNS * SLOT_SIZE, ores.get(i)));
        }
    }

    @Nullable
    private Block chosen() {
        return DeepScannerItem.ore(minecraft.player.getItemInHand(hand));
    }

    private boolean isChosen(Block ore) {
        Block chosen = chosen();
        return chosen != null && (ore == DeepScannerItem.ALL || chosen == DeepScannerItem.ALL ? ore == chosen : OreTypes.same(chosen, ore));
    }

    private void choose(Block ore) {
        DeepScannerItem.requestOre(hand, ore);
        onClose();
    }

    /** The names of the veins that a scan for this ore marks. */
    private List<Component> veinsOf(Block ore) {
        Prospector settings = Prospector.of(minecraft.player.getItemInHand(hand));
        return settings == null ? List.of() : OreTypes.richIn(ore, veins(minecraft), settings.minShare()).stream()
                .sorted().map(Vein::name).toList();
    }

    private Component veinLine(Block ore) {
        return ore == DeepScannerItem.ALL ? Component.translatable("fabores.deep_scanner.all.info")
                : Component.translatable("fabores.deep_scanner.in", ComponentUtils.formatList(veinsOf(ore), Component.literal(", ")));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        frame(graphics, left, top, PANEL_WIDTH, panelHeight);
        graphics.drawString(font, title, left + 9, top + 9, TEXT);
        graphics.drawString(font, Component.translatable("fabores.deep_scanner.title"), left + MARGIN, top + 29, DIM, false);
        well(graphics, left + MARGIN, top + LIST_TOP, PANEL_WIDTH - 2 * MARGIN, infoTop - 4 - top - LIST_TOP);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderInfo(graphics);
    }

    /** What the ore under the mouse, or else the chosen one, would mark. */
    private void renderInfo(GuiGraphics graphics) {
        Block shown = children().stream()
                .filter(child -> child instanceof ChoiceButton button && button.isHoveredOrFocused())
                .map(child -> ((ChoiceButton) child).ore).findFirst().orElseGet(this::chosen);
        int x = left + MARGIN;
        int right = left + PANEL_WIDTH - MARGIN;
        well(graphics, x, infoTop, right - x, INFO_HEIGHT);
        if (shown == null) {
            graphics.drawString(font, Component.translatable("fabores.deep_scanner.no_ore"), x + 8, infoTop + 10, DIM, false);
            return;
        }
        boolean chosen = isChosen(shown);
        graphics.fill(x + 1, infoTop + 1, x + 3, infoTop + INFO_HEIGHT - 1, chosen ? CHOSEN : METAL_LIGHT);
        graphics.drawString(font, DeepScannerItem.name(shown), x + 8, infoTop + 5, TEXT, false);
        if (chosen) {
            Component text = Component.translatable("fabores.deep_scanner.chosen");
            graphics.drawString(font, text, right - 5 - font.width(text), infoTop + 5, CHOSEN_TEXT, false);
        }
        String line = veinLine(shown).getString();
        if (font.width(line) > INFO_SPACE) {
            line = font.plainSubstrByWidth(line, INFO_SPACE - font.width("...")).stripTrailing() + "...";
        }
        graphics.drawString(font, line, x + 8, infoTop + 16, DIM, false);
    }

    private static void frame(GuiGraphics graphics, int x, int y, int width, int height) {
        int right = x + width;
        int bottom = y + height;
        graphics.fill(x, y, right, bottom, OUTLINE);
        graphics.fill(x + 1, y + 1, right - 1, bottom - 1, METAL_LIGHT);
        graphics.fill(x + 2, y + 2, right - 2, bottom - 2, METAL);
        graphics.fill(x + 3, y + 3, right - 3, bottom - 3, OUTLINE);
        graphics.fill(x + 4, y + 4, right - 4, bottom - 4, PANEL);
        graphics.fill(x + 4, y + 4, right - 4, y + 5, LINE);
        graphics.fill(x + 4, y + 5, right - 4, y + 21, 0xFF202024);
        graphics.fill(x + 4, y + 21, right - 4, y + 22, OUTLINE);
        graphics.fill(x + 4, y + 22, right - 4, y + 23, LINE);
        for (int boltX : new int[] {x + 1, right - 5}) {
            for (int boltY : new int[] {y + 1, bottom - 5}) {
                graphics.fill(boltX - 1, boltY - 1, boltX + 5, boltY + 5, OUTLINE);
                graphics.fill(boltX, boltY, boltX + 4, boltY + 4, METAL);
                graphics.fill(boltX, boltY, boltX + 3, boltY + 3, 0xFF77777D);
            }
        }
        for (int lightY : new int[] {y, bottom - 4}) {
            int middle = x + width / 2;
            graphics.fill(middle - 41, lightY, middle + 41, lightY + 4, OUTLINE);
            for (int i = 0; i < LIGHT.length; i++) {
                int half = new int[] {40, 39, 15}[i];
                graphics.fill(middle - half, lightY + 1, middle + half, lightY + 3, LIGHT[i]);
            }
            graphics.fill(middle - 15, lightY + 1, middle + 15, lightY + 2, CHOSEN_TEXT);
        }
    }

    private static void well(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF080C0C);
        graphics.fill(x + 1, y + 1, x + width, y + height, 0xFF4C4F5F);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF202024);
        graphics.fill(x + 2, y + 2, x + width - 1, y + height - 1, OUTLINE);
    }

    @Override
    public void tick() {
        if (!(minecraft.player.getItemInHand(hand).getItem() instanceof DeepScannerItem)) {
            onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private abstract class ChoiceButton extends AbstractButton {
        final Block ore;

        ChoiceButton(int x, int y, int width, int height, Block ore) {
            super(x, y, width, height, DeepScannerItem.name(ore));
            this.ore = ore;
        }

        @Override
        public void onPress() {
            choose(ore);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private class AllButton extends ChoiceButton {
        AllButton(int x, int y) {
            super(x, y, 54, 14, DeepScannerItem.ALL);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int right = getRight();
            int bottom = getBottom();
            boolean chosen = isChosen(ore);
            graphics.fill(getX(), getY(), right, bottom, OUTLINE);
            graphics.fill(getX() + 1, getY() + 1, right - 1, bottom - 1, isHoveredOrFocused() ? 0xFF4A4A52 : 0xFF3A3A40);
            graphics.fill(getX() + 1, getY() + 1, right - 1, getY() + 2, METAL_LIGHT);
            if (chosen) {
                graphics.fill(getX() + 1, bottom - 3, right - 1, bottom - 1, CHOSEN);
            }
            graphics.drawString(font, getMessage(), getX() + (width - font.width(getMessage()) + 1) / 2, getY() + 3,
                    chosen ? CHOSEN_TEXT : LABEL, false);
        }
    }

    private class OreButton extends ChoiceButton {
        OreButton(int x, int y, Block ore) {
            super(x, y, SLOT_SIZE, SLOT_SIZE, ore);
            // The field below names the ore and its veins. A tooltip is only for what does not fit there.
            if (font.width(veinLine(ore)) > INFO_SPACE) {
                MutableComponent text = ore.getName();
                veinsOf(ore).forEach(vein -> text.append("\n").append(vein.copy().withStyle(ChatFormatting.GRAY)));
                setTooltip(Tooltip.create(text));
            }
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int x = getX() + 1;
            int y = getY() + 1;
            graphics.fill(x, y, x + 18, y + 18, isChosen(ore) ? CHOSEN : isHoveredOrFocused() ? LABEL : 0xFF080C0C);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, OUTLINE);
            graphics.renderItem(new ItemStack(ore), x + 1, y + 1);
        }
    }
}
