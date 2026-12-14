package dev.extremecrops.client;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The red button on the case of the Crop Analyzer, which is on or off. */
class FertilizerButton extends AbstractButton {
    private static final int BORDER = 0xFF3A0F0B;
    private static final int FOCUSED_BORDER = 0xFFFFFFFF;
    private static final int LIGHT = 0xFFDD5A4C;
    private static final int FILL = 0xFFA82A22;
    private static final int DARK = 0xFF74150F;
    private static final int TEXT = 0xFFFFFF;

    private final Consumer<Boolean> onChange;
    private boolean on;

    FertilizerButton(int left, int top, int width, int height, boolean on, Consumer<Boolean> onChange) {
        super(left, top, width, height, label(on));
        this.on = on;
        this.onChange = onChange;
    }

    private static Component label(boolean on) {
        return CommonComponents.optionStatus(Component.translatable("screen.extremecrops.analyzer.fertilizer"), on);
    }

    void setOn(boolean on) {
        this.on = on;
        setMessage(label(on));
    }

    @Override
    public void onPress() {
        setOn(!on);
        onChange.accept(on);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = getX();
        int top = getY();
        int right = getRight();
        int bottom = getBottom();
        graphics.fill(left, top, right, bottom, isHoveredOrFocused() ? FOCUSED_BORDER : BORDER);
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, DARK);
        graphics.fill(left + 1, top + 1, right - 2, bottom - 2, LIGHT);
        graphics.fill(left + 2, top + 2, right - 2, bottom - 2, FILL);
        renderString(graphics, Minecraft.getInstance().font, TEXT | 0xFF000000);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
