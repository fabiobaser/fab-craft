package dev.fabmods.core.multiblock;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineBeforeRecipeWorkingEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineOnRecipeFinishEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineRecipeModifyEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.RecipeCapabilityTraitDefinition;
import com.mojang.serialization.Codec;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The settings of a machine that the player makes on its screen (designed in {@code docs/design/machine-ui}):
 * <ul>
 * <li>the power switch: the machine is turned off by hand</li>
 * <li>the redstone mode: ignore the signal, work while powered, work while not powered, or one run per pulse</li>
 * <li>void modes: outputs of items, fluids and/or chemicals that do not fit are destroyed instead of stopping the
 * machine</li>
 * <li>lock recipe: the machine only runs the recipe it was running when the player locked it</li>
 * </ul>
 * They are kept in Fab Core's part of the machine's custom data (under {@value #KEY}), which MBD2 saves and syncs to the
 * client. All changes are made on the server; the screen's buttons run {@link #togglePower} and the like there.
 */
public final class MachineSettings {
    /** The key inside Fab Core's part of the custom data. */
    public static final String KEY = "settings";
    static final String OFF = "off";
    static final String REDSTONE = "redstone";
    static final String PULSE = "pulse";
    static final String SIGNAL = "signal";
    static final String HELD = "held";
    static final String LOCK = "lock";
    static final String RUNNING = "running";

    /** How the machine reacts to a redstone signal; the name is part of the translation keys. */
    public enum Redstone {
        IGNORE, HIGH, LOW, PULSE;

        public String key() {
            return "fabcore.machine.redstone." + name().toLowerCase(Locale.ROOT);
        }
    }

    /** What the void mode destroys; {@code capability} is a part of the class name of MBD2's recipe capability. */
    public enum Void implements StringRepresentable {
        ITEMS("Item"), FLUIDS("Fluid"), CHEMICALS("Chemical");

        public static final Codec<Void> CODEC = StringRepresentable.fromEnum(Void::values);

        final String capability;

        Void(String capability) {
            this.capability = capability;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public String key() {
            return "void_" + name().toLowerCase(Locale.ROOT);
        }

        public String label() {
            return "fabcore.machine.void." + name().toLowerCase(Locale.ROOT);
        }
    }

    /** The kinds of outputs the machine makes: those it has an output slot or tank for. */
    public static Set<Void> outputKinds(MBDMachine machine) {
        Set<Void> kinds = EnumSet.noneOf(Void.class);
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait.getDefinition() instanceof RecipeCapabilityTraitDefinition definition && definition.getRecipeHandlerIO() != IO.IN) {
                for (Void type : Void.values()) {
                    if (definition.getClass().getSimpleName().contains(type.capability)) {
                        kinds.add(type);
                    }
                }
            }
        }
        return kinds;
    }

    private MachineSettings() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, MachineSettings::onTick);
        NeoForge.EVENT_BUS.addListener(MachineBeforeRecipeWorkingEvent.class, MachineSettings::onBeforeWorking);
        NeoForge.EVENT_BUS.addListener(MachineOnRecipeFinishEvent.class, MachineSettings::onFinish);
        // After the other modifiers (parallel recipes), so the outputs that are voided are the final ones.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MachineRecipeModifyEvent.After.class, MachineSettings::onModify);
    }

    // ---- reading

    public static CompoundTag read(MBDMachine machine) {
        return machine.getCustomData().getCompound(FabCore.MOD_ID).getCompound(KEY);
    }

    public static boolean isOff(MBDMachine machine) {
        return read(machine).getBoolean(OFF);
    }

    public static Redstone redstone(MBDMachine machine) {
        Redstone[] modes = Redstone.values();
        return modes[Math.floorMod(read(machine).getInt(REDSTONE), modes.length)];
    }

    /** Whether the machine voids the kind: as the player set it, else as {@link MachineDefaults} says. */
    public static boolean voids(MBDMachine machine, Void type) {
        CompoundTag settings = read(machine);
        return settings.contains(type.key()) ? settings.getBoolean(type.key()) : MachineDefaults.voids(machine, type);
    }

    /** The ID of the locked recipe, or null. */
    public static ResourceLocation locked(MBDMachine machine) {
        String id = read(machine).getString(LOCK);
        return id.isEmpty() ? null : ResourceLocation.tryParse(id);
    }

    /** Whether Fab Core has stopped the machine (power switch off, or redstone not allowing it). */
    public static boolean isHeld(MBDMachine machine) {
        return read(machine).getBoolean(HELD);
    }

    /** The settings as the screen shows them, with whether a recipe runs now. */
    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = read(machine).copy();
        for (Void type : Void.values()) {
            tag.putBoolean(type.key(), voids(machine, type));
        }
        tag.putBoolean(RUNNING, machine.getRecipeLogic().isWorking());
        return tag;
    }

    // ---- changing (server)

    private static void edit(MBDMachine machine, Consumer<CompoundTag> change) {
        CompoundTag copy = machine.getCustomData().copy();
        CompoundTag own = copy.getCompound(FabCore.MOD_ID);
        if (!copy.contains(FabCore.MOD_ID)) {
            copy.put(FabCore.MOD_ID, own);
        }
        CompoundTag settings = own.getCompound(KEY);
        if (!own.contains(KEY)) {
            own.put(KEY, settings);
        }
        change.accept(settings);
        machine.setCustomData(copy);
    }

    public static void setOff(MBDMachine machine, boolean off) {
        edit(machine, s -> s.putBoolean(OFF, off));
        apply(machine);
    }

    public static void togglePower(MBDMachine machine) {
        setOff(machine, !isOff(machine));
    }

    public static void setRedstone(MBDMachine machine, Redstone mode) {
        edit(machine, s -> {
            s.putInt(REDSTONE, mode.ordinal());
            s.putBoolean(PULSE, false);
            s.putBoolean(SIGNAL, signal(machine));
        });
        apply(machine);
    }

    public static void toggleVoid(MBDMachine machine, Void type) {
        boolean voids = !voids(machine, type);
        edit(machine, s -> s.putBoolean(type.key(), voids));
        // The last recipe may be a copy with voided outputs, or one that should now void: search again.
        machine.getRecipeLogic().markLastRecipeDirty();
    }

    static boolean voidsAny(MBDMachine machine) {
        for (Void type : Void.values()) {
            if (voids(machine, type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The lock button: unlocks if the machine is locked; otherwise locks to the recipe that is running now (nothing
     * happens while none runs).
     */
    public static void toggleLock(MBDMachine machine) {
        if (locked(machine) != null) {
            edit(machine, s -> s.remove(LOCK));
            return;
        }
        ResourceLocation id = recipeId(machine.getRecipeLogic().getLastRecipe());
        if (id != null && machine.getRecipeLogic().isWorking()) {
            edit(machine, s -> s.putString(LOCK, id.toString()));
        }
    }

    // ---- effects (server)

    /** The ID of a recipe before any modifier changed it. */
    static ResourceLocation recipeId(MBDRecipe recipe) {
        if (recipe == null) {
            return null;
        }
        MBDRecipe origin = recipe.getOriginalRecipe();
        return origin != null ? origin.id : recipe.id;
    }

    private static boolean ours(MBDMachine machine) {
        return machine instanceof MBDMultiblockMachine controller && controller.isFormed()
                && machine.getLevel() != null && !machine.getLevel().isClientSide()
                && MachineNamespaces.covers(machine);
    }

    static boolean signal(MBDMachine machine) {
        return machine.getLevel().hasNeighborSignal(machine.getPos());
    }

    /** Whether the settings let the machine work now. */
    static boolean allowed(MBDMachine machine) {
        if (isOff(machine)) {
            return false;
        }
        return switch (redstone(machine)) {
            case IGNORE -> true;
            case HIGH -> signal(machine);
            case LOW -> !signal(machine);
            case PULSE -> read(machine).getBoolean(PULSE);
        };
    }

    /** Stops or resumes the machine to match the settings. Only a machine that Fab Core stopped is resumed. */
    static void apply(MBDMachine machine) {
        if (!ours(machine)) {
            return;
        }
        RecipeLogic logic = machine.getRecipeLogic();
        boolean allowed = allowed(machine);
        boolean held = isHeld(machine);
        if (!allowed && (!held || !logic.isSuspend())) {
            // Also a machine we already stopped: MBD2 resets the logic when the structure breaks and forms again.
            logic.setWorkingEnabled(false);
            if (!held) {
                edit(machine, s -> s.putBoolean(HELD, true));
            }
        } else if (allowed && held) {
            logic.setWorkingEnabled(true);
            edit(machine, s -> s.putBoolean(HELD, false));
        }
    }

    private static void onTick(MachineTickEvent event) {
        MBDMachine machine = event.getMachine();
        if (!ours(machine)) {
            return;
        }
        if (redstone(machine) == Redstone.PULSE) {
            boolean signal = signal(machine);
            if (signal != read(machine).getBoolean(SIGNAL)) {
                edit(machine, s -> {
                    s.putBoolean(SIGNAL, signal);
                    if (signal) {
                        s.putBoolean(PULSE, true);
                    }
                });
            }
        }
        apply(machine);
        if (voidsAny(machine)) {
            voidWaitingOutputs(machine);
        }
        // Right after a run too: a machine with short recipes (the Jumbo Dynamo's take one tick) must not pause between two.
        boolean finished = FINISHED.remove(machine);
        if (voidsAny(machine) && machine.getRecipeLogic().isIdle() && allowed(machine)
                && (finished || machine.getOffsetTimer() % SEARCH_INTERVAL == 0)) {
            searchVoiding(machine);
        }
    }

    /**
     * A pulse allows one run: it is used up when the recipe it started is finished. With a void mode on, the next run
     * searches its recipe again: MBD2 would otherwise repeat the last one as it was modified, with or without the
     * outputs that did not fit then.
     */
    private static void onFinish(MachineOnRecipeFinishEvent event) {
        MBDMachine machine = event.getMachine();
        if (!ours(machine)) {
            return;
        }
        if (redstone(machine) == Redstone.PULSE && read(machine).getBoolean(PULSE)) {
            edit(machine, s -> s.putBoolean(PULSE, false));
        }
        if (voidsAny(machine)) {
            machine.getRecipeLogic().markLastRecipeDirty();
            FINISHED.add(machine);
        }
    }

    private static void onBeforeWorking(MachineBeforeRecipeWorkingEvent event) {
        MBDMachine machine = event.getMachine();
        ResourceLocation locked = locked(machine);
        if (locked != null && !locked.equals(recipeId(event.getRecipe()))) {
            event.setCanceled(true);
        }
    }

    /**
     * Void mode: of the outputs of a voided kind, those that do not fit are taken out of the recipe, so they are
     * destroyed and never stop the machine.
     */
    private static void onModify(MachineRecipeModifyEvent.After event) {
        MBDMachine machine = event.getMachine();
        MBDRecipe recipe = event.getRecipe();
        if (recipe == null || machine.getLevel() == null || machine.getLevel().isClientSide()
                || !MachineNamespaces.covers(machine)) {
            return;
        }
        MBDRecipe voided = withoutFullVoided(machine, recipe);
        if (voided != recipe) {
            event.setRecipe(voided);
        }
    }

    /**
     * The recipe without its outputs of a voided kind that do not fit; the recipe itself if all fit. Each output is
     * checked by itself, so the Air Separator still gives argon when its nitrogen tank is full. A copy, so the
     * registered recipe keeps its outputs.
     */
    public static MBDRecipe withoutFullVoided(MBDMachine machine, MBDRecipe recipe) {
        Map<RecipeCapability<?>, List<Content>> changed = new HashMap<>();
        for (Map.Entry<RecipeCapability<?>, List<Content>> entry : recipe.outputs.entrySet()) {
            for (Void type : Void.values()) {
                if (voids(machine, type) && entry.getKey().getClass().getSimpleName().contains(type.capability)
                        && (!fits(recipe, machine, entry.getKey(), entry.getValue())
                        || entry.getValue().stream().anyMatch(content -> spills(machine, content)))) {
                    List<Content> kept = new ArrayList<>();
                    for (Content content : entry.getValue()) {
                        if (spills(machine, content)) {
                            continue;
                        }
                        kept.add(content);
                        if (!fits(recipe, machine, entry.getKey(), kept)) {
                            kept.removeLast();
                        }
                    }
                    changed.put(entry.getKey(), kept);
                }
            }
        }
        if (changed.isEmpty()) {
            return recipe;
        }
        MBDRecipe copy = recipe.copy();
        changed.forEach((capability, kept) -> {
            if (kept.isEmpty()) {
                copy.outputs.remove(capability);
            } else {
                copy.outputs.put(capability, kept);
            }
        });
        return copy;
    }

    /**
     * MBD2 checks whether the outputs fit only when a recipe ends; if they do not, the recipe waits there for room. So
     * a recipe whose outputs fitted when it started, but not at its end (a machine that runs on and fills its tank,
     * such as the Boiler with its steam), would wait for ever with a void mode on: its outputs of a voided kind that do
     * not fit are taken out of it, so it ends.
     */
    public static void voidWaitingOutputs(MBDMachine machine) {
        RecipeLogic logic = machine.getRecipeLogic();
        MBDRecipe recipe = logic.getLastRecipe();
        if (recipe == null || !logic.isWaiting() || logic.getProgress() < logic.getDuration()) {
            return;
        }
        MBDRecipe voided = withoutFullVoided(machine, recipe);
        if (voided != recipe) {
            logic.setLastRecipe(voided);
        }
    }

    /** Ticks between two searches of {@link #searchVoiding}, like MBD2's own search while the machine is idle. */
    static final int SEARCH_INTERVAL = 5;
    /** Machines with a void mode on that finished a recipe since their last tick (server only). */
    private static final Set<MBDMachine> FINISHED = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * MBD2's recipe search leaves out every recipe whose outputs do not fit, before the void mode can take them out.
     * So while a void mode is on and the machine is idle, Fab Core searches too: a recipe is a candidate if it matches
     * without the outputs of the voided kinds, and it starts as modified (with the outputs that do not fit taken out).
     */
    static void searchVoiding(MBDMachine machine) {
        RecipeLogic logic = machine.getRecipeLogic();
        MBDRecipeType type = machine.getRecipeType();
        if (type == null) {
            return;
        }
        for (RecipeHolder<MBDRecipe> holder : logic.getRecipeManager().getAllRecipesFor(type)) {
            MBDRecipe recipe = holder.value();
            if (!withoutVoided(machine, recipe).matchRecipe(machine).isSuccess()) {
                continue;
            }
            MBDRecipe modified = machine.doModifyRecipe(recipe);
            if (modified != null && modified.checkConditions(logic).isSuccess()
                    && modified.matchRecipe(machine).isSuccess() && modified.matchTickRecipe(machine).isSuccess()) {
                // Does nothing if the lock cancels it (onBeforeWorking).
                logic.setupRecipe(modified);
                if (!logic.isIdle()) {
                    return;
                }
            }
        }
    }

    /** A copy of the recipe without the outputs of the kinds the machine voids. */
    public static MBDRecipe withoutVoided(MBDMachine machine, MBDRecipe recipe) {
        MBDRecipe copy = recipe.copy();
        copy.outputs.keySet().removeIf(cap -> {
            for (Void type : Void.values()) {
                if (voids(machine, type) && cap.getClass().getSimpleName().contains(type.capability)) {
                    return true;
                }
            }
            return false;
        });
        return copy;
    }

    /** Checks of an optional mod whether an output would take a second tank although one holds it already. */
    private static final List<BiPredicate<MBDMachine, Content>> SPILL_CHECKS = new ArrayList<>();

    public static void addSpillCheck(BiPredicate<MBDMachine, Content> spills) {
        SPILL_CHECKS.add(spills);
    }

    /**
     * Whether a voided output would spread to an empty tank although another holds it: the Air Separator's nitrogen, which
     * nobody has to use, would otherwise fill the tanks and hatches of its oxygen and argon.
     */
    private static boolean spills(MBDMachine machine, Content content) {
        return SPILL_CHECKS.stream().anyMatch(check -> check.test(machine, content));
    }

    private static boolean fits(MBDRecipe recipe, MBDMachine machine, RecipeCapability<?> cap, List<Content> contents) {
        Map<RecipeCapability<?>, List<Content>> one = new HashMap<>();
        one.put(cap, contents);
        return recipe.matchRecipe(false, IO.OUT, machine, one, false).isSuccess();
    }
}
