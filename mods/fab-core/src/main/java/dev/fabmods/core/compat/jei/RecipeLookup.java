package dev.fabmods.core.compat.jei;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.integration.jei.MBDJEIPlugin;

/** Shows the recipes of a machine's recipe type in JEI; see {@link dev.fabmods.core.compat.RecipeViewers}. */
public final class RecipeLookup {
    private RecipeLookup() {
    }

    public static void show(MBDRecipeType type) {
        MBDJEIPlugin.lookupRecipeType(type);
    }
}
