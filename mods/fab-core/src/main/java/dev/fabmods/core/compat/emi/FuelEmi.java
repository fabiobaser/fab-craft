package dev.fabmods.core.compat.emi;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.integration.emi.MBDRecipeTypeEmiCategory;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.fabmods.core.multiblock.RecipePages;

/** The machines that burn a fuel, as the workstations of the fuel's page. */
@EmiEntrypoint
public class FuelEmi implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        for (MBDRecipeType type : MBDRegistries.RECIPE_TYPES) {
            if (type.isXEIVisible() && RecipePages.covers(type)) {
                RecipePages.machinesBurning(type).forEach(machine ->
                        registry.addWorkstation(MBDRecipeTypeEmiCategory.CATEGORIES.apply(type), EmiStack.of(machine.item())));
            }
        }
    }
}
