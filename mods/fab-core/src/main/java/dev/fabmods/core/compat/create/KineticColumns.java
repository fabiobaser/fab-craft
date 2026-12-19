package dev.fabmods.core.compat.create;

import com.lowdragmc.mbd2.api.machine.IMultiController;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineOnRecipeWorkingEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.integration.create.machine.MBDKineticMachineBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.fabmods.core.multiblock.MachineRotation;
import dev.fabmods.core.multiblock.RepeatedColumns;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Create rotation for multiblocks with repeated columns (see {@link RepeatedColumns}).
 *
 * <p>The Create input of such a multiblock is an MBD2 Create kinetic machine used as a part. Its stress on the Create
 * network is its torque (stress per RPM), a fixed value of its definition. While it belongs to a formed multiblock
 * whose settings give a stress per RPM per column, this keeps its torque at that value times the number of columns.
 * MBD2 sets the torque back at the start and end of every recipe, so it is set again on every tick and while a recipe
 * runs. The part's speed is copied into the controller's custom data, for the renderer on the client.
 *
 * <p>Only loaded when Create is installed.
 */
public final class KineticColumns {
    /** Marks a part whose torque this class has changed, so that it can be given back when the part is released. */
    private static final String MANAGED = "kinetic_columns";

    private KineticColumns() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, e -> onTick(e.getMachine()));
        NeoForge.EVENT_BUS.addListener(MachineOnRecipeWorkingEvent.class, e -> onTick(e.getMachine()));
    }

    private static void onTick(MBDMachine machine) {
        if (machine.getLevel() == null || machine.getLevel().isClientSide()) {
            return;
        }
        if (machine instanceof MBDMultiblockMachine controller) {
            // While a recipe runs, MBD2 may have just reset the parts' torque: set it again at once.
            for (IMultiPart part : controller.getParts()) {
                if (part instanceof MBDMachine partMachine) {
                    update(partMachine);
                }
            }
        } else if (machine instanceof IMultiPart) {
            update(machine);
        }
    }

    private static void update(MBDMachine part) {
        if (!(part.getHolder() instanceof MBDKineticMachineBlockEntity kinetic) || !(part instanceof IMultiPart multiPart)) {
            return;
        }
        for (IMultiController controller : multiPart.getControllers()) {
            if (controller instanceof MBDMultiblockMachine mb && mb.isFormed()) {
                RepeatedColumns.Settings settings = RepeatedColumns.get(mb.getDefinition().id());
                if (settings == null) {
                    continue;
                }
                if (settings.stressPerRpmPerColumn() > 0) {
                    kinetic.setDynamicTorqueOverride(settings.stressPerRpmPerColumn() * RepeatedColumns.columns(mb));
                    RepeatedColumns.put(part, MANAGED, 1);
                }
                RepeatedColumns.put(mb, RepeatedColumns.RPM, Math.abs(kinetic.getSpeed()));
                var network = kinetic.hasNetwork() ? kinetic.getOrCreateNetwork() : null;
                RepeatedColumns.put(mb, MachineRotation.STRESS, network == null ? 0 : network.calculateStress());
                RepeatedColumns.put(mb, MachineRotation.CAPACITY, network == null ? 0 : network.calculateCapacity());
                RepeatedColumns.put(mb, MachineRotation.MAX_RPM, AllConfigs.server().kinetics.maxRotationSpeed.get());
                return;
            }
        }
        // No longer part of such a multiblock: give the definition's torque back.
        if (part.getCustomData().getCompound(RepeatedColumns.DATA_KEY).contains(MANAGED)) {
            kinetic.setDynamicTorqueOverride(null);
            var data = part.getCustomData().copy();
            data.getCompound(RepeatedColumns.DATA_KEY).remove(MANAGED);
            part.setCustomData(data);
        }
    }
}
