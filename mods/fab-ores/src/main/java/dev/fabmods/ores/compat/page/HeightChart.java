package dev.fabmods.ores.compat.page;

import dev.fabmods.ores.vein.Vein;
import dev.fabmods.ores.vein.VeinSample;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** How much ore of a vein to expect at which height, from the lowest height on the left to the highest on the right. */
final class HeightChart {
    static final int HEIGHT = 14;
    /** Like a slot. All colors of veins, light and dark, show on it. */
    private static final int BACKGROUND = 0xFF8B8B8B;

    private final int color;
    private final int lowest;
    private final double[] ore;
    private final int first;
    private final int last;

    /**
     * @param lowest  the lowest height of the chart
     * @param highest its highest height. Veins of a dimension should have the same two, to compare them
     */
    HeightChart(Vein vein, VeinSample sample, int lowest, int highest) {
        this.color = 0xFF000000 | vein.color();
        this.lowest = lowest;
        ore = new double[highest - lowest + 1];
        // The middle of a vein is at each of its heights equally often.
        for (int middle = vein.middleY().min(); middle <= vein.middleY().max(); middle++) {
            for (int i = 0; i < sample.heights().length; i++) {
                int y = middle + i - vein.thickness() - lowest;
                if (y >= 0 && y < ore.length) {
                    ore[y] += sample.heights()[i];
                }
            }
        }
        double most = Math.max(1, Arrays.stream(ore).max().orElse(1));
        int from = -1;
        int to = -1;
        for (int y = 0; y < ore.length; y++) {
            ore[y] /= most;
            if (ore[y] > 0) {
                from = from < 0 ? y : from;
                to = y;
            }
        }
        first = lowest + Math.max(0, from);
        last = lowest + Math.max(0, to);
    }

    /** The lowest height with ore. */
    int first() {
        return first;
    }

    /** The highest height with ore. */
    int last() {
        return last;
    }

    PageCanvas.Picture picture(int width) {
        return new PageCanvas.Picture() {
            @Override
            public int width() {
                return width;
            }

            @Override
            public int height() {
                return HEIGHT;
            }

            @Override
            public void draw(GuiGraphics graphics) {
                HeightChart.this.draw(graphics, width);
            }

            @Override
            public List<Component> tooltip(int x, int y) {
                int index = at(Mth.clamp(x, 0, width - 1), width);
                return List.of(Component.translatable(
                        "emi.fabores.vein.chart", lowest + index, Math.round(100 * ore[index]) + "%"));
            }
        };
    }

    private int at(int pixel, int width) {
        return pixel * ore.length / width;
    }

    private void draw(GuiGraphics graphics, int width) {
        graphics.fill(0, 0, width, HEIGHT, BACKGROUND);
        for (int pixel = 0; pixel < width; pixel++) {
            int bar = Mth.ceil(ore[at(pixel, width)] * (HEIGHT - 2));
            graphics.fill(pixel, HEIGHT - bar, pixel + 1, HEIGHT, color);
        }
    }
}
