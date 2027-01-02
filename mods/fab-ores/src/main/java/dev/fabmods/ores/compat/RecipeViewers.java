package dev.fabmods.ores.compat;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

/** The recipe viewer that shows the pages of the veins: EMI or JEI. With both it is EMI, because EMI also takes over JEI's pages. */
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

    /** Opens the page of a vein. */
    public static void open(ResourceLocation vein) {
        if (hasEmi()) {
            dev.fabmods.ores.compat.emi.RecipeLookup.open(vein);
        } else if (usesJei()) {
            dev.fabmods.ores.compat.jei.FabOresJeiPlugin.open(vein);
        }
    }
}
