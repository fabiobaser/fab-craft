package dev.fabmods.core.compat.mekanism;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeCapabilityHolder;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandler;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.trait.RecipeHandlerTrait;
import com.lowdragmc.mbd2.integration.mekanism.MekanismChemicalRecipeCapability;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.multiblock.Hatches;
import dev.fabmods.core.multiblock.MachineSettings;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;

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
            boolean voids = MachineSettings.voids(tanks.getMachine(), MachineSettings.Void.CHEMICALS);
            for (IChemicalTank tank : tanks.storages) {
                // With the void mode on, a gas stays in the hatch that holds it, see spills.
                List<IChemicalTank> holding = voids ? targets.stream().filter(t -> holds(t, tank.getStack())).toList() : List.of();
                move(tank, holding.isEmpty() ? targets : holding);
            }
        });
        MachineSettings.addSpillCheck(ChemicalOutputs::spills);
    }

    private static boolean holds(IChemicalTank tank, ChemicalStack gas) {
        return !tank.isEmpty() && ChemicalStack.isSameChemical(tank.getStack(), gas);
    }

    /** Whether the output would reach an empty tank, in the order MBD2 fills them, although a tank holds it already. */
    private static boolean spills(MBDMachine machine, Content content) {
        if (!(content.getContent() instanceof ChemicalStackIngredient output)
                || !(machine instanceof IRecipeCapabilityHolder holder)) {
            return false;
        }
        List<IRecipeHandler<?>> handlers = holder.getRecipeCapabilitiesProxy().get(IO.OUT, MekanismChemicalRecipeCapability.CAP);
        if (handlers == null) {
            return false;
        }
        List<IChemicalTank> tanks = new ArrayList<>();
        for (IRecipeHandler<?> handler : handlers) {
            if (handler instanceof RecipeHandlerTrait<?> h && h.trait instanceof ChemicalTankCapabilityTrait trait) {
                tanks.addAll(List.of(trait.storages));
            }
        }
        if (tanks.stream().noneMatch(tank -> !tank.isEmpty() && output.testType(tank.getStack()))) {
            return false;
        }
        long left = output.amount();
        for (IChemicalTank tank : tanks) {
            if (tank.isEmpty()) {
                return true;
            }
            if (output.testType(tank.getStack())) {
                left -= tank.getNeeded();
                if (left <= 0) {
                    return false;
                }
            }
        }
        return false;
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
