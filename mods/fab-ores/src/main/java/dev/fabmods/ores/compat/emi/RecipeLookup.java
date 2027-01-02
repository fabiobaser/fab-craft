package dev.fabmods.ores.compat.emi;

import dev.emi.emi.api.EmiApi;
import net.minecraft.resources.ResourceLocation;

/** Opens the page of a vein in EMI; see {@link dev.fabmods.ores.compat.RecipeViewers}. */
public final class RecipeLookup {
    private RecipeLookup() {
    }

    /** EMI expects an ID that starts with a slash for recipes that are not in the recipe manager. */
    static ResourceLocation id(ResourceLocation vein) {
        return vein.withPrefix("/ore_vein/");
    }

    public static void open(ResourceLocation vein) {
        var page = EmiApi.getRecipeManager().getRecipe(id(vein));
        if (page != null) {
            EmiApi.displayRecipe(page);
        }
    }
}
