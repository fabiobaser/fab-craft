package dev.fabmods.core.compat.emi;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.integration.emi.MBDEMIPlugin;

/** Shows the recipes of a machine's recipe type in EMI: a click on the progress arrow of a machine screen. */
public final class RecipeLookup {
    private RecipeLookup() {
    }

    public static void show(MBDRecipeType type) {
        if (type != MBDRecipeType.DUMMY && type.isXEIVisible()) {
            MBDEMIPlugin.lookupRecipeType(type);
        }
    }
}
