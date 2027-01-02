package dev.fabmods.ores.compat.page;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** What a {@link VeinPage} is drawn on: a page of EMI or JEI. */
public interface PageCanvas {
    /** Part of a page that draws itself and explains the place under the mouse. Places count from its upper left corner. */
    interface Picture {
        int width();

        int height();

        void draw(GuiGraphics graphics);

        List<Component> tooltip(int x, int y);
    }

    /** An ore the vein gives, in a slot of 18 × 18 pixels with its frame. */
    void ore(ItemStack ore, Component tooltip, int x, int y);

    void text(Component text, int x, int y, int color);

    void picture(Picture picture, int x, int y);

    void tooltip(List<Component> lines, int x, int y, int width, int height);
}
