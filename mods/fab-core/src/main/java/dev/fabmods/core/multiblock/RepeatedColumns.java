package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.ContentModifier;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineOnRecipeWorkingEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineRecipeModifyEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureFormedEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureInvalidEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUIEvent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * Multiblocks whose middle column is a repeated aisle of the MBD2 pattern, such as the Stamp Mill.
 *
 * <p>MBD2 does not store how often an aisle matched. After forming, this measures the width of the structure across
 * its front, and writes the number of repeated columns into the controller's custom data, which MBD2 saves and syncs
 * to the client. {@code RepeatingGeckolibRenderer} draws the repeated bone that many times.
 *
 * <p>Which machines this applies to, and how, is data: {@code data/<namespace>/repeated_columns/<name>.json}, so a
 * modpack can change it.
 */
public final class RepeatedColumns {
    /** The key in a machine's custom data under which Fab Core keeps its values. */
    public static final String DATA_KEY = FabCore.MOD_ID;
    public static final String COLUMNS = "columns";
    public static final String RPM = "rpm";
    /** IDs of labels in a machine UI that Fab Core fills with the number of parallel recipes and of columns. */
    public static final String PARALLEL_LABEL = FabCore.MOD_ID + ":parallel";
    public static final String COLUMNS_LABEL = FabCore.MOD_ID + ":columns";

