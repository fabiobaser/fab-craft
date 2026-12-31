package dev.fabmods.core.anchor;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ProgressBar;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import dev.fabmods.core.multiblock.MachineScreens;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * The middle part of the Orbital Anchor's machine screen: the phase, what it still needs, its charge, and the capsules.
 * Built the same on both sides; only the server has the settings, so it sends every text and item.
 */
final class AnchorScreen {
    /** Most different items one phase can ask for: one row, also with a wide count such as 9.9k/10k. */
    static final int SLOTS = 9;
    /** Unopened capsules the screen lists. */
    private static final int CAPSULES = 2;
    private static final String TEXT = OrbitalAnchor.TEXT;

    private AnchorScreen() {
    }

    private record View(AnchorSettings settings, AnchorState state) {
        AnchorSettings.Phase phase() {
            return settings != null && state.phase < settings.phases().size() ? settings.phases().get(state.phase) : null;
        }

        /** The phase whose energy the bar shows: that of a called capsule, or the current one. */
        AnchorSettings.Phase charged() {
            return calls() ? settings.phases().get(state.calling) : phase();
        }

        boolean calls() {
            return settings != null && state.calling >= 0 && state.calling < settings.phases().size();
        }

        long charge() {
            return calls() ? state.callCharge : state.charge;
        }

        long energy() {
            return calls() ? charged().capsule().map(AnchorSettings.Capsule::energy).orElse(1L) : charged().energy();
        }

        /** The finished phase whose capsule the button calls. */
        int callable() {
            return settings == null ? -1 : OrbitalAnchor.selected(state, settings);
        }
    }

    private static View view(MBDMachine machine) {
        return new View(AnchorSettings.get(), AnchorState.of(machine));
    }

    static UIElement center(MBDMachine machine) {
        UIElement center = element("fab-progress");
        center.addClass("fab-anchor");
        // beside the title, because the items need the whole width and another row would make the window too high
        UIElement title = element("fab-anchor-row");
        title.addChild(line(() -> title(view(machine)), "fab-progress-text"));
        center.addChild(title);
        UIElement deliveries = element("fab-anchor-row");
        for (int i = 0; i < SLOTS; i++) {
            deliveries.addChild(delivery(machine, i));
        }
        Button deliver = button(() -> {
            View v = view(machine);
            return v.phase() == null || OrbitalAnchor.delivered(v.state(), v.phase()) ? Component.empty() : Component.translatable(TEXT + "deliver");
        }, "deliver.tooltip");
        deliver.setOnServerClick(e -> OrbitalAnchor.deliverFrom(machine, deliver.getModularUI().player));
        title.addChild(deliver);
        center.addChild(deliveries);

        ProgressBar bar = new ProgressBar();
        bar.addClass("fab-anchor-bar");
        bar.bind(DataBindingBuilder.floatValS2C(() -> {
            View v = view(machine);
            return v.charged() == null ? (v.settings() == null ? 0F : 1F) : (float) ((double) v.charge() / v.energy());
        }).build());
        center.addChild(bar);
        center.addChild(line(() -> energy(view(machine)), "fab-anchor-text"));
        center.addChild(line(() -> power(view(machine)), "fab-anchor-text"));
        center.addChild(line(() -> left(view(machine)), "fab-anchor-text"));

        center.addChild(line(() -> capsule(view(machine)), "fab-anchor-text"));
        UIElement capsule = element("fab-anchor-row");
        Button call = button(() -> {
            View v = view(machine);
            if (v.calls()) {
                return Component.translatable(TEXT + "cancel");
            }
            return OrbitalAnchor.canCall(v.state(), v.callable()) ? Component.translatable(TEXT + "call") : Component.empty();
        }, "call.tooltip");
        call.setOnServerClick(e -> {
            View v = view(machine);
            OrbitalAnchor.toggleCall(machine, v.calls() ? v.state().calling : v.callable());
        });
        capsule.addChild(call);
        Button other = button(() -> {
            View v = view(machine);
            return v.settings() != null && !v.calls() && OrbitalAnchor.callable(v.state(), v.settings()).size() > 1
                    ? Component.translatable(TEXT + "other") : Component.empty();
        }, "other.tooltip");
        other.setOnServerClick(e -> OrbitalAnchor.selectNext(machine));
        capsule.addChild(other);
        center.addChild(capsule);
        for (int i = 0; i < CAPSULES; i++) {
            int index = i;
            center.addChild(line(() -> landed(view(machine), index), "fab-anchor-text"));
        }
        return center;
    }

    // ---------------------------------------------------------------- texts (server)

    private static Component title(View v) {
        AnchorSettings.Phase phase = v.phase();
        return phase == null ? Component.translatable(TEXT + "complete")
                : Component.translatable(TEXT + "title", v.state().phase + 1, Component.translatable(phase.key()));
    }

