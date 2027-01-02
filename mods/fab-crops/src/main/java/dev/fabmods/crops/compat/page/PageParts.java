package dev.fabmods.crops.compat.page;

import dev.fabmods.crops.crop.Crop;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Parts that several pages draw: the soil column, the small arrows, lines and texts. */
public final class PageParts {
    static final int TEXT = 0x404040;
    static final int DIM = 0x707070;
    static final int GOOD = 0x2E6B2A;
    static final int LINE_HEIGHT = 10;
    public static final int SLOT = 18;

    private static final int LINE = 0x8B8B8B;
    private static final int LINE_LIGHT = 0xFFFFFF;

    private PageParts() {}

    public static Font font() {
        return Minecraft.getInstance().font;
    }

    /** The soil of a crop below {@code y} and the subsoil below that, at {@code x}. */
    static void addSoilSlots(PageCanvas canvas, PageCanvas.Role role, Crop crop, int x, int y) {
        var soilSlot = canvas.slot(role, soil(crop), x, y)
                .tooltip(Component.translatable("emi.fabcrops.soil").withStyle(ChatFormatting.GRAY));
        crop.soil().unwrapKey().ifPresent(tag -> soilSlot.tooltip(
                Component.literal("#" + tag.location()).withStyle(ChatFormatting.DARK_GRAY)));
        canvas.slot(PageCanvas.Role.DISPLAY, List.of(), x, y + SLOT);
        canvas.tooltip(
                List.of(Component.translatable(
                        "emi.fabcrops.subsoil", Component.translatable("emi.fabcrops.any"))),
                x,
                y + SLOT,
                SLOT,
                SLOT);
    }

    /** The blocks of a soil, one after the other in the same slot. Blocks without an item are left out. */
    static List<ItemStack> soil(Crop crop) {
        return crop.soil().stream()
                .map(Holder::value)
                .map(block -> block.asItem())
                .filter(item -> item != Items.AIR)
                .distinct()
                .map(ItemStack::new)
                .toList();
    }

    /** A small arrow, 8 × 7 pixels, that points right or left. */
    static void addSmallArrow(PageCanvas canvas, int x, int y, boolean pointsLeft) {
        canvas.drawing(x, y, 8, 7, (graphics, delta) -> {
            fill(graphics, 0, 2, 4, 3, pointsLeft);
            for (int column = 4; column < 8; column++) {
                int half = 7 - column;
                fill(graphics, column, 3 - half, 1, 1 + 2 * half, pointsLeft);
            }
        });
    }

    private static void fill(
            GuiGraphics graphics, int x, int y, int width, int height, boolean mirrored) {
        int left = mirrored ? 8 - x - width : x;
        graphics.fill(left, y, left + width, y + height, 0xFF000000 | LINE);
    }

    /** A dark line with a light one below it, like in the inventory. */
    static void addSeparator(PageCanvas canvas, int y, int width) {
        canvas.drawing(0, y, width, 2, (graphics, delta) -> {
            graphics.fill(0, 0, width, 1, 0xFF000000 | LINE);
            graphics.fill(0, 1, width, 2, 0xFF000000 | LINE_LIGHT);
        });
    }

    /** {@link PageCanvas.Slot#label}, for a slot at 0, 0. */
    public static void drawLabel(GuiGraphics graphics, String text, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        graphics.drawString(font(), text, SLOT - 1 - font().width(text), SLOT - 9, color, true);
        graphics.pose().popPose();
    }

    /** Splits a text into lines that fit the width. */
    static List<FormattedCharSequence> wrap(Component text, int width) {
        return font().split(text, width);
    }

    /** Adds lines of text from {@code y} and returns the y below them. */
    static int addLines(PageCanvas canvas, List<FormattedCharSequence> lines, int x, int y, int color) {
        for (FormattedCharSequence line : lines) {
            canvas.text(line, x, y, color);
            y += LINE_HEIGHT;
        }
        return y;
    }

    static Component biome() {
        return Component.translatable("emi.fabcrops.biome", Component.translatable("emi.fabcrops.any"));
    }

    /** For example "15" or "0.5". */
    static String percent(float chance) {
        return new BigDecimal(Float.toString(chance))
                .movePointRight(2)
                .round(new MathContext(3))
                .stripTrailingZeros()
                .toPlainString();
    }

    /** For example "2" or "1.5". */
    static String amount(float count) {
        return new BigDecimal(Float.toString(count))
                .round(new MathContext(3))
                .stripTrailingZeros()
                .toPlainString();
    }
}
