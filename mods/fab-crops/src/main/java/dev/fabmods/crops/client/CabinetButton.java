package dev.fabmods.crops.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** A button of the Seed Cabinet: red on the case like the one of the Crop Analyzer, or dark green like its screen. */
class CabinetButton extends AbstractButton {
    enum Look { CASE, SCREEN }

    private static final int RED_BORDER = 0xFF3A0F0B;
    private static final int RED_LIGHT = 0xFFDD5A4C;
    private static final int RED_FILL = 0xFFA82A22;
    private static final int RED_DARK = 0xFF74150F;
    private static final int OFF_FILL = 0xFF8F4A33;
    private static final int OFF_TEXT = 0xFFEBA583;
    private static final int SCREEN_BORDER = 0xFF2F5A48;
    private static final int SCREEN_FILL = 0xFF12241D;
    private static final int FOCUSED_BORDER = 0xFFFFFFFF;

    private final Look look;
    private final Runnable onPress;
    private @Nullable Runnable onBack;
    private boolean pressed;

    CabinetButton(int left, int top, int width, int height, Component message, Look look, Runnable onPress) {
        super(left, top, width, height, message);
        this.look = look;
        this.onPress = onPress;
    }

    @Override
    public void onPress() {
        onPress.run();
    }

    /** What a right click does, for buttons that step through values. */
    CabinetButton onBack(Runnable onBack) {
        this.onBack = onBack;
        return this;
    }

    /** A red button that stays pushed in, such as a switch that is on. */
    void setPressed(boolean pressed) {
        this.pressed = pressed;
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
        int left = getX();
        int top = getY();
        int right = getRight();
        int bottom = getBottom();
        boolean highlighted = active && isHoveredOrFocused();
        int text;
        if (look == Look.CASE) {
            graphics.fill(left, top, right, bottom, highlighted ? FOCUSED_BORDER : RED_BORDER);
            if (active) {
                graphics.fill(left + 1, top + 1, right - 1, bottom - 1, pressed ? RED_LIGHT : RED_DARK);
                graphics.fill(left + 1, top + 1, right - 2, bottom - 2, pressed ? RED_DARK : RED_LIGHT);
                graphics.fill(left + 2, top + 2, right - 2, bottom - 2, RED_FILL);
                text = 0xFFFFFFFF;
            } else {
                graphics.fill(left + 1, top + 1, right - 1, bottom - 1, OFF_FILL);
                text = OFF_TEXT;
            }
        } else {
            graphics.fill(left, top, right, bottom, highlighted ? AnalyzerText.BRIGHT : SCREEN_BORDER);
            graphics.fill(left + 1, top + 1, right - 1, bottom - 1, SCREEN_FILL);
            text = active ? AnalyzerText.NORMAL : AnalyzerText.DIM;
        }
        var font = Minecraft.getInstance().font;
        int textLeft = left + (getWidth() - font.width(getMessage()) + 1) / 2;
        int textTop = top + (getHeight() - font.lineHeight) / 2 + 1;
        graphics.drawString(font, getMessage(), textLeft, textTop, text, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