    private static Component energy(View v) {
        return v.charged() == null ? Component.translatable(TEXT + (v.state().ship == 0 ? "complete.text" : v.state().arrived ? "ship.down" : "ship.falling")) : Component.translatable(TEXT + "energy",
                OrbitalAnchor.compact(v.charge()), OrbitalAnchor.compact(v.energy()), OrbitalAnchor.percent(v.charge(), v.energy()));
    }

    private static Component power(View v) {
        if (v.charged() == null) {
            return Component.empty();
        }
        return Component.translatable(TEXT + "power", OrbitalAnchor.number(v.state().power), OrbitalAnchor.number(v.charged().minPower()));
    }

    private static Component left(View v) {
        return v.charged() == null || v.state().power <= 0 ? Component.empty()
                : Component.translatable(TEXT + "time", time((v.energy() - v.charge()) / v.state().power / 20));
    }

    private static String time(long seconds) {
        return seconds >= 3600 ? "%d h %d min".formatted(seconds / 3600, seconds % 3600 / 60)
                : seconds >= 60 ? seconds / 60 + " min" : seconds + " s";
    }

    private static Component capsule(View v) {
        int callable = v.callable();
        if (v.state().landing >= 0) {
            return Component.translatable(TEXT + "falling");
        }
        if (v.calls()) {
            return Component.translatable(TEXT + "calling");
        }
        if (callable < 0) {
            return Component.empty();
        }
        AnchorSettings.Capsule capsule = v.settings().phases().get(callable).capsule().orElseThrow();
        if (v.state().free.contains(callable)) {
            return Component.translatable(TEXT + "capsule.free", capsule.component().getHoverName());
        }
        return Component.translatable(TEXT + "capsule", capsule.component().getHoverName(), OrbitalAnchor.compact(capsule.energy()));
    }

    private static Component landed(View v, int index) {
        List<AnchorState.Landed> capsules = v.state().capsules;
        // the latest first
        if (index >= capsules.size()) {
            return Component.empty();
        }
        AnchorState.Landed capsule = capsules.get(capsules.size() - 1 - index);
        return Component.translatable(TEXT + "unopened", capsule.nearX(), capsule.nearZ(), capsule.distance());
    }

    // ---------------------------------------------------------------- elements

    private static UIElement delivery(MBDMachine machine, int index) {
        UIElement cell = element("fab-anchor-delivery");
        MachineScreens.show(cell, false);
        Supplier<AnchorSettings.Delivery> delivery = () -> {
            AnchorSettings.Phase phase = view(machine).phase();
            return phase != null && index < phase.deliveries().size() ? phase.deliveries().get(index) : null;
        };
        ItemSlot slot = new ItemSlot();
        slot.bind(DataBindingBuilder.itemStackS2C(() -> {
            AnchorSettings.Delivery d = delivery.get();
            if (d == null) {
                return ItemStack.EMPTY;
            }
            long second = machine.getLevel() == null ? 0 : machine.getLevel().getGameTime() / 20;
            return new ItemStack(d.items().get((int) (second % d.items().size()))); // shows each of them in turn
        }).onRemoteSyncReceived(stack -> MachineScreens.show(cell, !stack.isEmpty())).build());
        cell.addChild(slot);
        cell.addChild(line(() -> {
            AnchorSettings.Delivery d = delivery.get();
            return d == null ? Component.empty() : Component.literal(
                    OrbitalAnchor.count(d.count() - OrbitalAnchor.missing(AnchorState.of(machine), d)) + "/" + OrbitalAnchor.count(d.count()));
        }, "fab-anchor-text"));
        return cell;
    }

    /** A label the server fills; without a text it takes no room. */
    private static Label line(Supplier<Component> text, String clazz) {
        Label label = new Label();
        label.addClass(clazz);
        label.bind(DataBindingBuilder.componentS2C(text)
                .onRemoteSyncReceived(c -> MachineScreens.show(label, !c.getString().isEmpty())).build());
        return label;
    }

    /** A button the server labels; without a label it is not there. */
    private static Button button(Supplier<Component> text, String tooltip) {
        Button button = new Button();
        button.addClass("fab-mode");
        button.noText();
        MachineScreens.show(button, false);
        Label label = new Label();
        label.bind(DataBindingBuilder.componentS2C(text)
                .onRemoteSyncReceived(c -> MachineScreens.show(button, !c.getString().isEmpty())).build());
        button.addChild(label);
        button.style(s -> s.tooltips(Component.translatable(TEXT + tooltip)));
        return button;
    }

    private static UIElement element(String clazz) {
        UIElement element = new UIElement();
        element.addClass(clazz);
        return element;
    }
}
