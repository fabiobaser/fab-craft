package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import dev.fabmods.core.FabCore;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The energy panel of a machine screen, for machines that take or make FE: a tab at the bottom left of the screen whose
 * handle tells the current use (or, of a generator such as the Jumbo Dynamo, the output), and which folds out a bar
 * graph of it over the last 30 seconds, 2 or 10 minutes.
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
    /** Height of the graph in GUI pixels, as in the stylesheet ({@code fab-graph}). */
    static final int GRAPH_HEIGHT = 36;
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
        return tag;
    }

    static String fe(long amount) {
        return NumberFormat.getIntegerInstance(Locale.ROOT).format(amount);
    }


    /** Adds the energy tab (bottom left) to the screen of a machine that takes or makes FE. */
    static void add(UIElement root, MBDMachine machine) {
        if (!takesEnergy(machine) && !makesEnergy(machine)) {
            return;
        }
        String now = takesEnergy(machine) ? "fabcore.machine.energy.using" : "fabcore.machine.energy.making";
        graphTab(root, "fabcore:energy_tab", "fabcore.machine.tab.energy", "fab-energy-handle", "fab-energy-panel", null,
                () -> data(machine), List.of(
                        (tag, values) -> Component.translatable(now, fe(tag.getInt("current"))),
                        (tag, values) -> Component.translatable("fabcore.machine.energy.peak", fe(max(values)))),
                tag -> Component.translatable(now, fe(tag.getInt("current"))));
    }

    static int max(int[] values) {
        int max = 0;
        for (int v : values) {
            max = Math.max(max, v);
        }
        return max;
    }

    /**
     * A tab on the left of the screen with text lines, a bar graph of the last 30 s, 2 or 10 min and the buttons for
     * the range. The server sends {@code data}: the tag has an int array per {@link Range} (the bars) and whatever the
     * lines read. Tabs of the same strip are stacked from the bottom, so the one added first lies on top.
     *
     * @param extra a class of the graph's bars, or null
     * @param lines the text lines, from the tag and the bars of the selected range
     * @param tooltip the text the handle shows besides the title
     */
    static void graphTab(UIElement root, String id, String titleKey, String handleClass, String panelClass, String extra,
            java.util.function.Supplier<CompoundTag> data, List<java.util.function.BiFunction<CompoundTag, int[], Component>> lines,
            java.util.function.Function<CompoundTag, Component> tooltip) {
        UIElement strip = MachineTabs.strip(root, "fab-tabs-left");
        Component title = Component.translatable(titleKey);
        UIElement tab = MachineTabs.tab(id, title, handleClass, true);
        UIElement handle = tab.getChildren().stream().filter(c -> c.hasClass("fab-tab-handle")).findFirst().orElseThrow();
        UIElement panel = tab.getChildren().stream().filter(c -> c.hasClass("fab-tab-panel")).findFirst().orElseThrow();
        panel.addClass(panelClass);
        panel.addChild(new Label().setText(title).addClass("fab-tab-title"));
        List<Label> labels = new java.util.ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Label line = new Label();
            line.addClass("fab-graph-line");
            labels.add(line);
            panel.addChild(line);
        }
        UIElement graph = new UIElement();
        graph.addClass("fab-graph");
        UIElement[] bars = new UIElement[BARS];
        for (int i = 0; i < BARS; i++) {
            bars[i] = new UIElement();
            bars[i].addClass("fab-graph-bar");
            if (extra != null) {
                bars[i].addClass(extra);
            }
            bars[i].lss("height", "0", StyleOrigin.INLINE);
            graph.addChild(bars[i]);
        }
        UIElement ranges = new UIElement();
        ranges.addClass("fab-ranges");
        Range[] selected = {Range.S30};
        CompoundTag[] last = {new CompoundTag()};
        Button[] buttons = new Button[Range.values().length];
        Runnable redraw = () -> {
            CompoundTag tag = last[0];
            handle.style(s -> s.tooltips(title, tooltip.apply(tag)));
            int[] values = tag.getIntArray(selected[0].name());
            int max = max(values);
            for (int i = 0; i < lines.size(); i++) {
                labels.get(i).setText(lines.get(i).apply(tag, values));
            }
            for (int i = 0; i < BARS; i++) {
                int v = i < values.length ? values[i] : 0;
                int h = max == 0 ? 0 : Math.max(v > 0 ? 1 : 0, Math.round((float) v / max * GRAPH_HEIGHT));
                bars[i].lss("height", String.valueOf(h), StyleOrigin.INLINE);
            }
            for (Range r : Range.values()) {
                if (r == selected[0]) {
                    buttons[r.ordinal()].addClass("fab-selected");
                } else {
                    buttons[r.ordinal()].removeClass("fab-selected");
                }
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
            ranges.addChild(button);
        }
        BindableValue<Tag> bound = new BindableValue<>();
        MachineScreens.show(bound, false);
        bound.bind(DataBindingBuilder.tagS2C(data::get).onRemoteSyncReceived(tag -> {
            if (tag instanceof CompoundTag compound) {
                last[0] = compound;
                redraw.run();
            }
        }).build());
        panel.addChildren(graph, ranges, bound);
        strip.addChild(tab);
    }
}
