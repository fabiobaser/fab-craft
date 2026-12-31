package dev.fabmods.core.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** An on/off switch in the look of the machine screens. Its name is only narrated; the screen draws it beside the switch. */
public class FabSwitch extends AbstractButton {
    private final Component name;
    private final Consumer<Boolean> onChange;
    private boolean on;

    public FabSwitch(int left, int top, Component name, boolean on, Consumer<Boolean> onChange) {
        super(left, top, 34, 14, CommonComponents.optionStatus(name, on));
        this.name = name;
        this.on = on;
        this.onChange = onChange;
    }

    /** Sets it without telling the listener. */
    public void setOn(boolean on) {
        this.on = on;
        setMessage(CommonComponents.optionStatus(name, on));
    }

    @Override
    public void onPress() {
        setOn(!on);
        onChange.accept(on);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        FabGui.toggle(graphics, getX(), getY(), on);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
