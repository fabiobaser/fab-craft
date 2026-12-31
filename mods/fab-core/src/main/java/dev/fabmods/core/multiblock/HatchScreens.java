package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ProgressBar;
import com.lowdragmc.lowdraglib2.gui.ui.elements.inventory.InventorySlots;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUIEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.IUIProviderTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTraitDefinition;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Builds the screen of every hatch in the look of the machine screens ({@link MachineScreens}, same stylesheet): the
 * light strips have the colour of the hatch's kind ({@code fab-type-<type>} on the root), and under the title are the
 * contents, what they are in words, and the buttons for the direction. Auto IO is a tab with a view of its own
 * ({@link HatchAutoIO}). The AE2 hatches have no direction; their trait's UI takes the whole width.
 *
 * <p>The screen replaces the UI of the hatch's MBD2 definition, unless that has an element with the ID
 * {@link MachineScreens#KEEP_UI}.
 */
public final class HatchScreens {
    /** Room for the name of a fluid or chemical beside its tank. */
    private static final int NAME_WIDTH = 82;

    private HatchScreens() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, MachineUIEvent.class, HatchScreens::onUI);
    }

    private static void onUI(MachineUIEvent event) {
        UI template = event.getUi();
        if (template != null && Hatches.get(event.getMachine().getDefinition().id()) != null
                && template.selectId(MachineScreens.KEEP_UI).findAny().isEmpty()) {
            event.setUi(create(event.getMachine(), event.getPlayer(), template.getStylesheets()));
        }
    }

    /** The hatch's screen; {@code stylesheets} are those of its MBD2 UI, Fab Core's comes after them. */
    public static UI create(MBDMachine machine, Player player, List<Stylesheet> stylesheets) {
        Hatches.Variant variant = Hatches.get(machine.getDefinition().id()).variant();
        UIElement root = MachineScreens.element("fab-machine");
        root.addClass("fab-hatch-screen");
        root.addClass("fab-type-" + variant.type());
        UIElement header = MachineScreens.element("fab-header");
        header.addChild(new Label().setText(machine.getMachineName()).addClass("fab-title"));
        root.addChildren(MachineScreens.element("fab-light-top"), MachineScreens.element("fab-light-bottom"), header);

        UIElement body = MachineScreens.element("fab-hatch-body");
        UIElement contents = MachineScreens.element("fab-hatch-holds");
        body.addChild(contents);
        int slots = traits(machine, contents);
        if (variant.type().equals(Overclocking.HATCH_TYPE)) {
            Overclocking.describe(machine, contents, body);
        } else if (variant.direction().isPresent()) {
            body.addChildren(info(machine, slots), directions(machine, player, variant.direction().get()));
        } else {
            contents.addClass("fab-hatch-wide");
        }

        UIElement inventory = MachineScreens.element("fab-inventory");
        inventory.addChild(new InventorySlots());
        UIElement main = MachineScreens.element("fab-main");
        main.addChildren(body, MachineScreens.element("fab-line"), inventory);
        root.addChild(main);
        if (variant.direction().isPresent()) {
            HatchAutoIO.view(root, machine);
        }

        List<Stylesheet> sheets = new ArrayList<>(stylesheets);
        Stylesheet look = StylesheetManager.INSTANCE.getStylesheet(MachineScreens.STYLESHEET);
        if (look != null) {
            sheets.add(look);
        }
        UI ui = UI.of(root, sheets);
        // initTraitUI finds the trait's elements by their IDs in the UI, so it runs once the UI exists.
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait.getDefinition() instanceof IUIProviderTrait provider) {
                provider.initTraitUI(trait, ui);
            }
        }
        LadleTanks.addClicks(machine, ui);
        return ui;
    }

    /** Adds the slots, tanks and bars of the hatch as MBD2 makes them, without their inline look; returns the item slots. */
    private static int traits(MBDMachine machine, UIElement parent) {
        int slots = 0;
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (!(trait.getDefinition() instanceof IUIProviderTrait provider)) {
                continue;
            }
            UIElement container = new UIElement().setId(provider.uiId());
            provider.createTraitUITemplate(container);
            MachineProcess.Kind kind = MachineProcess.Kind.of(trait.getDefinition().getClass().getSimpleName());
            if (trait.getDefinition() instanceof ItemSlotCapabilityTraitDefinition) {
                container.addClass("fab-items");
                container.getChildren().forEach(slot -> MachineScreens.unstyle(slot, "background"));
                slots += container.getChildren().size();
                MachineScreens.columns(container, container.getChildren().size());
            } else if (provider.getTraitUILayoutType() == IUIProviderTrait.TraitUILayoutType.BAR) {
                for (UIElement child : container.getChildren()) {
                    if (child instanceof ProgressBar bar) {
                        MachineScreens.restyleBar(bar, MachineScreens.kind(trait));
                    }
                }
            } else if (kind == MachineProcess.Kind.FLUID || kind == MachineProcess.Kind.CHEMICAL) {
                container.addClass("fab-tanks");
                container.getChildren().forEach(tank -> MachineScreens.restyleTank(tank, kind));
            }
            parent.addChild(container);
        }
        return slots;
    }

    /** What the hatch holds in words, with a bar: "27 / 64", "Water, 2,880 mB of 4,000 mB", "300 K". */
    private static UIElement info(MBDMachine machine, int slots) {
        Label name = new Label();
        Label amount = new Label();
        Label capacity = new Label();
        capacity.addClass("fab-dim");
        UIElement meter = MachineScreens.element("fab-meter");
        UIElement fill = MachineScreens.element("fab-meter-fill");
        meter.addChild(fill);
        BindableValue<Tag> value = new BindableValue<>();
        MachineScreens.show(value, false);
        MachineScreens.show(name, false);
        HolderLookup.Provider registries = machine.getLevel().registryAccess();
        value.bind(DataBindingBuilder.tagS2C(() -> data(machine)).onRemoteSyncReceived(tag -> {
            if (!(tag instanceof CompoundTag c)) {
                return;
            }
            long holds = c.getLong("amount");
            long room = c.getLong("capacity");
            double part = room > 0 ? Math.min(1, (double) holds / room) : 0;
            Component what = c.contains("name") ? Component.Serializer.fromJson(c.getString("name"), registries)
                    : c.contains("fluid") ? FluidStack.parseOptional(registries, c.getCompound("fluid")).getHoverName() : null;
            MachineScreens.show(name, what != null);
            if (what != null) {
                name.setText(HatchCards.shorten(what, NAME_WIDTH));
                name.style(s -> s.tooltips(what));
            }
            if (slots > 0) {
                amount.setText(slots == 1 ? Component.literal(holds + " / " + room)
                        : Component.translatable("fabcore.hatch.slots", c.getList("items", Tag.TAG_COMPOUND).size(), slots));
                capacity.setText(Component.translatable("fabcore.hatch.full", holds > 0 ? Math.max(1, Math.round(part * 100)) : 0));
            } else {
                amount.setText(Component.literal(MachineEnergy.fe(holds) + " " + c.getString("unit")));
                capacity.setText(Component.translatable("fabcore.hatch.of", MachineEnergy.fe(room), c.getString("unit")));
            }
            MachineScreens.show(capacity, room > 0);
            MachineScreens.show(meter, room > 0);
            fill.lss("width", String.format(Locale.ROOT, "%.1f%%", part * 100), StyleOrigin.INLINE);
        }).build());
        UIElement info = MachineScreens.element("fab-hatch-info");
        info.addChildren(name, amount, capacity, meter, value);
        return info;
    }

    /** The contents as the Hatches view of the machines gets them ({@link MachineTabs#contents}); no capacity for heat. */
    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = new CompoundTag();
        MachineTabs.Amount amount = MachineTabs.contents(machine.getLevel(), machine.getPos());
        if (amount != null) {
            tag.putLong("amount", amount.amount());
            tag.putLong("capacity", amount.capacity());
            tag.putString("unit", amount.unit());
            tag.merge(amount.contents());
        }
        return tag;
    }

    private static UIElement directions(MBDMachine machine, Player player, String current) {
        UIElement directions = MachineScreens.element("fab-directions").setId(Hatches.CONFIG_ID);
        directions.addChild(new Label().setText(Component.translatable("fabcore.hatch.direction")).addClass("fab-dim"));
        for (String direction : List.of(Hatches.INPUT, Hatches.OUTPUT)) {
            Button button = new Button().setText(Component.translatable("fabcore.hatch." + direction));
            button.addClass("fab-direction");
            button.addChildren(MachineScreens.element("fab-stripe"), MachineScreens.element("fab-lamp"));
            if (direction.equals(current)) {
                button.addClass("fab-on");
            } else {
                button.setOnServerClick(e -> Hatches.later(machine, player,
                        () -> Hatches.chooseDirection(machine.getLevel(), machine.getPos(), direction)));
            }
            directions.addChild(button);
        }
        return directions;
    }
}
