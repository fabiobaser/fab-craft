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
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

/**
 * The controls of {@link MachineSettings} on a machine screen: the power switch (header), the lock button (progress
 * zone), and the Void and Redstone panels (side tabs on the right). Buttons act on the server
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
            setClass(button, "fab-off", off);
            button.style(s -> s.tooltips(Component.translatable(off ? "fabcore.machine.power.off" : "fabcore.machine.power.on")));
        });
        return button;
    }

    /** The lock button for the progress zone; shown while a recipe runs or the machine is locked. */
    static Button lock(MBDMachine machine, State state) {
        Button button = new Button();
        button.noText();
        button.addClass("fab-lock");
        MachineScreens.show(button, false);
        button.setOnServerClick(e -> MachineSettings.toggleLock(machine));
        state.listen(tag -> {
            boolean locked = !tag.getString(MachineSettings.LOCK).isEmpty();
            MachineScreens.show(button, locked || tag.getBoolean(MachineSettings.RUNNING));
            setClass(button, "fab-locked", locked);
            button.style(s -> s.tooltips(Component.translatable(locked ? "fabcore.machine.lock.locked" : "fabcore.machine.lock.unlocked")));
        });
        return button;
    }

    /** The Void tab: one switch for each kind of output. */
    static UIElement voidTab(MBDMachine machine, State state) {
        Component title = Component.translatable("fabcore.machine.tab.void");
        UIElement tab = MachineTabs.tab("fabcore:void_tab", title, "fab-void-handle");
        UIElement panel = tab.getChildren().get(1);
        panel.addClass("fab-void-panel");
        panel.addChild(new Label().setText(title).addClass("fab-tab-title"));
        for (MachineSettings.Void type : MachineSettings.Void.values()) {
            Button row = new Button();
            row.noText();
            row.addClass("fab-void-row");
            UIElement box = new UIElement();
            box.addClass("fab-box");
            UIElement ring = new UIElement();
            ring.addClass("fab-ring");
            ring.addClass("fab-type-" + (type == MachineSettings.Void.ITEMS ? "item" : type == MachineSettings.Void.FLUIDS ? "fluid" : "chemical"));
            row.addChildren(box, ring, new Label().setText(Component.translatable(type.label())));
            row.setOnServerClick(e -> MachineSettings.toggleVoid(machine, type));
            state.listen(tag -> setClass(row, "fab-selected", tag.getBoolean(type.key())));
            panel.addChild(row);
        }
        panel.addChild(new Label().setText(Component.translatable("fabcore.machine.void.hint")).addClass("fab-hint"));
        return tab;
    }

    /** The Redstone tab: the four modes, and what the selected one does. */
    static UIElement redstoneTab(MBDMachine machine, State state) {
        Component title = Component.translatable("fabcore.machine.tab.redstone");
        UIElement tab = MachineTabs.tab("fabcore:redstone_tab", title, "fab-redstone-handle");
        UIElement panel = tab.getChildren().get(1);
        panel.addClass("fab-redstone-panel");
        panel.addChild(new Label().setText(title).addClass("fab-tab-title"));
        UIElement modes = new UIElement();
        modes.addClass("fab-modes");
        Map<MachineSettings.Redstone, Button> buttons = new EnumMap<>(MachineSettings.Redstone.class);
        for (MachineSettings.Redstone mode : MachineSettings.Redstone.values()) {
            Button button = new Button();
            button.setText(Component.translatable(mode.key()));
            button.addClass("fab-mode");
            button.setOnServerClick(e -> MachineSettings.setRedstone(machine, mode));
            buttons.put(mode, button);
            modes.addChild(button);
        }
        Label hint = new Label();
        hint.addClass("fab-hint");
        state.listen(tag -> {
            MachineSettings.Redstone[] all = MachineSettings.Redstone.values();
            MachineSettings.Redstone selected = all[Math.floorMod(tag.getInt(MachineSettings.REDSTONE), all.length)];
            buttons.forEach((m, b) -> setClass(b, "fab-selected", m == selected));
            hint.setText(Component.translatable(selected.key() + ".hint"));
        });
        panel.addChildren(modes, hint);
        return tab;
    }

    private static void setClass(UIElement element, String clazz, boolean on) {
        if (on) {
            element.addClass(clazz);
        } else {
            element.removeClass(clazz);
        }
    }
}
