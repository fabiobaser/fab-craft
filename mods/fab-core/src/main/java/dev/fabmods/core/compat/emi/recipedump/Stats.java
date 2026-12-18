package dev.fabmods.core.compat.emi.recipedump;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.runtime.EmiReloadManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;

/** {@code /recipedump stats}. Client thread only. */
final class Stats {
    private Stats() {}

    static int show() {
        // Air is registered like an item but is none.
        long items = BuiltInRegistries.ITEM.stream().filter(item -> item != Items.AIR).count();
        Chat.info("Items: " + items);
        if (!EmiReloadManager.isLoaded()) {
            Chat.error("Recipes cannot be counted yet: EMI has not finished loading.");
            return 0;
        }
        Chat.info("Recipes (EMI): " + EmiApi.getRecipeManager().getRecipes().size());
        return 1;
    }
}
