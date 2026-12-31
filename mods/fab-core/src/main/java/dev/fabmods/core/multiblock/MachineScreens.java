package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.FillDirection;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ProgressBar;
import com.lowdragmc.lowdraglib2.gui.ui.elements.inventory.InventorySlots;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUIEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.IUIProviderTrait;
import com.lowdragmc.mbd2.common.trait.RecipeCapabilityTraitDefinition;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTraitDefinition;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Builds the screen of every Fab Core machine in one layout (designed in {@code docs/design/machine-ui}):
 * <ol>
 *     <li>header: the machine's name, a status lamp (working, idle, waiting, no power, not formed) and the power switch;
 *     the light strips of the frame show the status too</li>
 *     <li>resources: fuel (flame with the fuel slot under it), energy, heat and other bars</li>
 *     <li>inputs: item slots, then tanks</li>
 *     <li>progress: a ring with percent and time left, and pipes from the inputs and to the outputs
 *     ({@link MachineProcess}); a click shows the machine's recipes in EMI</li>
 *     <li>outputs, like the inputs</li>
 *     <li>footer: parallel recipes, columns, overclocking (only what the machine has) and the recipe lock</li>
 *     <li>the player's inventory</li>
 * </ol>
 * The tabs on the left ({@link MachineTabs}) show another view in place of zones 2 to 7.
 * <p>
 * The elements carry classes only ({@code fab-machine}, {@code fab-header}, ...); their look is the stylesheet
 * {@value #STYLESHEET}, so a resource pack can restyle every machine at once. The layout replaces the UI of the
 * machine's MBD2 definition when that UI has a progress bar ({@code ui:progress_bar}), so machines without recipes
 * (the Vending Machine) keep theirs; the hatches have {@link HatchScreens}. Every trait gets its UI from MBD2
 * ({@link IUIProviderTrait#createTraitUITemplate}, {@link IUIProviderTrait#initTraitUI}); Fab Core only places it and
 * takes away the inline sizes and backgrounds the stylesheet sets instead.
 */
public final class MachineScreens {
    public static final ResourceLocation STYLESHEET = FabCore.id("lss/machine.lss");
    /** A machine whose UI has an element with this ID keeps its own UI. */
    public static final String KEEP_UI = FabCore.MOD_ID + ":keep_ui";
    static final String PROGRESS_BAR = "ui:progress_bar";
    static final String PROGRESS_TEXT = FabCore.MOD_ID + ":progress";
    static final String FUEL = "fuel";

    /** The states of the status lamp; the name is the lamp's class and part of the translation key. */
    enum Status {
        WORKING, IDLE, WAITING, NO_POWER, NOT_FORMED, DISABLED;

        String key() {
            return "fabcore.machine.status." + name().toLowerCase(Locale.ROOT);
        }
    }

    private MachineScreens() {
    }

    public static void register() {
        // Before the other listeners of Fab Core, which bind labels and add trait UIs to the new UI.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, MachineUIEvent.class, MachineScreens::onUI);
    }

    private static void onUI(MachineUIEvent event) {
        MBDMachine machine = event.getMachine();
        UI template = event.getUi();
        if (template != null && applies(machine, template)) {
            event.setUi(create(machine, template.getStylesheets()));
        }
    }

    /** Middle parts of the screen in place of the progress, by machine; see {@link #setCenter}. */
    private static final Map<ResourceLocation, Function<MBDMachine, UIElement>> CENTERS = new ConcurrentHashMap<>();

    /**
     * Gives a machine without recipes this screen with its own middle part in place of the progress (for example the
     * Managed Greenhouse of Fab Crops, which shows what it serves and its switches). Its MBD2 UI then needs no progress
     * bar. The function runs on both sides, like the rest of the screen, so it must build the same elements there.
     */
    public static void setCenter(ResourceLocation machine, Function<MBDMachine, UIElement> center) {
        CENTERS.put(machine, center);
    }

    public static boolean applies(MBDMachine machine, UI template) {
        return MachineNamespaces.covers(machine)
                && Hatches.get(machine.getDefinition().id()) == null
                && (template.selectId(PROGRESS_BAR).findAny().isPresent()
                        || CENTERS.containsKey(machine.getDefinition().id()))
                && template.selectId(KEEP_UI).findAny().isEmpty();
    }

    /** The machine's screen; {@code stylesheets} are those of its MBD2 UI, Fab Core's comes after them. */
    public static UI create(MBDMachine machine, List<Stylesheet> stylesheets) {
        UIElement root = element("fab-machine");
        root.addClass("fab-" + machine.getDefinition().id().getPath().replace('_', '-')); // to style one machine
        MachinePanels.State settings = new MachinePanels.State();
        root.addChildren(element("fab-light-top"), element("fab-light-bottom"));
        root.addChild(header(machine, settings, root));

        UIElement resources = element("fab-resources");
        UIElement inputs = element("fab-inputs");
        UIElement outputs = element("fab-outputs");
        UIElement inputItems = element("fab-items");
        UIElement outputItems = element("fab-items");
        inputs.addChild(inputItems);
        outputs.addChild(outputItems);
        Function<MBDMachine, UIElement> own = CENTERS.get(machine.getDefinition().id());
        UIElement center = own != null ? own.apply(machine) : progress(machine);
        MachineProcess process = new MachineProcess(machine, center);
        List<UIElement> chemicals = new ArrayList<>(); // after the fluids, see MachineProcess

        UIElement fuelSlot = null;
        if (machine.getRecipeType().isRequireFuelForWorking()) {
            UIElement fuel = element("fab-fuel");
            ProgressBar flame = bar("fab-flame");
            flame.bind(DataBindingBuilder.floatValS2C(() -> machine.getRecipeLogic().getFuelProgressPercent()).build());
            fuel.addChild(flame);
            resources.addChild(fuel);
            fuelSlot = fuel;
        }

        int inputSlots = 0;
        int outputSlots = 0;
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (!(trait.getDefinition() instanceof IUIProviderTrait provider)) {
                continue;
            }
            UIElement container = new UIElement().setId(provider.uiId());
            container.addClass("fab-trait");
            provider.createTraitUITemplate(container);
            boolean items = trait.getDefinition() instanceof ItemSlotCapabilityTraitDefinition;
            boolean bar = provider.getTraitUILayoutType() == IUIProviderTrait.TraitUILayoutType.BAR;
            if (fuelSlot != null && items && FUEL.equals(trait.getDefinition().getName())) {
                fuelSlot.addChild(container);
                container.getChildren().forEach(slot -> unstyle(slot, "background"));
                process.input(container, MachineProcess.Kind.FUEL);
            } else if (bar || !(trait.getDefinition() instanceof RecipeCapabilityTraitDefinition)) {
                for (UIElement child : container.getChildren()) {
                    if (child instanceof ProgressBar progress) {
                        restyleBar(progress, kind(trait));
                    }
                }
                resources.addChild(container);
            } else {
                boolean output = ((RecipeCapabilityTraitDefinition) trait.getDefinition()).getRecipeHandlerIO() == IO.OUT;
                if (items) {
                    int count = container.getChildren().size();
                    container.getChildren().forEach(slot -> unstyle(slot, "background"));
                    (output ? outputItems : inputItems).addChildren(container.getChildren().toArray(UIElement[]::new));
                    if (output) {
                        outputSlots += count;
                    } else {
                        inputSlots += count;
                    }
                } else {
                    container.addClass("fab-tanks");
                    MachineProcess.Kind kind = MachineProcess.Kind.of(trait.getDefinition().getClass().getSimpleName());
                    for (UIElement child : container.getChildren()) {
                        restyleTank(child, kind);
                        if (output) {
                            process.output(child, kind);
                        } else {
                            process.input(child, kind);
                        }
                    }
                    if (kind == MachineProcess.Kind.FLUID) {
                        (output ? outputs : inputs).addChild(container);
                    } else {
                        container.addClass(output ? "fab-output" : "fab-input");
                        chemicals.add(container);
                    }
                }
            }
        }
        chemicals.forEach(c -> (c.hasClass("fab-output") ? outputs : inputs).addChild(c));
        columns(inputItems, inputSlots);
        columns(outputItems, outputSlots);
        if (inputSlots > 0) {
            process.input(inputItems, MachineProcess.Kind.ITEM);
        }
        if (outputSlots > 0) {
            process.output(outputItems, MachineProcess.Kind.ITEM);
        }

        UIElement body = element("fab-body");
        if (own == null) {
            body.addChild(process); // first, so the slots and tanks lie over its pipes
        }
        if (!resources.getChildren().isEmpty()) {
            body.addChild(resources);
        }
        body.addChildren(inputs, center, outputs);
        UIElement main = element("fab-main");
        main.addChild(body);
        UIElement footer = element("fab-footer");
        footer.addChildren(info(machine), element("fab-spacer"));
        main.addChildren(footer, element("fab-line"));
        UIElement inventory = element("fab-inventory");
        inventory.addChild(new InventorySlots());
        main.addChild(inventory);
        root.addChild(main);
        if (machine instanceof MBDMultiblockMachine controller) {
            if (own == null) {
                footer.addChild(MachinePanels.lock(machine, settings));
            }
            MachineTabs.add(root, controller, settings);
            root.addChild(settings.element(machine));
        }
        MachineRotation.add(root, machine);
        MachineEnergy.add(root, machine);

        List<Stylesheet> sheets = new ArrayList<>(stylesheets);
        Stylesheet look = StylesheetManager.INSTANCE.getStylesheet(STYLESHEET);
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

    /** {@code root} gets the status as a class too, for the light strips. */
    private static UIElement header(MBDMachine machine, MachinePanels.State settings, UIElement root) {
        UIElement header = element("fab-header");
        header.addChild(new Label().setText(machine.getMachineName()).addClass("fab-title"));
        header.addChild(element("fab-spacer"));

        UIElement status = element("fab-status").setId(FabCore.MOD_ID + ":status");
        status.addChild(element("fab-lamp"));
        Label text = new Label();
        text.bind(DataBindingBuilder.componentS2C(() -> Component.translatable(status(machine).key()))
                .onRemoteSyncReceived(c -> {
                    for (Status s : Status.values()) {
                        status.removeClass(s.name().toLowerCase(Locale.ROOT));
                        root.removeClass(s.name().toLowerCase(Locale.ROOT));
                    }
                    if (c.getContents() instanceof TranslatableContents t) {
                        for (Status s : Status.values()) {
                            if (s.key().equals(t.getKey())) {
                                status.addClass(s.name().toLowerCase(Locale.ROOT));
                                root.addClass(s.name().toLowerCase(Locale.ROOT));
                            }
                        }
                    }
                }).build());
        status.addChild(text);
        // Why the machine waits, as the lamp's tooltip; the label itself is not shown.
        Label reason = new Label();
        show(reason, false);
        reason.bind(DataBindingBuilder.componentS2C(() -> reason(machine))
                .onRemoteSyncReceived(c -> status.style(s -> s.tooltips(c.getString().isEmpty() ? new Component[0] : new Component[]{c})))
                .build());
        status.addChild(reason);
        header.addChild(status);
        if (machine instanceof MBDMultiblockMachine) {
            header.addChild(MachinePanels.power(machine, settings));
        }
        return header;
    }

    /** The texts in the ring of {@link MachineProcess}; a click shows the recipes in EMI, also while the machine is idle. */
    private static UIElement progress(MBDMachine machine) {
        UIElement progress = element("fab-progress");
        progress.addClass("fab-ring-text");
        Label percent = new Label();
        percent.setId(PROGRESS_TEXT);
        percent.addClass("fab-progress-text");
        percent.bind(DataBindingBuilder.componentS2C(() -> progressText(machine)).build());
        Label time = new Label();
        time.addClass("fab-time-text");
        show(time, false);
        time.bind(DataBindingBuilder.componentS2C(() -> timeText(machine))
                .onRemoteSyncReceived(c -> show(time, !c.getString().isEmpty())).build());
        progress.addChildren(percent, time);
        progress.style(s -> s.tooltips(Component.translatable("fabcore.machine.show_recipes")));
        progress.addEventListener(UIEvents.CLICK, e -> {
            if (ModList.get().isLoaded("emi")) {
                dev.fabmods.core.compat.emi.RecipeLookup.show(machine.getRecipeType());
            }
        });
        return progress;
    }

    private static UIElement info(MBDMachine machine) {
        UIElement info = element("fab-info");
        Set<Label> shown = new java.util.HashSet<>();
        show(info, false);
        chip(info, shown, () -> RepeatedColumns.parallelText(machine));
        chip(info, shown, () -> machine instanceof MBDMultiblockMachine c && c.isFormed()
                ? RepeatedColumns.columnsText(machine) : Component.empty());
        chip(info, shown, () -> Overclocking.chip(machine));
        return info;
    }

    /** A chip of the info strip that shows only while its text is not empty; the strip shows while any does. */
    private static void chip(UIElement info, Set<Label> shown, Supplier<Component> text) {
        Label chip = new Label();
        chip.addClass("fab-chip");
        show(chip, false);
        chip.bind(DataBindingBuilder.componentS2C(text).onRemoteSyncReceived(c -> {
            boolean show = !c.getString().isEmpty();
            show(chip, show);
            if (show) {
                shown.add(chip);
            } else {
                shown.remove(chip);
            }
            show(info, !shown.isEmpty());
        }).build());
        info.addChild(chip);
    }

    static Status status(MBDMachine machine) {
        if (machine instanceof MBDMultiblockMachine controller && !controller.isFormed()) {
            return Status.NOT_FORMED;
        }
        if (MachineSettings.isHeld(machine)) {
            return Status.DISABLED;
        }
        RecipeLogic logic = machine.getRecipeLogic();
        if (logic.isWorking()) {
            return Status.WORKING;
        }
        if (logic.isHasNotEnoughEnergy()) {
            return Status.NO_POWER;
        }
        if (logic.isWaiting()) {
            return Status.WAITING;
        }
        return Status.IDLE;
    }

    private static Component reason(MBDMachine machine) {
        RecipeLogic logic = machine.getRecipeLogic();
        return logic.isWaiting() && logic.getWaitingReason() != null ? logic.getWaitingReason() : Component.empty();
    }

    static Component progressText(MBDMachine machine) {
        RecipeLogic logic = machine.getRecipeLogic();
        boolean runs = logic.isWorking() || logic.isWaiting();
        return Component.translatable("fabcore.machine.progress", runs ? Math.round(logic.getProgressPercent() * 100) : 0);
    }

    /** "3.1 s" while a recipe runs; empty while idle and for machines that count strokes. */
    static Component timeText(MBDMachine machine) {
        RecipeLogic logic = machine.getRecipeLogic();
        RepeatedColumns.Settings settings = RepeatedColumns.get(machine.getDefinition().id());
        if (!logic.isWorking() && !logic.isWaiting() || settings != null && settings.strokesPerTurn() > 0) {
            return Component.empty();
        }
        float seconds = Math.max(0, logic.getDuration() - logic.getProgress()) / 20f;
        return Component.translatable("fabcore.machine.time", String.format(Locale.ROOT, "%.1f", seconds));
    }

    static String kind(ITrait trait) {
        String type = trait.getDefinition().getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (type.contains("energy")) {
            return "fab-energy";
        }
        return type.contains("heat") ? "fab-heat" : "fab-other";
    }

    /** A trait's bar in the resources zone: upright and styled by the stylesheet. */
    static void restyleBar(ProgressBar bar, String kind) {
        bar.addClass("fab-bar");
        bar.addClass(kind);
        unstyle(bar, "width", "height");
        bar.progressBarStyle(s -> s.fillDirection(FillDirection.DOWN_TO_UP));
        unstyle(bar.barContainer, "background", "padding-all", "padding-left", "padding-right", "padding-top", "padding-bottom");
        unstyle(bar.bar, "background");
        // The bar is too narrow for its label (such as "70000/100000 FE"), so the label is hidden and is its tooltip.
        bar.addEventListener(UIEvents.MOUSE_ENTER, e -> bar.style(s -> s.tooltips(bar.label.getText())));
        bar.addEventListener(UIEvents.MOUSE_MOVE, e -> bar.style(s -> s.tooltips(bar.label.getText())));
    }

    /** A trait's tank, styled by the stylesheet. */
    static void restyleTank(UIElement tank, MachineProcess.Kind kind) {
        tank.addClass("fab-tank");
        tank.addClass(kind.clazz());
        unstyle(tank, "width", "height", "background", "overlay", "slot-overlay",
                "padding-all", "padding-left", "padding-right", "padding-top", "padding-bottom");
    }

    /** A progress bar whose look comes from the stylesheet, not from its constructor. */
    public static ProgressBar bar(String clazz) {
        ProgressBar bar = new ProgressBar();
        bar.addClass(clazz);
        unstyle(bar, "width", "height");
        unstyle(bar.barContainer, "background", "padding-all", "padding-left", "padding-right", "padding-top", "padding-bottom");
        unstyle(bar.bar, "background");
        return bar;
    }

    /** Item slots in columns: two up to 4 slots, three above (the body is three slots high). */
    static void columns(UIElement items, int slots) {
        int columns = slots <= 2 ? Math.max(slots, 1) : slots <= 4 ? 2 : 3;
        items.lss("width", String.valueOf(columns * 18), StyleOrigin.INLINE);
        for (int i = 0; i < slots - 1 - (slots - 1) % columns; i++) {
            items.getChildren().get(i).addClass("fab-upper-row"); // only the last row has the line in the colour of items
        }
    }

    /** Removes the inline values of these properties, so the stylesheet's apply. */
    static void unstyle(UIElement element, String... properties) {
        Set<String> names = Set.of(properties);
        element.getStyleBag().removeCandidates(slot -> slot.origin() == StyleOrigin.INLINE
                && names.contains(slot.property().name));
    }

    /** Shows or hides an element (by the property {@code display}; LDLib2's setDisplay needs its layout engine's classes). */
    public static void show(UIElement element, boolean shown) {
        element.lss("display", shown ? "flex" : "none", StyleOrigin.INLINE);
    }

    static UIElement element(String clazz) {
        UIElement element = new UIElement();
        element.addClass(clazz);
        return element;
    }
}
