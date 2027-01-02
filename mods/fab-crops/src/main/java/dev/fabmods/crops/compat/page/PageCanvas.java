package dev.fabmods.crops.compat.page;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** What a {@link RecipePage} is drawn on: a page of EMI or JEI. Slots are 18 × 18 pixels with their frame. */
public interface PageCanvas {
    /** What the items of a slot are to the recipe. */
    enum Role {
        INPUT,
        OUTPUT,
        /** Only shown, so that the recipe is not found through them. */
        DISPLAY
    }

    interface Slot {
        Slot tooltip(Component line);

        /** Text over the lower right corner, above the item. */
        Slot label(String text, int color);
    }

    @FunctionalInterface
    interface Drawing {
        /** Draws at 0, 0. */
        void draw(GuiGraphics graphics, float partialTick);
    }

    /** @param stacks shown one after the other in the same slot; none leaves the slot empty */
    Slot slot(Role role, List<ItemStack> stacks, int x, int y);

    void text(FormattedCharSequence text, int x, int y, int color);

    default void text(Component text, int x, int y, int color) {
        text(text.getVisualOrderText(), x, y, color);
    }

    /** An arrow of 24 × 17 pixels that points right. */
    void arrow(int x, int y);

    void drawing(int x, int y, int width, int height, Drawing drawing);

    void tooltip(List<Component> lines, int x, int y, int width, int height);
}
