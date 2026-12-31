package dev.fabmods.core.gui;

import dev.fabmods.core.FabCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws the look of the machine screens (docs/design/machine-ui) in plain Minecraft screens, for all mods of this
 * repository. The sprites are those of {@code lss/machine.lss}, so a resource pack changes both at once. Only on the
 * client. A screen draws, in {@code renderBg}: {@link #frame}, {@link #lights}, {@link #header}, then its wells and slots.
 */
public final class FabGui {
    private static final ResourceLocation TEXTURE = FabCore.id("textures/gui/machine.png");
    private static final int TEXTURE_WIDTH = 256;
    private static final int TEXTURE_HEIGHT = 128;

    public static final int TEXT = 0xFFEBEBEF;
    public static final int LABEL = 0xFFC9CAD1;
    public static final int DIM = 0xFF8D8F98;
    public static final int EMPTY = 0xFF5C5C64;
    public static final int GOOD = 0xFF93F3BE;
    public static final int BAD = 0xFFFF8A7A;
    public static final int ACTIVE = 0xFFFFB056;
    public static final int OUTLINE = 0xFF141418;
    public static final int RULE = 0xFF3C3840;
    /** Every second row of a table. */
    public static final int SECOND_ROW = 0xFF1C1C21;
    public static final int HOVERED_ROW = 0xFF2E2E35;

    /** The colours of the light strips at the top and bottom of a frame. */
    public enum Light {
        WORKING(40), DARK(45), WAITING(50), ERROR(55), ITEM(88), FLUID(93), CHEMICAL(98), ENERGY(103), ME(108);

        private final int v;

        Light(int v) {
            this.v = v;
        }
    }

    private FabGui() {
    }

    /** The metal frame with its bolts, 4 pixels wide on each side. */
    public static void frame(GuiGraphics graphics, int left, int top, int width, int height) {
        nineSlice(graphics, left, top, width, height, 0, 0, 32, 32, 7, 7, 7, 7);
    }

    public static void lights(GuiGraphics graphics, int left, int top, int width, int height, Light light) {
        int x = left + (width - 82) / 2;
        sprite(graphics, x, top, 82, 4, 0, light.v);
        sprite(graphics, x, top + height - 4, 82, 4, 0, light.v);
    }

    /** The dark bar for the title, 18 pixels high from 5 pixels below the top of the frame. */
    public static void header(GuiGraphics graphics, int left, int top, int width) {
        nineSlice(graphics, left + 4, top + 5, width - 8, 18, 34, 0, 4, 18, 1, 1, 1, 3);
    }

    /** A line across the whole frame. */
    public static void divider(GuiGraphics graphics, int left, int top, int width) {
        graphics.fill(left + 4, top, left + width - 4, top + 1, OUTLINE);
        graphics.fill(left + 4, top + 1, left + width - 4, top + 2, RULE);
    }

    /** A sunken dark panel for lists, tables and fields. */
    public static void well(GuiGraphics graphics, int left, int top, int width, int height) {
        nineSlice(graphics, left, top, width, height, 40, 0, 12, 12, 3, 3, 3, 3);
    }

    /** The background of a slot; {@code left} and {@code top} are one less than those of its {@code Slot}. */
    public static void slot(GuiGraphics graphics, int left, int top) {
        sprite(graphics, left, top, 18, 18, 56, 0);
    }

    /** A slot with a coloured line at the bottom, for the slots of the block itself. */
    public static void slot(GuiGraphics graphics, int left, int top, int tick) {
        slot(graphics, left, top);
        graphics.fill(left, top + 17, left + 18, top + 18, tick);
    }

    public static void button(GuiGraphics graphics, int left, int top, int width, int height, boolean highlighted, boolean on) {
        nineSlice(graphics, left, top, width, height, on ? 42 : highlighted ? 14 : 0, 64, 12, 12, 3, 3, 3, 3);
    }

    /** A switch, 34 × 14. */
    public static void toggle(GuiGraphics graphics, int left, int top, boolean on) {
        sprite(graphics, left, top, 34, 14, on ? 126 : 90, 64);
    }

    /** A small lamp, 4 × 4: green or red. */
    public static void lamp(GuiGraphics graphics, int left, int top, boolean good) {
        sprite(graphics, left, top, 4, 4, good ? 164 : 170, 64);
    }

    /** A scroll bar in a well, 7 pixels wide. */
    public static void scrollBar(GuiGraphics graphics, int left, int top, int height, int lines, int shown, int scroll) {
        well(graphics, left, top, 7, height);
        int inner = height - 2;
        int thumb = lines <= shown ? inner : Math.max(8, inner * shown / lines);
        int y = lines <= shown ? 0 : (inner - thumb) * scroll / (lines - shown);
        nineSlice(graphics, left + 1, top + 1 + y, 5, thumb, 196, 64, 5, 8, 1, 1, 1, 1);
    }

    /** A short horizontal pipe, 5 pixels high, which shows where things go. */
    public static void pipe(GuiGraphics graphics, int left, int top, int width, int color, boolean lit) {
        graphics.fill(left, top, left + width, top + 5, OUTLINE);
        graphics.fill(left + 1, top + 1, left + width - 1, top + 4, lit ? darker(color) : RULE);
        for (int x = left + 3; lit && x + 3 < left + width; x += 6) {
            graphics.fill(x, top + 2, x + 3, top + 3, color);
        }
    }

    private static int darker(int color) {
        return 0xFF000000 | (color >> 1 & 0x7F7F7F);
    }

    static void tab(GuiGraphics graphics, int left, int top, int width, boolean on) {
        nineSlice(graphics, left, top, width, 21, on ? 74 : 60, 64, 12, 21, 3, 3, 1, 3);
    }

    /** The text, or its start with "..." if it is wider. */
    public static Component fitting(Component text, int width) {
        Font font = Minecraft.getInstance().font;
        if (font.width(text) <= width) {
            return text;
        }
        return Component.literal(font.plainSubstrByWidth(text.getString(), Math.max(0, width - font.width("..."))).stripTrailing() + "...")
                .withStyle(text.getStyle());
    }

    private static void sprite(GuiGraphics graphics, int x, int y, int width, int height, int u, int v) {
        graphics.blit(TEXTURE, x, y, u, v, width, height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    private static void nineSlice(GuiGraphics graphics, int x, int y, int width, int height, int u, int v, int spriteWidth, int spriteHeight,
                                  int left, int top, int right, int bottom) {
        int[] xs = {0, left, width - right, width};
        int[] ys = {0, top, height - bottom, height};
        int[] us = {0, left, spriteWidth - right, spriteWidth};
        int[] vs = {0, top, spriteHeight - bottom, spriteHeight};
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (xs[i + 1] > xs[i] && ys[j + 1] > ys[j]) {
                    graphics.blit(TEXTURE, x + xs[i], y + ys[j], xs[i + 1] - xs[i], ys[j + 1] - ys[j], u + us[i], v + vs[j],
                            us[i + 1] - us[i], vs[j + 1] - vs[j], TEXTURE_WIDTH, TEXTURE_HEIGHT);
                }
            }
        }
    }
}
