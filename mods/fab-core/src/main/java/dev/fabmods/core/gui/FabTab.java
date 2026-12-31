package dev.fabmods.core.gui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** A tab at the left of the frame, which changes the view of the screen, as in the machine screens. */
public class FabTab extends AbstractButton {
    /** How far a tab stands out of the frame. */
    public static final int WIDTH = 48;
    private static final int HEIGHT = 19;

    private final BooleanSupplier selected;
    private final Runnable onPress;

    /**
     * @param left  the left edge of the frame
     * @param top   the top edge of the frame
     * @param index 0 for the first tab from the top
     */
    public FabTab(int left, int top, int index, Component message, BooleanSupplier selected, Runnable onPress) {
        super(left - WIDTH, top + 27 + index * HEIGHT, WIDTH, HEIGHT, message);
        this.selected = selected;
        this.onPress = onPress;
    }

    @Override
    public void onPress() {
        onPress.run();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean on = selected.getAsBoolean();
        int left = getX() + (on ? 0 : 3);
        // The open tab runs through the edge of the frame into the screen.
        FabGui.tab(graphics, left, getY() - 1, getRight() + (on ? 4 : 1) - left, on);
        graphics.drawString(Minecraft.getInstance().font, getMessage(), left + 8, getY() + 6,
                on ? FabGui.ACTIVE : isHoveredOrFocused() ? FabGui.LABEL : FabGui.DIM, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
