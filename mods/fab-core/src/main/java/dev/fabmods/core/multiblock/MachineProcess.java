package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue;
import com.lowdragmc.lowdraglib2.gui.ui.elements.FluidSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.gui.util.DrawerHelper;
import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * The process of a machine screen, drawn behind its slots and tanks: a ring that fills with the progress, and a pipe from
 * every input to the ring and from the ring to every output, in the colour of what flows through it. Pipes the running
 * recipe uses are lit, the others are dark.
 * <p>
 * It finds the ends of the pipes where the layout put the slots and tanks, so it fits every machine. Inputs run below the
 * slots, one line for each kind; the leftmost kind runs lowest, so no lines cross. This expects the order of
 * {@link Kind} from left to right.
 */
public final class MachineProcess extends UIElement {
    /** What flows through a pipe. */
    enum Kind {
        FUEL(0xFFDB7A1D, 0xFFFFC27A, 0xFF6B3410), ITEM(0xFF9B5DE5, 0xFFC9A2F5, 0xFF4A3570), FLUID(0xFF36C3D3, 0xFF8EE9F3, 0xFF1F5A66),
        CHEMICAL(0xFFE3C63A, 0xFFFFF09A, 0xFF665A1C), OTHER(0xFF8D8F98, 0xFFC9CAD1, 0xFF4C4850);

        final int color;
        final int bright;
        final int dark;

        Kind(int color, int bright, int dark) {
            this.color = color;
            this.bright = bright;
            this.dark = dark;
        }

        String clazz() {
            return "fab-kind-" + name().toLowerCase(Locale.ROOT);
        }

        /** The kind with this word in the name of a class of MBD2, such as FluidTankCapabilityTraitDefinition. */
        static Kind of(String className) {
            String name = className.toLowerCase(Locale.ROOT);
            return name.contains("item") ? ITEM : name.contains("fluid") ? FLUID : name.contains("chemical") ? CHEMICAL : OTHER;
        }
    }

    /** A slot, a group of slots or a tank a pipe starts or ends at. */
    private record Vessel(UIElement element, Kind kind) {
        boolean filled() {
            return holds(element);
        }
    }

    private record Point(int x, int y, boolean lit) {
    }

    private static final int OUTLINE = 0xFF141418;
    private static final int PIPE_OFF = 0xFF3C3840;
    /** Radius of the ring with its bezel, and the height of its centre in the zone. */
    private static final int RADIUS = 27;
    private static final int CENTER_Y = 27;
    /** Height of the highest line of the inputs, below the tanks, and the distance of two lines. */
    static final int LINES_Y = 58;
    static final int LINE_STEP = 6;
    private static final int SEGMENTS = 24;

    private static final List<Function<UIElement, Boolean>> CONTENT_CHECKS = new CopyOnWriteArrayList<>();

    /** Horizontal runs of pixels: x, y, width, relative to the centre of the ring. */
    private static final Map<Integer, List<int[]>> BEZEL = bezel();
    private static final List<List<int[]>> RING = ring();

    private final List<Vessel> inputs = new ArrayList<>();
    private final List<Vessel> outputs = new ArrayList<>();
    private final UIElement center;
    private final boolean page;
    private CompoundTag state = new CompoundTag();

    /** How long the ring of a recipe page takes to fill, in milliseconds. */
    private static final long PAGE_CYCLE = 4000;

    /**
     * The process of a recipe page ({@link RecipePages}): it runs forever, with the pipes of the recipe lit.
     * {@code fuel}: whether the machine burns fuel for it.
     */
    MachineProcess(MBDRecipe recipe, boolean fuel, UIElement center) {
        this.center = center;
        this.page = true;
        addClass("fab-process");
        state.putInt("in", kinds(recipe.inputs) | (fuel ? 1 << Kind.FUEL.ordinal() : 0));
        state.putInt("out", kinds(recipe.outputs));
    }

    /** {@code center}: the element in whose middle the ring is. */
    MachineProcess(MBDMachine machine, UIElement center) {
        this.center = center;
        this.page = false;
        addClass("fab-process");
        BindableValue<Tag> value = new BindableValue<>();
        MachineScreens.show(value, false);
        value.bind(DataBindingBuilder.tagS2C(() -> data(machine)).onRemoteSyncReceived(tag -> {
            if (tag instanceof CompoundTag compound) {
                state = compound;
            }
        }).build());
        addChild(value);
    }

    /**
     * Adds a way to see whether a slot of an optional mod's kind holds something: it returns null for elements it does
     * not know.
     */
    public static void addContentCheck(Function<UIElement, Boolean> check) {
        CONTENT_CHECKS.add(check);
    }

    void input(UIElement element, Kind kind) {
        inputs.add(new Vessel(element, kind));
    }

    void output(UIElement element, Kind kind) {
        outputs.add(new Vessel(element, kind));
    }

