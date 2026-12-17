package dev.fabmods.crops.client;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** The colors and the number format that all parts of the Crop Analyzer screen share. */
final class AnalyzerText {
    static final int BRIGHT = 0xFFF0FFF1;
    static final int NORMAL = 0xFF8FF09A;
    static final int DIM = 0xFF5AA868;
    static final int ON_BAR = 0xFF111111;
    static final int TOOLTIP_BACKGROUND = 0xFF0A1511;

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
