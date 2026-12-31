package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

/**
 * The controls of {@link MachineSettings} on a machine screen: the power switch (header), the lock button (footer), and
 * the Void and Redstone views ({@link MachineTabs}). Buttons act on the server
 * ({@link Button#setOnServerClick}); the server sends the settings as one tag, which sets the state of every control.
 */
final class MachinePanels {
    private MachinePanels() {
    }

    /** The settings as the client knows them; every control listens to it. */
    static final class State {
        private final List<Consumer<CompoundTag>> listeners = new ArrayList<>();
        private CompoundTag last = new CompoundTag();

        void listen(Consumer<CompoundTag> listener) {
            listeners.add(listener);
            listener.accept(last);
        }

        /** A hidden element that receives the settings from the server; add it to the screen once. */
        UIElement element(MBDMachine machine) {
            BindableValue<Tag> value = new BindableValue<>();
            MachineScreens.show(value, false);
            value.bind(DataBindingBuilder.tagS2C(() -> MachineSettings.data(machine)).onRemoteSyncReceived(tag -> {
                if (tag instanceof CompoundTag compound) {
                    last = compound;
                    List.copyOf(listeners).forEach(l -> l.accept(compound));
                }
            }).build());
            return value;
        }
    }

    /** The power switch for the header: on, or off by hand. */
    static Button power(MBDMachine machine, State state) {
        Button button = new Button();
        button.noText();
        button.addClass("fab-power");
        button.setOnServerClick(e -> MachineSettings.togglePower(machine));
        state.listen(tag -> {
            boolean off = tag.getBoolean(MachineSettings.OFF);
            MachineTabs.setClass(button, "fab-off", off);
            button.style(s -> s.tooltips(Component.translatable(off ? "fabcore.machine.power.off" : "fabcore.machine.power.on")));
        });
        return button;
    }

    /** The lock button for the footer; shown while a recipe runs or the machine is locked. */
    static Button lock(MBDMachine machine, State state) {
        Button button = new Button();
        button.noText();
        button.addClass("fab-lock");
        MachineScreens.show(button, false);
        button.setOnServerClick(e -> MachineSettings.toggleLock(machine));
        state.listen(tag -> {
            boolean locked = !tag.getString(MachineSettings.LOCK).isEmpty();
            MachineScreens.show(button, locked || tag.getBoolean(MachineSettings.RUNNING));
            MachineTabs.setClass(button, "fab-locked", locked);
            button.style(s -> s.tooltips(Component.translatable(locked ? "fabcore.machine.lock.locked" : "fabcore.machine.lock.unlocked")));
        });
        return button;
    }

    /** The Void view: one switch for each kind of output the machine has; none for a machine without such outputs. */
    static void voidView(UIElement root, MBDMachine machine, State state) {
        Set<MachineSettings.Void> kinds = MachineSettings.outputKinds(machine);
        if (kinds.isEmpty()) {
            return;
        }
        UIElement view = MachineTabs.view(root, "fabcore:void_tab", Component.translatable("fabcore.machine.tab.void"));
        view.addChildren(new Label().setText(Component.translatable("fabcore.machine.void.title")), MachineScreens.element("fab-rule"));
        for (MachineSettings.Void type : kinds) {
            Button row = card("fab-void-row");
            row.addClass("fab-type-" + (type == MachineSettings.Void.ITEMS ? "item" : type == MachineSettings.Void.FLUIDS ? "fluid" : "chemical"));
            Label what = new Label();
            Label value = new Label();
            value.addClass("fab-switch-text");
            what.addClass("fab-dim");
            row.addChildren(MachineScreens.element("fab-stripe"), text(new Label().setText(Component.translatable(type.label())), what),
                    value, MachineScreens.element("fab-switch"));
            row.setOnServerClick(e -> MachineSettings.toggleVoid(machine, type));
            state.listen(tag -> {
                boolean on = tag.getBoolean(type.key());
                MachineTabs.setClass(row, "fab-selected", on);
                what.setText(Component.translatable(on ? "fabcore.machine.void.on.hint" : "fabcore.machine.void.off.hint"));
                value.setText(Component.translatable(on ? "fabcore.machine.void.on" : "fabcore.machine.void.off"));
            });
            view.addChild(row);
        }
    }

    /** The Redstone view: the four modes, each with what it does. */
    static void redstoneView(UIElement root, MBDMachine machine, State state) {
        UIElement view = MachineTabs.view(root, "fabcore:redstone_tab", Component.translatable("fabcore.machine.tab.redstone"));
        view.addChildren(new Label().setText(Component.translatable("fabcore.machine.redstone.title")), MachineScreens.element("fab-rule"));
        Map<MachineSettings.Redstone, Button> buttons = new EnumMap<>(MachineSettings.Redstone.class);
        for (MachineSettings.Redstone mode : MachineSettings.Redstone.values()) {
            Button button = card("fab-redstone-row");
            UIElement lamp = MachineScreens.element("fab-lamp-well");
            lamp.addChild(MachineScreens.element("fab-lamp"));
            Label hint = new Label();
            hint.setText(Component.translatable(mode.key() + ".hint"));
            hint.addClass("fab-dim");
            button.addChildren(MachineScreens.element("fab-stripe"), lamp, text(new Label().setText(Component.translatable(mode.key())), hint));
            button.setOnServerClick(e -> MachineSettings.setRedstone(machine, mode));
            buttons.put(mode, button);
            view.addChild(button);
        }
        state.listen(tag -> {
            MachineSettings.Redstone[] all = MachineSettings.Redstone.values();
            MachineSettings.Redstone selected = all[Math.floorMod(tag.getInt(MachineSettings.REDSTONE), all.length)];
            buttons.forEach((m, b) -> MachineTabs.setClass(b, "fab-selected", m == selected));
        });
    }

    /** A wide button that looks like a card. */
    private static Button card(String clazz) {
        Button card = new Button();
        card.noText();
        card.addClass("fab-card");
        card.addClass(clazz);
        return card;
    }

    /** A name with a line of text below it. */
    private static UIElement text(UIElement name, UIElement line) {
        UIElement text = MachineScreens.element("fab-card-text");
        name.addClass("fab-card-name");
        text.addChildren(name, line);
        return text;
    }
}
