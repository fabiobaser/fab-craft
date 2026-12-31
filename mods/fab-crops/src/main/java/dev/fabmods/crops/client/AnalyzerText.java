package dev.fabmods.crops.client;

import dev.fabmods.core.gui.FabGui;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** The colors that the screens of the mod share, and the number format of the Crop Analyzer. */
final class AnalyzerText {
    static final int BRIGHT = FabGui.TEXT;
    static final int NORMAL = FabGui.LABEL;
    static final int DIM = FabGui.DIM;
    /** The green of the lights: slots, selected rows. */
    static final int GREEN = 0xFF32C849;
    static final int SELECTED_ROW = 0xFF1E4A28;
    static final int ON_BAR = 0xFF111111;
    static final int TOOLTIP_BACKGROUND = 0xF0141418;

    private AnalyzerText() {}

    /** For example "15%" or "0.5%". Rounding never turns a possible result into 0% or an uncertain one into 100%. */
    static String percent(double chance) {
        double percent = chance * 100;
        if (percent <= 0) {
            return "0%";
        }
        if (percent < 0.05) {
            return "<0.1%";
        }
        // Sums of chances can miss 1 by a tiny bit.
        if (percent >= 99.95 && percent < 99.999999) {
            return ">99.9%";
        }
        return new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(percent) + "%";
    }
}
