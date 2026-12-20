package dev.fabmods.crops.greenhouse;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import net.minecraft.network.chat.Component;

/**
 * The middle part of the Managed Greenhouse's machine screen, in place of the progress of a machine with recipes: how
 * many crop sticks it serves, the energy it uses, and the switches for weeds and harvest. It uses the classes of Fab
 * Core's machine stylesheet, so it looks like the rest of the screen. Built on both sides; the server sends the values.
 */
final class GreenhouseScreen {
    private GreenhouseScreen() {
    }

    static UIElement center(MBDMachine machine) {
        UIElement center = new UIElement();
        center.addClass("fab-progress");
        center.addClass("fab-greenhouse");

        Label sticks = new Label();
        sticks.addClass("fab-progress-text");
        sticks.bind(DataBindingBuilder.componentS2C(() -> Component.translatable("fabcrops.greenhouse.crop_sticks",
                ManagedGreenhouse.data(machine).getInt(ManagedGreenhouse.CROP_STICKS))).build());

        Label energy = new Label();
        energy.addClass("fab-progress-text");
        energy.bind(DataBindingBuilder.componentS2C(() -> Component.translatable("fabcrops.greenhouse.energy",
                ManagedGreenhouse.data(machine).getInt(ManagedGreenhouse.ENERGY))).build());

        Button weeds = toggle(() -> ManagedGreenhouse.allowsWeeds(machine), "fabcrops.greenhouse.weeds.allowed",
                "fabcrops.greenhouse.weeds.removed", "fabcrops.greenhouse.weeds.tooltip");
        weeds.setOnServerClick(e -> ManagedGreenhouse.toggleWeeds(machine));
        Button harvest = toggle(() -> ManagedGreenhouse.harvests(machine), "fabcrops.greenhouse.harvest.on",
                "fabcrops.greenhouse.harvest.off", "fabcrops.greenhouse.harvest.tooltip");
        harvest.setOnServerClick(e -> ManagedGreenhouse.toggleHarvest(machine));

        center.addChildren(sticks, energy, weeds, harvest);
        return center;
    }

    /** A button in the style of Fab Core's Redstone modes whose text follows a setting the server sends. */
    private static Button toggle(java.util.function.BooleanSupplier on, String onKey, String offKey, String tooltip) {
        Button button = new Button();
        button.addClass("fab-mode");
        Label text = new Label();
        text.bind(DataBindingBuilder.componentS2C(() -> Component.translatable(on.getAsBoolean() ? onKey : offKey))
                .build());
        button.noText();
        button.addChild(text);
        button.style(s -> s.tooltips(Component.translatable(tooltip)));
        return button;
    }
}