    // ---------------------------------------------------------------- server

    /** Progress, whether it runs, and the kinds the recipe takes and gives, as bits of {@link Kind}. */
    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = new CompoundTag();
        RecipeLogic logic = machine.getRecipeLogic();
        if (logic.isWorking() || logic.isWaiting()) {
            tag.putFloat("progress", logic.getProgressPercent());
        }
        MBDRecipe recipe = logic.getLastRecipe();
        if (logic.isWorking() && recipe != null) {
            tag.putInt("in", kinds(recipe.inputs) | (machine.getRecipeType().isRequireFuelForWorking() ? 1 << Kind.FUEL.ordinal() : 0));
            tag.putInt("out", kinds(recipe.outputs));
        }
        return tag;
    }

    private static int kinds(Map<RecipeCapability<?>, List<Content>> contents) {
        int kinds = 0;
        for (var entry : contents.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                kinds |= 1 << Kind.of(entry.getKey().name).ordinal();
            }
        }
        return kinds;
    }

    // ---------------------------------------------------------------- client

    private static boolean holds(UIElement element) {
        if (element instanceof ItemSlot slot) {
            return !slot.getValue().isEmpty();
        }
        if (element instanceof FluidSlot slot) {
            return !slot.getValue().isEmpty();
        }
        for (var check : CONTENT_CHECKS) {
            Boolean holds = check.apply(element);
            if (holds != null) {
                return holds;
            }
        }
        return element.getChildren().stream().anyMatch(MachineProcess::holds);
    }

    @Override
    public void drawBackgroundAdditional(GUIContext context) {
        super.drawBackgroundAdditional(context);
        int cx = Math.round(center.getPositionX() + center.getSizeWidth() / 2 - getPositionX());
        drawInputs(context, cx);
        drawOutputs(context, cx);
        BEZEL.forEach((color, runs) -> runs.forEach(r -> rect(context, cx + r[0], CENTER_Y + r[1], r[2], 1, color)));
        float progress = page ? Util.getMillis() % PAGE_CYCLE / (float) PAGE_CYCLE : state.getFloat("progress");
        int lit = Math.round(progress * SEGMENTS);
        for (int i = 0; i < SEGMENTS; i++) {
            int color = i < lit ? 0xFFEE8526 : 0xFF2A2320;
            RING.get(i).forEach(r -> rect(context, cx + r[0], CENTER_Y + r[1], r[2], 1, color));
        }
    }

    /** The ends of the pipes at these vessels by kind, from left to right; lit where the recipe takes from or gives to. */
    private Map<Kind, List<Point>> points(List<Vessel> vessels, int kinds) {
        Map<Kind, List<Point>> points = new EnumMap<>(Kind.class);
        for (Kind kind : Kind.values()) {
            List<Vessel> same = vessels.stream().filter(v -> v.kind() == kind && v.element().getSizeWidth() > 0).toList();
            boolean used = (kinds & 1 << kind.ordinal()) != 0;
            boolean noneFilled = same.stream().noneMatch(Vessel::filled);
            for (Vessel v : same) {
                UIElement e = v.element();
                int x = Math.round(e.getPositionX() - getPositionX() + Math.min(e.getSizeWidth(), 18) / 2) - 1;
                int y = Math.round(e.getPositionY() - getPositionY() + e.getSizeHeight()) - 2;
                points.computeIfAbsent(kind, k -> new ArrayList<>()).add(new Point(x, y, used && (noneFilled || v.filled())));
            }
        }
        return points;
    }

    private void drawInputs(GUIContext context, int cx) {
        List<Map.Entry<Kind, List<Point>>> groups = List.copyOf(points(inputs, state.getInt("in")).entrySet());
        int n = groups.size();
        for (int i = 0; i < n; i++) {
            Kind kind = groups.get(i).getKey();
            List<Point> points = groups.get(i).getValue();
            int line = LINES_Y + (n - 1 - i) * LINE_STEP;
            int end = cx - 1 - (n - 1 - i) * 8 + (n - 1) * 4;
            Point left = points.getFirst();
            for (Point p : points) {
                if (!p.lit()) {
                    pipe(context, kind, false, p.x(), p.y(), p.x(), line);
                }
            }
            Point first = points.stream().filter(Point::lit).findFirst().orElse(left);
            if (first != left) {
                pipe(context, kind, false, left.x(), line, first.x(), line);
            }
            for (Point p : points) {
                if (p.lit() && p != first) {
                    pipe(context, kind, true, p.x(), p.y(), p.x(), line);
                }
            }
            pipe(context, kind, first.lit(), first.x(), first.y(), first.x(), line, end, line, end, CENTER_Y + RADIUS - 7);
        }
    }

    /** The first kind goes to the right, the others below the slots like the inputs. */
    private void drawOutputs(GUIContext context, int cx) {
        List<Map.Entry<Kind, List<Point>>> groups = List.copyOf(points(outputs, state.getInt("out")).entrySet());
        for (int i = 0; i < groups.size(); i++) {
            Kind kind = groups.get(i).getKey();
            List<Point> points = groups.get(i).getValue();
            boolean lit = points.stream().anyMatch(Point::lit);
            if (i == 0) {
                Point p = points.getFirst();
                int y = CENTER_Y - 2;
                if (p.y() + 3 < y) { // a single row of slots ends above the pipe
                    pipe(context, kind, lit, cx + RADIUS, y, p.x(), y, p.x(), p.y());
                } else {
                    pipe(context, kind, lit, cx + RADIUS, y, p.x() - 7, y);
                }
                continue;
            }
            int line = LINES_Y + (i - 1) * LINE_STEP;
            int start = cx + 15 - (i - 1) * 8;
            for (Point p : points) {
                if (!p.lit()) {
                    pipe(context, kind, false, start, CENTER_Y + 19, start, line, p.x(), line, p.x(), p.y());
                }
            }
            for (Point p : points) {
                if (p.lit()) {
                    pipe(context, kind, true, start, CENTER_Y + 19, start, line, p.x(), line, p.x(), p.y());
                }
            }
        }
    }

    /** A pipe through these points (x, y, ...), each part horizontal or vertical; dashes run along a lit one. */
    private void pipe(GUIContext context, Kind kind, boolean lit, int... p) {
        for (int i = 0; i + 3 < p.length; i += 2) {
            rect(context, Math.min(p[i], p[i + 2]) - 1, Math.min(p[i + 1], p[i + 3]) - 1,
                    Math.abs(p[i + 2] - p[i]) + 5, Math.abs(p[i + 3] - p[i + 1]) + 5, OUTLINE);
        }
        for (int i = 0; i + 3 < p.length; i += 2) {
            rect(context, Math.min(p[i], p[i + 2]), Math.min(p[i + 1], p[i + 3]),
                    Math.abs(p[i + 2] - p[i]) + 3, Math.abs(p[i + 3] - p[i + 1]) + 3, lit ? kind.dark : PIPE_OFF);
        }
        if (!lit) {
            return;
        }
        int phase = (int) (Util.getMillis() / 100 % 6);
        for (int i = 0; i + 3 < p.length; i += 2) {
            boolean vertical = p[i] == p[i + 2];
            int length = vertical ? p[i + 3] - p[i + 1] : p[i + 2] - p[i];
            int direction = Integer.signum(length);
            for (int d = phase; d < Math.abs(length) - 1; d += 6) {
                int x = vertical ? p[i] + 1 : p[i] + direction * d;
                int y = vertical ? p[i + 1] + direction * d : p[i + 1] + 1;
                rect(context, x, y, vertical ? 1 : 3, vertical ? 3 : 1, kind.bright);
            }
        }
    }

    private void rect(GUIContext context, int x, int y, int width, int height, int color) {
        DrawerHelper.drawSolidRect(context.graphics, getPositionX() + x, getPositionY() + y, width, height, color);
    }

    // ---------------------------------------------------------------- the pixels of the ring

    private static Map<Integer, List<int[]>> bezel() {
        Map<Integer, List<int[]>> bezel = new java.util.LinkedHashMap<>();
        for (int y = -RADIUS - 1; y <= RADIUS + 1; y++) {
            for (int x = -RADIUS - 1; x <= RADIUS + 1; x++) {
                double d = Math.hypot(x, y);
                if (d <= RADIUS + 1.3) {
                    int color = d > RADIUS + 0.3 || d <= RADIUS - 1.5 ? OUTLINE : y < -Math.abs(x) * 0.3 ? 0xFF5C5C64 : 0xFF4C4850;
                    add(bezel.computeIfAbsent(color, c -> new ArrayList<>()), x, y);
                }
            }
        }
        return bezel;
    }

    private static List<List<int[]>> ring() {
        List<List<int[]>> ring = new ArrayList<>();
        for (int i = 0; i < SEGMENTS; i++) {
            ring.add(new ArrayList<>());
        }
        int radius = RADIUS - 4;
        double span = 360.0 / SEGMENTS;
        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                double d = Math.hypot(x, y);
                double angle = (Math.toDegrees(Math.atan2(y, x)) + 90 + 360) % 360; // clockwise from the top
                if (d > radius - 5 && d <= radius + 0.3 && angle % span >= span * 0.22) {
                    add(ring.get((int) (angle / span)), x, y);
                }
            }
        }
        return ring;
    }

    private static void add(List<int[]> runs, int x, int y) {
        int[] last = runs.isEmpty() ? null : runs.getLast();
        if (last != null && last[1] == y && last[0] + last[2] == x) {
            last[2]++;
        } else {
            runs.add(new int[]{x, y, 1});
        }
    }
}
