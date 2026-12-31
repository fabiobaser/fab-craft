package dev.fabmods.core.compat.mekanism;

import com.lowdragmc.mbd2.integration.mekanism.ChemicalSlot;
import dev.fabmods.core.multiblock.Hatches;
import dev.fabmods.core.multiblock.MachineProcess;
import dev.fabmods.core.multiblock.MachineTabs;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.heat.IHeatHandler;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;

/** Lets {@link Hatches} see Mekanism chemicals (a hatch that holds some keeps its type), and the screens show them and heat. */
public final class ChemicalContents {
    /** Mekanism's block capability for chemicals (its own class is not in Mekanism's API); create returns the same. */
    private static final BlockCapability<IChemicalHandler, Direction> CHEMICAL =
            BlockCapability.createSided(ResourceLocation.parse("mekanism:chemical_handler"), IChemicalHandler.class);

    private static final BlockCapability<IHeatHandler, Direction> HEAT =
            BlockCapability.createSided(ResourceLocation.parse("mekanism:heat_handler"), IHeatHandler.class);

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
            CompoundTag contents = new CompoundTag();
            for (int i = 0; i < chemicals.getChemicalTanks(); i++) {
                ChemicalStack chemical = chemicals.getChemicalInTank(i);
                amount += chemical.getAmount();
                if (!chemical.isEmpty() && contents.isEmpty()) {
                    contents.putString("name", Component.Serializer.toJson(chemical.getTextComponent(), level.registryAccess()));
                    contents.putString("sprite", chemical.getChemical().getIcon().toString());
                    contents.putInt("tint", chemical.getChemicalTint());
                }
                capacity += chemicals.getChemicalTankCapacity(i);
            }
            return new MachineTabs.Amount(amount, capacity, "mB", contents);
        });
        MachineTabs.addContentText((level, pos) -> {
            var heat = level.getCapability(HEAT, pos, null);
            return heat == null || heat.getHeatCapacitorCount() == 0 ? null
                    : new MachineTabs.Amount(Math.round(heat.getTemperature(0)), 0, "K");
        });
        MachineProcess.addContentCheck(element -> element instanceof ChemicalSlot slot ? !slot.getValue().isEmpty() : null);
    }
}
