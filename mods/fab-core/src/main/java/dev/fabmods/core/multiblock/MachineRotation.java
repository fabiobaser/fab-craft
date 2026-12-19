package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import dev.fabmods.core.FabCore;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The rotation panel of a machine screen, for machines that take Create rotation: a tab on the left, above the energy
 * tab, with the speed and the stress of the network against their maximum, and a graph of the speed over the last 30
 * seconds, 2 or 10 minutes (the same graph as the energy tab's).
 * <p>
 * The values come from the machine's custom data, where {@code compat/create/KineticColumns} stores them while the
 * machine is formed: the speed ({@link RepeatedColumns#RPM}), the stress and capacity of the network it is on
 * ({@link #STRESS}, {@link #CAPACITY}) and Create's maximum speed ({@link #MAX_RPM}).
 */
public final class MachineRotation {
    public static final String STRESS = "stress";
    public static final String CAPACITY = "capacity";
    public static final String MAX_RPM = "max_rpm";

    private static final Map<MBDMachine, MachineEnergy.History> HISTORIES = Collections.synchronizedMap(new WeakHashMap<>());

    private MachineRotation() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, MachineRotation::onTick);
    }

    /** Whether the machine's rotation is set in {@code data/<namespace>/repeated_columns}. */
    public static boolean takesRotation(MBDMachine machine) {
        RepeatedColumns.Settings s = RepeatedColumns.get(machine.getDefinition().id());
        return s != null && (s.stressPerRpmPerColumn() > 0 || s.strokesPerTurn() > 0);
    }

    private static void onTick(MachineTickEvent event) {
        MBDMachine machine = event.getMachine();
        if (machine.getLevel() == null || machine.getLevel().isClientSide()
                || !machine.getDefinition().id().getNamespace().equals(FabCore.MOD_ID) || !takesRotation(machine)) {
            return;
        }
        HISTORIES.computeIfAbsent(machine, m -> new MachineEnergy.History()).tick(Math.round(RepeatedColumns.rpm(machine)));
    }

    static CompoundTag data(MBDMachine machine) {
        CompoundTag tag = new CompoundTag();
        MachineEnergy.History history = HISTORIES.get(machine);
        CompoundTag own = machine.getCustomData().getCompound(FabCore.MOD_ID);
        tag.putInt("current", Math.round(RepeatedColumns.rpm(machine)));
        tag.putFloat(STRESS, own.getFloat(STRESS));
        tag.putFloat(CAPACITY, own.getFloat(CAPACITY));
        tag.putInt(MAX_RPM, own.getInt(MAX_RPM));
        for (MachineEnergy.Range range : MachineEnergy.Range.values()) {
            tag.putIntArray(range.name(), history == null ? new int[MachineEnergy.BARS] : history.bars(range));
        }
        return tag;
    }

    /** Adds the rotation tab (left, above the energy tab) to the screen of a machine that takes rotation. */
    static void add(UIElement root, MBDMachine machine) {
        if (!takesRotation(machine)) {
            return;
        }
        MachineEnergy.graphTab(root, "fabcore:rotation_tab", "fabcore.machine.tab.rotation", "fab-rotation-handle",
                "fab-rotation-panel", "fab-rotation-bar", () -> data(machine), List.of(
                        (tag, values) -> Component.translatable("fabcore.machine.rotation.speed", tag.getInt("current"),
                                tag.getInt(MAX_RPM)),
                        (tag, values) -> Component.translatable("fabcore.machine.rotation.stress",
                                MachineEnergy.fe(Math.round(tag.getFloat(STRESS))), MachineEnergy.fe(Math.round(tag.getFloat(CAPACITY))))),
                tag -> Component.translatable("fabcore.machine.rotation.speed", tag.getInt("current"), tag.getInt(MAX_RPM)));
    }
}
