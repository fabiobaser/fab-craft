package dev.fabmods.core.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** A button in the look of the machine screens ({@link FabGui}), for plain Minecraft screens. */
public class FabButton extends AbstractButton {
    private final Runnable onPress;
    private @Nullable Runnable onBack;
    private boolean primary;

    public FabButton(int left, int top, int width, int height, Component message, Runnable onPress) {
        super(left, top, width, height, message);
        this.onPress = onPress;
    }

    /** Makes it orange, for the main action of a screen. */
    public FabButton primary() {
        primary = true;
        return this;
    }

    /** What a right click does, for buttons that step through values. */
    public FabButton onBack(Runnable onBack) {
        this.onBack = onBack;
        return this;
    }

    @Override
    public void onPress() {
        onPress.run();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && onBack != null && active && visible && isMouseOver(mouseX, mouseY)) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            onBack.run();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean highlighted = active && isHoveredOrFocused();
        FabGui.button(graphics, getX(), getY(), getWidth(), getHeight(), highlighted, primary && active);
        var font = Minecraft.getInstance().font;
        int left = getX() + (getWidth() - font.width(getMessage()) + 1) / 2;
        int top = getY() + (getHeight() - font.lineHeight) / 2 + 1;
        graphics.drawString(font, getMessage(), left, top,
                !active ? FabGui.EMPTY : highlighted || primary ? FabGui.TEXT : FabGui.LABEL, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
