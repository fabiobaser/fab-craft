package dev.fabmods.core.compat;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import net.neoforged.fml.ModList;

/**
 * The recipe viewer of the pack: EMI or JEI. With both, EMI shows our recipes and our JEI plugin ({@code compat/jei}) stays
 * silent, because EMI also takes over JEI's pages and would have ours twice. Client only.
 */
public final class RecipeViewers {
    private RecipeViewers() {
    }

    public static boolean hasEmi() {
        return ModList.get().isLoaded("emi");
    }

    /** JEI without EMI. */
    public static boolean usesJei() {
        return !hasEmi() && ModList.get().isLoaded("jei");
    }

    public static boolean isLoaded() {
        return hasEmi() || usesJei();
    }

    /** Shows the recipes of a machine's recipe type: a click on the progress arrow of a machine screen. */
    public static void showRecipes(MBDRecipeType type) {
        if (type == MBDRecipeType.DUMMY || !type.isXEIVisible()) {
            return;
        }
        if (hasEmi()) {
            dev.fabmods.core.compat.emi.RecipeLookup.show(type);
        } else if (usesJei()) {
            dev.fabmods.core.compat.jei.RecipeLookup.show(type);
        }
    }
}
