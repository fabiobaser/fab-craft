package dev.fabmods.ores.client;

import dev.fabmods.ores.prospecting.DeepScannerItem;
import dev.fabmods.ores.prospecting.Prospector;
import dev.fabmods.ores.vein.OreTypes;
import dev.fabmods.ores.vein.Vein;
import java.util.ArrayList;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Chooses the ore a Deep Scanner searches for, among the ores of the veins in this dimension. */
public class DeepScannerScreen extends Screen {
    private static final ResourceLocation SLOT = ResourceLocation.withDefaultNamespace("container/slot");
    private static final int COLUMNS = 9;
    private static final int SLOT_SIZE = 20;
    private static final int MARGIN = 8;
    private static final int TITLE_HEIGHT = 14;

    private final InteractionHand hand;
    private final List<Block> ores;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;

    private DeepScannerScreen(InteractionHand hand, List<Block> ores) {
        super(Component.translatable("fabores.deep_scanner.title"));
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
        panelWidth = COLUMNS * SLOT_SIZE + 2 * MARGIN;
        panelHeight = rows * SLOT_SIZE + TITLE_HEIGHT + 2 * MARGIN;
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        for (int i = 0; i < ores.size(); i++) {
            addRenderableWidget(new OreButton(left + MARGIN + i % COLUMNS * SLOT_SIZE,
                    top + MARGIN + TITLE_HEIGHT + i / COLUMNS * SLOT_SIZE, ores.get(i)));
        }
    }

    /** The name of the ore, and the veins a scan for it marks. */
    private Component describe(Block ore) {
        MutableComponent text = ore.getName();
        Prospector settings = Prospector.of(minecraft.player.getItemInHand(hand));
        if (settings != null) {
            var names = new ArrayList<>(OreTypes.richIn(ore, veins(minecraft), settings.minShare()));
            names.sort(Comparator.naturalOrder());
            names.forEach(vein -> text.append("\n").append(Vein.name(vein).copy().withStyle(ChatFormatting.GRAY)));
        }
        return text;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + panelWidth + 1, top + panelHeight + 1, 0xFF46E696);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xFF12201E);
        graphics.drawString(font, title, left + MARGIN, top + MARGIN, 0xFFFFFF);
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

    private class OreButton extends AbstractButton {
        private final Block ore;

        OreButton(int x, int y, Block ore) {
            super(x, y, SLOT_SIZE, SLOT_SIZE, ore.getName());
            this.ore = ore;
            setTooltip(Tooltip.create(describe(ore)));
        }

        @Override
        public void onPress() {
            DeepScannerItem.requestOre(hand, ore);
            onClose();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            Block chosen = DeepScannerItem.ore(minecraft.player.getItemInHand(hand));
            if (chosen != null && OreTypes.same(chosen, ore)) {
                graphics.fill(getX(), getY(), getX() + width, getY() + height, 0xFF46E696);
            }
            graphics.blitSprite(SLOT, getX() + 1, getY() + 1, 18, 18);
            graphics.renderItem(new ItemStack(ore), getX() + 2, getY() + 2);
            if (isHoveredOrFocused()) {
                graphics.fill(getX() + 2, getY() + 2, getX() + 18, getY() + 18, 200, 0x80FFFFFF);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
