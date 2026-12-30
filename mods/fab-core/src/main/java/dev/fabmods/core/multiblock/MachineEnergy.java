package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The Energy view of a machine screen, for machines that take or make FE: the current use (or, of a generator such as the
 * Jumbo Dynamo, the output), its peak, how full the storages are, what overclocking makes of it, and a bar graph of it over
 * the last 30 seconds, 2 or 10 minutes.
 * <p>
 * The server measures the use: every tick, while a recipe runs, the FE of its per-tick energy inputs (energy taken
 * once is spread over the recipe's duration), and keeps one average per second for the last 10 minutes. It sends the
 * current use and the bars of all three ranges as one tag, so switching the range needs no request to the server.
 */
public final class MachineEnergy {
    /** The ranges of the graph, in seconds. */
    public enum Range {
        S30(30, "30s"), M2(120, "2m"), M10(600, "10m");

        final int seconds;
        final String label;

        Range(int seconds, String label) {
            this.seconds = seconds;
            this.label = label;
        }
    }

    /** Bars of the graph; each is the average of seconds / BARS seconds. */
    public static final int BARS = 30;
    /** Lines across the graph; the first, the middle and the last have a number. */
    private static final int GRID_LINES = 5;
    static final int HISTORY = 600;

    /** One average per second, oldest first in the ring from {@code next}. */
    public static final class History {
        final int[] seconds = new int[HISTORY];
        int next;
        int filled;
        long sum;
        int ticks;
        int current;

        public void tick(int use) {
            current = use;
            sum += use;
            if (++ticks == 20) {
                seconds[next] = (int) (sum / 20);
                next = (next + 1) % HISTORY;
                filled = Math.min(filled + 1, HISTORY);
                sum = 0;
                ticks = 0;
            }
        }

        /** The last n seconds, oldest first; seconds not measured yet are 0. */
        int[] last(int n) {
            int[] out = new int[n];
            for (int i = 0; i < Math.min(n, filled); i++) {
                out[n - 1 - i] = seconds[Math.floorMod(next - 1 - i, HISTORY)];
            }
            return out;
        }

        /** BARS averages over the range, oldest first. */
        public int[] bars(Range range) {
            int[] last = last(range.seconds);
            int per = range.seconds / BARS;
            int[] bars = new int[BARS];
            for (int b = 0; b < BARS; b++) {
                long s = 0;
                for (int i = 0; i < per; i++) {
                    s += last[b * per + i];
                }
                bars[b] = (int) (s / per);
            }
            return bars;
        }
    }

    private static final Map<MBDMachine, History> HISTORIES = Collections.synchronizedMap(new WeakHashMap<>());

    private MachineEnergy() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, MachineEnergy::onTick);
    }

    private static void onTick(MachineTickEvent event) {
        MBDMachine machine = event.getMachine();
        if (machine.getLevel() == null || machine.getLevel().isClientSide()
                || !MachineNamespaces.covers(machine) || !takesEnergy(machine) && !makesEnergy(machine)) {
            return;
        }
        HISTORIES.computeIfAbsent(machine, m -> new History()).tick(takesEnergy(machine) ? use(machine) : made(machine));
    }

    /** Whether the machine has an FE storage that recipes take from. */
    public static boolean takesEnergy(MBDMachine machine) {
        return hasEnergy(machine, IO.IN);
    }

    /** Whether the machine has an FE storage that recipes give to. */
    public static boolean makesEnergy(MBDMachine machine) {
        return hasEnergy(machine, IO.OUT);
    }

    private static boolean hasEnergy(MBDMachine machine, IO io) {
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait instanceof ForgeEnergyCapabilityTrait energy
                    && energy.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == io)) {
                return true;
            }
        }
        return false;
    }

    /** FE per tick the running recipe takes; 0 while none runs. */
    public static int use(MBDMachine machine) {
        return perTick(machine, IO.IN);
    }

    /** FE per tick the running recipe gives; 0 while none runs. */
    public static int made(MBDMachine machine) {
        return perTick(machine, IO.OUT);
    }

    private static int perTick(MBDMachine machine, IO io) {
        RecipeLogic logic = machine.getRecipeLogic();
        MBDRecipe recipe = logic.getLastRecipe();
        if (!logic.isWorking() || recipe == null) {
            return 0;
        }
        List<Content> contents = (io == IO.IN ? recipe.inputs : recipe.outputs).get(ForgeEnergyRecipeCapability.CAP);
        if (contents == null) {
            return 0;
        }
        long use = 0;
        for (Content c : contents) {
            int fe = ForgeEnergyRecipeCapability.CAP.of(c.content);
            use += c.perTick ? fe : fe / Math.max(1, recipe.duration);
        }
        return (int) Math.min(Integer.MAX_VALUE, use);
    }

    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = new CompoundTag();
        History history = HISTORIES.get(machine);
        tag.putInt("current", history == null ? 0 : history.current);
        for (Range range : Range.values()) {
            tag.putIntArray(range.name(), history == null ? new int[BARS] : history.bars(range));
        }
        long stored = 0;
        long capacity = 0;
        List<ITrait> traits = new ArrayList<>(machine.getAdditionalTraits());
        if (machine instanceof MBDMultiblockMachine controller && controller.isFormed()) {
            for (IMultiPart part : controller.getParts()) {
                if (part instanceof MBDMachine hatch) {
                    traits.addAll(hatch.getAdditionalTraits());
                }
            }
        }
        for (ITrait trait : traits) {
            if (trait instanceof ForgeEnergyCapabilityTrait energy) {
                stored += energy.storage.getEnergyStored();
                capacity += energy.storage.getMaxEnergyStored();
            }
        }
        tag.putLong("stored", stored);
        tag.putLong("capacity", capacity);
        tag.put("overclocking", Overclocking.data(machine));
        return tag;
    }

    static String fe(long amount) {
        return NumberFormat.getIntegerInstance(Locale.ROOT).format(amount);
    }

    /** Adds the Energy tab to the screen of a machine that takes or makes FE. */
    static void add(UIElement root, MBDMachine machine) {
        if (!takesEnergy(machine) && !makesEnergy(machine)) {
            return;
        }
        boolean takes = takesEnergy(machine);
        graphView(root, "fabcore:energy_tab", "fabcore.machine.tab.energy", "fab-type-energy", () -> data(machine), List.of(
                new Stat(takes ? "fabcore.machine.energy.using" : "fabcore.machine.energy.making", "FE/t",
                        (tag, values) -> fe(tag.getInt("current")), null),
                new Stat("fabcore.machine.energy.peak", "FE/t", (tag, values) -> fe(max(values)), null),
                new Stat("fabcore.machine.energy.stored", "", (tag, values) -> Math.round(100 * stored(tag)) + "%", MachineEnergy::stored)),
                takes && machine instanceof MBDMultiblockMachine ? overclocking(machine.getLevel().registryAccess()) : null,
                takes ? "fabcore.machine.energy.graph.using" : "fabcore.machine.energy.graph.making");
    }

    private static double stored(CompoundTag tag) {
        return (double) tag.getLong("stored") / Math.max(1, tag.getLong("capacity"));
    }

    static int max(int[] values) {
        int max = 0;
        for (int v : values) {
            max = Math.max(max, v);
        }
        return max;
    }

    /**
     * A small card with one value.
     *
     * @param value from the tag of the server and the bars of the selected range
     * @param part  how full the line below the value is, or null for no line
     */
    record Stat(String label, String unit, BiFunction<CompoundTag, int[], String> value, ToDoubleFunction<CompoundTag> part) {
    }

    /** An element that shows something of the tag the server sends. */
    record Part(UIElement element, Consumer<CompoundTag> update) {
    }

    /** The circuits of the Overclocking Hatch, and how the use now comes about; hidden without circuits. */
    private static Part overclocking(HolderLookup.Provider registries) {
        UIElement card = MachineScreens.element("fab-card");
        card.addClass("fab-overclocking-card");
        card.addClass("fab-type-overclocking");
        MachineScreens.show(card, false);
        UIElement slot = MachineScreens.element("fab-overclocking-slot");
        Label speed = label("fab-good");
        Label power = label("fab-bad");
        UIElement top = MachineScreens.element("fab-card-row");
        top.addChildren(new Label().setText(Component.translatable("fabcore.hatch.type.overclocking")), MachineScreens.element("fab-spacer"),
                speed, power);
        Label use = label("fab-dim");
        UIElement text = MachineScreens.element("fab-card-text");
        text.addChildren(top, use);
        card.addChildren(MachineScreens.element("fab-stripe"), slot, text);
        CompoundTag[] last = {new CompoundTag()};
        return new Part(card, tag -> {
            CompoundTag data = tag.getCompound("overclocking");
            if (data.equals(last[0])) {
                return;
            }
            last[0] = data;
            MachineScreens.show(card, !data.isEmpty());
            if (data.isEmpty()) {
                return;
            }
            ItemStack stack = ItemStack.parseOptional(registries, data.getCompound("item"));
            slot.clearAllChildren();
            slot.addChild(new HatchCards.Icon(stack, stack.getCount()));
            speed.setText(Component.translatable("fabcore.machine.overclock.speed", data.getString("speed")));
            power.setText(Component.translatable("fabcore.machine.overclock.power", data.getString("power")));
            boolean problem = data.contains("problem");
            MachineTabs.setClass(use, "fab-bad", problem);
            int base = data.getInt("base");
            int parallel = data.getInt("parallel");
            use.setText(problem ? Component.Serializer.fromJson(data.getString("problem"), registries)
                    : base == 0 ? Component.translatable("fabcore.machine.overclock.idle")
                    : parallel > 1 ? Component.translatable("fabcore.machine.overclock.use.parallel", fe(base), data.getString("power"), parallel,
                            fe(tag.getInt("current")))
                    : Component.translatable("fabcore.machine.overclock.use", fe(base), data.getString("power"), fe(tag.getInt("current"))));
        });
    }

    private static Label label(String clazz) {
        Label label = new Label();
        label.setText(Component.empty());
        label.addClass(clazz);
        return label;
    }

    /** The smallest round number that is not below the value: the top of the graph. */
    static int top(int value) {
        long unit = 1;
        while (unit * 10 < value) {
            unit *= 10;
        }
        for (int step : new int[]{1, 2, 4, 6, 8, 10}) {
            if (step * unit >= value) {
                return (int) Math.min(Integer.MAX_VALUE, Math.max(4, step * unit));
            }
        }
        return value;
    }

    /**
     * Adds a tab whose view has values and a bar graph of the last 30 s, 2 or 10 min with buttons for the range. The server
     * sends {@code data}: the tag has an int array per {@link Range} (the bars) and whatever the values read.
     *
     * @param kind  the class that gives the view its colour, such as {@code fab-type-energy}
     * @param extra an element between the values and the graph, or null
     */
    static void graphView(UIElement root, String id, String titleKey, String kind, Supplier<CompoundTag> data, List<Stat> stats,
            Part extra, String graphTitleKey) {
        UIElement view = MachineTabs.view(root, id, Component.translatable(titleKey));
        view.addClass("fab-graph-view");
        view.addClass(kind);
        List<Label> values = new ArrayList<>();
        List<UIElement> fills = new ArrayList<>();
        UIElement cards = MachineScreens.element("fab-stats");
        for (Stat stat : stats) {
            UIElement card = MachineScreens.element("fab-stat");
            Label name = label("fab-dim");
            name.setText(Component.translatable(stat.label()));
            Label value = label("fab-stat-value");
            values.add(value);
            UIElement row = MachineScreens.element("fab-stat-row");
            row.addChildren(value, label("fab-dim").setText(stat.unit()));
            card.addChildren(MachineScreens.element("fab-stripe"), name, row);
            UIElement fill = MachineScreens.element("fab-meter-fill");
            fills.add(fill);
            if (stat.part() != null) {
                UIElement meter = MachineScreens.element("fab-meter");
                meter.addChild(fill);
                card.addChild(meter);
            }
            cards.addChild(card);
        }
        view.addChild(cards);
        if (extra != null) {
            view.addChild(extra.element());
        }

        UIElement head = MachineScreens.element("fab-graph-head");
        head.addChildren(new Label().setText(Component.translatable(graphTitleKey)), MachineScreens.element("fab-spacer"));
        UIElement graph = MachineScreens.element("fab-graph");
        UIElement axis = MachineScreens.element("fab-graph-axis");
        Label[] numbers = {label("fab-dim"), label("fab-dim"), label("fab-dim")};
        axis.addChildren(numbers);
        UIElement right = MachineScreens.element("fab-graph-right");
        UIElement plot = MachineScreens.element("fab-graph-plot");
        for (int i = 0; i < GRID_LINES; i++) {
            UIElement line = MachineScreens.element("fab-graph-line");
            line.lss("top", 100 * i / (GRID_LINES - 1) + "%", StyleOrigin.INLINE);
            plot.addChild(line);
        }
        UIElement[] bars = new UIElement[BARS];
        for (int i = 0; i < BARS; i++) {
            bars[i] = MachineScreens.element("fab-graph-bar");
            bars[i].lss("height", "0", StyleOrigin.INLINE);
            plot.addChild(bars[i]);
        }
        UIElement times = MachineScreens.element("fab-graph-times");
        Label since = label("fab-dim");
        times.addChildren(since, MachineScreens.element("fab-spacer"), label("fab-dim").setText(Component.translatable("fabcore.machine.graph.now")));
        right.addChildren(plot, times);
        graph.addChildren(axis, right);

        Range[] selected = {Range.S30};
        CompoundTag[] last = {new CompoundTag()};
        Button[] buttons = new Button[Range.values().length];
        Runnable redraw = () -> {
            CompoundTag tag = last[0];
            int[] heights = tag.getIntArray(selected[0].name());
            for (int i = 0; i < stats.size(); i++) {
                Stat stat = stats.get(i);
                values.get(i).setText(stat.value().apply(tag, heights));
                if (stat.part() != null) {
                    double part = Math.clamp(stat.part().applyAsDouble(tag), 0, 1);
                    fills.get(i).lss("width", String.format(Locale.ROOT, "%.1f%%", part * 100), StyleOrigin.INLINE);
                }
            }
            if (extra != null) {
                extra.update().accept(tag);
            }
            int top = top(max(heights));
            for (int i = 0; i < numbers.length; i++) {
                numbers[i].setText(fe((long) top * (numbers.length - 1 - i) / (numbers.length - 1)));
            }
            for (int i = 0; i < BARS; i++) {
                int v = i < heights.length ? heights[i] : 0;
                bars[i].lss("height", String.format(Locale.ROOT, "%.1f%%", v == 0 ? 0 : Math.max(2, 100.0 * v / top)), StyleOrigin.INLINE);
            }
            since.setText("-" + selected[0].label);
            for (Range r : Range.values()) {
                MachineTabs.setClass(buttons[r.ordinal()], "fab-selected", r == selected[0]);
            }
        };
        for (Range r : Range.values()) {
            Button button = new Button();
            button.setText(r.label);
            button.addClass("fab-range");
            button.setOnClick(e -> {
                selected[0] = r;
                redraw.run();
            });
            buttons[r.ordinal()] = button;
            head.addChild(button);
        }
        BindableValue<Tag> bound = new BindableValue<>();
        MachineScreens.show(bound, false);
        bound.bind(DataBindingBuilder.tagS2C(data::get).onRemoteSyncReceived(tag -> {
            if (tag instanceof CompoundTag compound) {
                last[0] = compound;
                redraw.run();
            }
        }).build());
        view.addChildren(head, graph, bound);
    }
}
