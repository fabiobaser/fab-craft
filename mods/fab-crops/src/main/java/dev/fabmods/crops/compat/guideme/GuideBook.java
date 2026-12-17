package dev.fabmods.crops.compat.guideme;

import dev.fabmods.crops.FabCrops;
import guideme.Guides;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The guide book, shown by GuideME. Its pages are in {@code assets/fabcrops/guides/fabcrops/guide}. Only use this
 * class if GuideME is loaded.
 */
public final class GuideBook {
    public static final ResourceLocation ID = FabCrops.id("guide");

    private GuideBook() {}

    public static ItemStack item() {
        return Guides.createGuideItem(ID);
    }
}