    /**
     * The settings for one machine.
     *
     * @param machine               the machine definition's ID
     * @param fixedColumns          columns that are not repeated (the frames), subtracted from the width
     * @param stressPerRpmPerColumn Create stress per RPM that each repeated column puts on the network; 0 for none
     * @param parallelPerColumn     recipes each repeated column runs at once; 0 leaves parallel recipes to MBD2
     * @param strokesPerTurn        strokes each column makes per turn of the Create input; above 0, a recipe's duration
     *                              is a number of strokes and the recipe is as fast as the input turns. 0: ticks
     */
    public record Settings(ResourceLocation machine, int fixedColumns, float stressPerRpmPerColumn,
            int parallelPerColumn, float strokesPerTurn) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Settings::machine),
                Codec.INT.optionalFieldOf("fixed_columns", 2).forGetter(Settings::fixedColumns),
                Codec.FLOAT.optionalFieldOf("stress_per_rpm_per_column", 0f).forGetter(Settings::stressPerRpmPerColumn),
                Codec.INT.optionalFieldOf("parallel_per_column", 0).forGetter(Settings::parallelPerColumn),
                Codec.FLOAT.optionalFieldOf("strokes_per_turn", 0f).forGetter(Settings::strokesPerTurn)
        ).apply(i, Settings::new));
    }

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<ResourceLocation, Settings> settings = Map.of();

    private RepeatedColumns() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        NeoForge.EVENT_BUS.addListener(MachineStructureFormedEvent.class, RepeatedColumns::onFormed);
        NeoForge.EVENT_BUS.addListener(MachineStructureInvalidEvent.class, RepeatedColumns::onInvalid);
        NeoForge.EVENT_BUS.addListener(MachineRecipeModifyEvent.After.class, RepeatedColumns::onRecipeModified);
        NeoForge.EVENT_BUS.addListener(MachineUIEvent.class, RepeatedColumns::onUI);
        NeoForge.EVENT_BUS.addListener(MachineOnRecipeWorkingEvent.class, RepeatedColumns::onRecipeWorking);
    }

    /** The settings for a machine definition, or null if it has no repeated columns. */
    @Nullable
    public static Settings get(ResourceLocation machine) {
        return settings.get(machine);
    }

    /**
     * How many columns are repeated: the width of the structure across its front, less the fixed columns. At least 1.
     *
     * @param positions every position of the formed structure
     * @param front     the direction the controller's front faces
     */
    public static int countColumns(Collection<BlockPos> positions, Direction front, int fixedColumns) {
        Direction.Axis across = front.getClockWise().getAxis();
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (BlockPos pos : positions) {
            int v = pos.get(across);
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return positions.isEmpty() ? 1 : Math.max(1, max - min + 1 - fixedColumns);
    }

    /** The number of repeated columns stored in the machine, 1 if none is stored. */
    public static int columns(MBDMachine machine) {
        CompoundTag tag = machine.getCustomData().getCompound(DATA_KEY);
        return tag.contains(COLUMNS) ? Math.max(1, tag.getInt(COLUMNS)) : 1;
    }

    /** The rotation speed stored in the machine, in RPM; 0 if none is stored. */
    public static float rpm(MBDMachine machine) {
        return machine.getCustomData().getCompound(DATA_KEY).getFloat(RPM);
    }

    /** Stores a value in Fab Core's part of the custom data. A new tag is set, so MBD2 saves and syncs it. */
    public static void put(MBDMachine machine, String key, float value) {
        CompoundTag data = machine.getCustomData();
        CompoundTag own = data.getCompound(DATA_KEY);
        if (own.contains(key) && own.getFloat(key) == value) {
            return;
        }
        CompoundTag copy = data.copy();
        CompoundTag ownCopy = own.copy();
        ownCopy.putFloat(key, value);
        copy.put(DATA_KEY, ownCopy);
        machine.setCustomData(copy);
    }

    private static void remove(MBDMachine machine, String key) {
        CompoundTag data = machine.getCustomData();
        if (!data.getCompound(DATA_KEY).contains(key)) {
            return;
        }
        CompoundTag copy = data.copy();
        copy.getCompound(DATA_KEY).remove(key);
        machine.setCustomData(copy);
    }

    private static void onFormed(MachineStructureFormedEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine controller) || controller.getLevel() == null
                || controller.getLevel().isClientSide()) {
            return;
        }
        Settings s = get(controller.getDefinition().id());
        if (s == null) {
            return;
        }
        Collection<BlockPos> positions = new java.util.ArrayList<>(controller.getMultiblockState().getCache());
        positions.add(controller.getPos());
        int columns = countColumns(positions, controller.getFrontFacing().orElse(Direction.NORTH), s.fixedColumns());
        put(controller, COLUMNS, columns);
    }

    private static void onInvalid(MachineStructureInvalidEvent event) {
        if (event.getMachine() instanceof MBDMultiblockMachine controller && controller.getLevel() != null
                && !controller.getLevel().isClientSide() && get(controller.getDefinition().id()) != null) {
            remove(controller, COLUMNS);
            remove(controller, RPM);
        }
    }

    /**
     * How many recipes the machine runs at once: columns × {@code parallel_per_column}, or 0 if MBD2 decides. So the
     * repeated column needs no MBD2 part block that adds to the controller's parallel recipes, and can be a plain block.
     */
    public static int maxParallel(Settings s, int columns) {
        return s.parallelPerColumn() > 0 ? Math.max(1, columns * s.parallelPerColumn()) : 0;
    }

    /**
     * After MBD2 has modified a recipe (its own parallel recipes included), runs it as often at once as the columns
     * allow, as far as inputs and output space reach. The machine should then have no Max Parallel modifier of its own.
     */
    private static void onRecipeModified(MachineRecipeModifyEvent.After event) {
        MBDRecipe recipe = event.getRecipe();
        if (recipe == null || !(event.getMachine() instanceof MBDMultiblockMachine controller) || !controller.isFormed()) {
            return;
        }
        Settings s = get(controller.getDefinition().id());
        int parallel = s == null ? 0 : maxParallel(s, columns(controller));
        if (parallel > 1) {
            recipe = controller.applyParallel(recipe, parallel);
        }
        if (s != null && s.strokesPerTurn() > 0) {
            // A copy, so the registered recipe keeps its duration.
            recipe = recipe.copy(ContentModifier.IDENTITY, false);
            recipe.duration = strokeDuration(s, recipe.duration);
        }
        event.setRecipe(recipe);
    }

    /**
     * Progress units per turn of the Create input: one unit is one tick at {@value #REFERENCE_RPM} RPM, so the
     * duration MBD2, Jade and the machine screen show in ticks is the time at that speed.
     */
    public static final int UNITS_PER_TURN = 20;
    public static final float REFERENCE_RPM = 60f;
    /** Parts of a unit the machines have turned but not yet added to their progress (server only). */
    private static final Map<MBDMachine, Float> REMAINDER = new java.util.WeakHashMap<>();

    /** The duration MBD2 counts down for a recipe of the given number of strokes, in progress units. */
    public static int strokeDuration(Settings s, int strokes) {
        return Math.max(1, Math.round(strokes * UNITS_PER_TURN / s.strokesPerTurn()));
    }

    /** Progress units a tick adds at the given speed: 1 at {@value #REFERENCE_RPM} RPM. */
    public static float progressPerTick(float rpm) {
        return Math.abs(rpm) * UNITS_PER_TURN / 1200f;
    }

    /**
     * For a machine whose recipes count strokes: MBD2 adds 1 to the progress after this event, so the progress grows
     * by {@link #progressPerTick} in total, and stands still without rotation.
     */
    private static void onRecipeWorking(MachineOnRecipeWorkingEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine controller) || !controller.isFormed()) {
            return;
        }
        Settings s = get(controller.getDefinition().id());
        if (s == null || s.strokesPerTurn() <= 0) {
            return;
        }
        var logic = controller.getRecipeLogic();
        float turned = REMAINDER.getOrDefault(controller, 0f) + progressPerTick(rpm(controller));
        int whole = (int) turned;
        REMAINDER.put(controller, turned - whole);
        logic.setProgress(Math.max(0, logic.getProgress() + whole - 1));
    }

    /** How many recipes the formed machine runs at once at most; 0 if it is not formed or has no repeated columns. */
    public static int maxParallel(MBDMachine machine) {
        Settings s = get(machine.getDefinition().id());
        if (s == null || !(machine instanceof MBDMultiblockMachine controller) || !controller.isFormed()) {
            return 0;
        }
        return s.parallelPerColumn() > 0 ? maxParallel(s, columns(machine)) : 1;
    }

    /**
     * Fills labels of the machine UI by their ID: {@value #PARALLEL_LABEL} with the maximum number of parallel
     * recipes, {@value #COLUMNS_LABEL} with the number of repeated columns. The texts are the translation keys
     * {@code fabcore.machine.parallel} and {@code fabcore.machine.columns}, with the number as argument. The values come
     * from the server, which alone has the settings.
     */
    private static void onUI(MachineUIEvent event) {
        if (event.getUi() == null || get(event.getMachine().getDefinition().id()) == null) {
            return;
        }
        MBDMachine machine = event.getMachine();
        bindLabels(event, PARALLEL_LABEL, () -> Component.translatable("fabcore.machine.parallel", maxParallel(machine)));
        bindLabels(event, COLUMNS_LABEL, () -> Component.translatable("fabcore.machine.columns",
                machine instanceof MBDMultiblockMachine c && c.isFormed() ? columns(machine) : 0));
    }

    private static void bindLabels(MachineUIEvent event, String id, java.util.function.Supplier<Component> text) {
        event.getUi().selectId(id, Label.class)
                .forEach(label -> label.bind(DataBindingBuilder.componentS2C(text).build()));
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "repeated_columns");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Settings> loaded = new HashMap<>();
            files.forEach((file, json) -> Settings.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read repeated_columns {}: {}", file, error))
                    .ifPresent(s -> loaded.put(s.machine(), s)));
            settings = Map.copyOf(loaded);
            FabCore.LOGGER.info("Loaded {} repeated column settings", loaded.size());
        }
    }
}
