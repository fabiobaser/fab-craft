package dev.fabmods.core.compat.recipedump;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;

/** {@code /recipedump stats}. Client thread only. */
final class Stats {
    private Stats() {}

    static int show() {
        RecipeSource source = RecipeDump.source();
        // Air is registered like an item but is none.
        long items = BuiltInRegistries.ITEM.stream().filter(item -> item != Items.AIR).count();
        Chat.info("Items: " + items);
        if (source.notReady() != null) {
            Chat.error("Recipes cannot be counted yet: " + source.notReady());
            return 0;
        }
        Chat.info("Recipes (" + source.name() + "): " + source.recipes().size());
        return 1;
    }
}
