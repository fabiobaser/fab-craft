package dev.fabmods.core.compat.mekanism;

import dev.fabmods.core.multiblock.Hatches;
import dev.fabmods.core.multiblock.MachineTabs;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;

/** Lets {@link Hatches} see Mekanism chemicals (a hatch that holds some keeps its type), and the Hatches tab show them. */
public final class ChemicalContents {
    /** Mekanism's block capability for chemicals (its own class is not in Mekanism's API); create returns the same. */
    private static final BlockCapability<IChemicalHandler, Direction> CHEMICAL =
            BlockCapability.createSided(ResourceLocation.parse("mekanism:chemical_handler"), IChemicalHandler.class);

    private ChemicalContents() {
    }

    public static void register() {
        Hatches.addContentCheck((level, pos) -> {
            var chemicals = level.getCapability(CHEMICAL, pos, null);
            if (chemicals == null) {
                return false;
            }
            for (int i = 0; i < chemicals.getChemicalTanks(); i++) {
                if (!chemicals.getChemicalInTank(i).isEmpty()) {
                    return true;
                }
            }
            return false;
        });
        MachineTabs.addContentText((level, pos) -> {
            var chemicals = level.getCapability(CHEMICAL, pos, null);
            if (chemicals == null || chemicals.getChemicalTanks() == 0) {
                return null;
            }
            long amount = 0;
            long capacity = 0;
            for (int i = 0; i < chemicals.getChemicalTanks(); i++) {
                amount += chemicals.getChemicalInTank(i).getAmount();
                capacity += chemicals.getChemicalTankCapacity(i);
            }
            return new MachineTabs.Amount(amount, capacity, "mB");
        });
    }
}
