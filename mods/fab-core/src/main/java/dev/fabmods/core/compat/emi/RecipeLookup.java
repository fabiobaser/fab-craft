package dev.fabmods.core.compat.emi;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.integration.emi.MBDEMIPlugin;

/** Shows the recipes of a machine's recipe type in EMI; see {@link dev.fabmods.core.compat.RecipeViewers}. */
public final class RecipeLookup {
    private RecipeLookup() {
    }

    public static void show(MBDRecipeType type) {
        MBDEMIPlugin.lookupRecipeType(type);
    }
}
