package dev.fabmods.core.metalworking;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** What lies on the Metalworking Bench: the material and the tool. */
public record MetalworkingInput(ItemStack material, ItemStack tool) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return index == 0 ? material : tool;
    }

    @Override
    public int size() {
        return 2;
    }
}
