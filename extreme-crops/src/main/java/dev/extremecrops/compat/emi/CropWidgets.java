package dev.extremecrops.compat.emi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.extremecrops.crop.Crop;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Items;

/** Parts that both EMI views draw: the soil column, the small arrows, lines and texts. */
final class CropWidgets {
    static final int TEXT = 0x404040;
    static final int DIM = 0x707070;
    static final int GOOD = 0x2E6B2A;
    static final int LINE_HEIGHT = 10;
    static final int SLOT = 18;

    private static final int LINE = 0x8B8B8B;
    private static final int LINE_LIGHT = 0xFFFFFF;

    private CropWidgets() {}

    static Font font() {
        return Minecraft.getInstance().font;
    }

    /** The soil of a crop below {@code y} and the subsoil below that, at {@code x}. */
    static void addSoilSlots(WidgetHolder widgets, Crop crop, int x, int y) {
        var soilSlot = widgets.addSlot(soil(crop), x, y)
                .appendTooltip(Component.translatable("emi.extremecrops.soil").withStyle(ChatFormatting.GRAY));
        crop.soil().unwrapKey().ifPresent(tag -> soilSlot.appendTooltip(
                Component.literal("#" + tag.location()).withStyle(ChatFormatting.DARK_GRAY)));
        widgets.addSlot(x, y + SLOT);
        widgets.addTooltipText(
                List.of(Component.translatable(
                        "emi.extremecrops.subsoil", Component.translatable("emi.extremecrops.any"))),
                x,
                y + SLOT,
                SLOT,
                SLOT);
    }

    /** The blocks of a soil, one after the other in the same slot. Blocks without an item are left out. */
    static EmiIngredient soil(Crop crop) {
        return EmiIngredient.of(crop.soil().stream()
                .map(Holder::value)
                .map(block -> block.asItem())
                .filter(item -> item != Items.AIR)
                .distinct()
                .map(EmiStack::of)
                .toList());
    }

    /** A small arrow, 8 × 7 pixels, that points right or left. */
    static void addSmallArrow(WidgetHolder widgets, int x, int y, boolean pointsLeft) {
        widgets.addDrawable(x, y, 8, 7, (graphics, mouseX, mouseY, delta) -> {
            fill(graphics, 0, 2, 4, 3, pointsLeft);
            for (int column = 4; column < 8; column++) {
                int half = 7 - column;
                fill(graphics, column, 3 - half, 1, 1 + 2 * half, pointsLeft);
            }
        });
    }

    private static void fill(
            net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int width, int height, boolean mirrored) {
        int left = mirrored ? 8 - x - width : x;
        graphics.fill(left, y, left + width, y + height, 0xFF000000 | LINE);
    }

    /** A dark line with a light one below it, like in the inventory. */
    static void addSeparator(WidgetHolder widgets, int y, int width) {
        widgets.addDrawable(0, y, width, 2, (graphics, mouseX, mouseY, delta) -> {
            graphics.fill(0, 0, width, 1, 0xFF000000 | LINE);
            graphics.fill(0, 1, width, 2, 0xFF000000 | LINE_LIGHT);
        });
    }

    /** Text drawn over the lower right corner of a slot, above the item. */
    static void addSlotLabel(WidgetHolder widgets, String text, int color, int x, int y) {
        widgets.addDrawable(x, y, SLOT, SLOT, (graphics, mouseX, mouseY, delta) -> {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            graphics.drawString(font(), text, SLOT - 1 - font().width(text), SLOT - 9, color, true);
            graphics.pose().popPose();
        });
    }

    /** Splits a text into lines that fit the width. */
    static List<FormattedCharSequence> wrap(Component text, int width) {
        return font().split(text, width);
    }

    /** Adds lines of text from {@code y} and returns the y below them. */
    static int addLines(WidgetHolder widgets, List<FormattedCharSequence> lines, int x, int y, int color) {
        for (FormattedCharSequence line : lines) {
            widgets.addText(line, x, y, color, false);
            y += LINE_HEIGHT;
        }
        return y;
    }

    static Component biome() {
        return Component.translatable("emi.extremecrops.biome", Component.translatable("emi.extremecrops.any"));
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
