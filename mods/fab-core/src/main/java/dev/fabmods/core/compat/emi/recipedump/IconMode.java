package dev.fabmods.core.compat.emi.recipedump;

/** How an export treats icons. */
enum IconMode {
    /** Animated icons are recorded as APNG. */
    ANIMATED,
    /** Every icon is a still image: skips the animation phase. */
    STATIC,
    /** No icons are rendered; {@code icon} is null everywhere. */
    NONE
}
