package dev.fabmods.core.compat.mekanism;

import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.multiblock.Hatches;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;

/**
 * Lets {@link Hatches} move Mekanism chemicals too: what lies in a controller's chemical output tanks goes into its
 * chemical output hatches, as items and fluids do. Such chemicals are there from before a hatch was placed, or from
 * while the hatches were full.
 */
public final class ChemicalOutputs {
    private ChemicalOutputs() {
    }

    public static void register() {
        Hatches.addOutputMover((trait, hatchTraits) -> {
            if (!(trait instanceof ChemicalTankCapabilityTrait tanks) || !Hatches.isOutput(tanks)) {
                return;
            }
            List<IChemicalTank> targets = new ArrayList<>();
            for (var t : hatchTraits) {
                if (t instanceof ChemicalTankCapabilityTrait hatch && Hatches.isOutput(hatch)) {
                    targets.addAll(List.of(hatch.storages));
                }
            }
            for (IChemicalTank tank : tanks.storages) {
                long before = tank.getStored();
                move(tank, targets);
                if (before > 0) {
                    // Temporary diagnosis (0.16.1): chemicals stay in a controller although a hatch has room.
                    dev.fabmods.core.FabCore.LOGGER.info("ChemicalOutputs: controller tank {} -> {}, {} hatch tanks ({} free)", before,
                            tank.getStored(), targets.size(), targets.stream().mapToLong(t -> t.getNeeded()).sum());
                }
            }
        });
    }

    /** Moves as much of {@code from} into the tanks {@code to} as they take, in their order. */
    public static void move(IChemicalTank from, List<? extends IChemicalTank> to) {
        for (IChemicalTank target : to) {
            if (from.isEmpty()) {
                return;
            }
            ChemicalStack offered = from.getStack().copy();
            ChemicalStack rest = target.insert(offered, Action.EXECUTE, AutomationType.INTERNAL);
            long moved = offered.getAmount() - rest.getAmount();
            if (moved > 0) {
                from.extract(moved, Action.EXECUTE, AutomationType.INTERNAL);
            }
        }
    }
}
