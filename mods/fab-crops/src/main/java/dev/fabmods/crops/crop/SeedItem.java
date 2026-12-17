package dev.fabmods.crops.crop;

import dev.fabmods.crops.ModContent;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The seed of any crop. Items cannot be added by data packs, so all crops share this item. Which crop it is, and its
 * genome, are stored in the components {@link ModContent#CROP} and {@link ModContent#GENOME}. A seed without a genome has
 * the default genome of its crop.
 */
public class SeedItem extends Item {
    public SeedItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(ResourceKey<Crop> crop) {
        ItemStack stack = new ItemStack(ModContent.SEED.get());
        stack.set(ModContent.CROP, crop);
        return stack;
    }

    /** One seed for each crop, sorted by name. */
    public static List<ItemStack> all(HolderLookup.Provider registries) {
        return registries
                .lookupOrThrow(Crop.REGISTRY)
                .listElementIds()
                .sorted()
                .map(SeedItem::of)
                .toList();
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceKey<Crop> crop = stack.get(ModContent.CROP);
        return crop == null ? super.getName(stack) : Crop.displayName(crop);
    }
}
