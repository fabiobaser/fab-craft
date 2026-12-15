package dev.extremecrops.compat.guideme;

import dev.extremecrops.ExtremeCrops;
import guideme.Guides;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The guide book, shown by GuideME. Its pages are in {@code assets/extremecrops/guides/extremecrops/guide}. Only use this
 * class if GuideME is loaded.
 */
public final class GuideBook {
    public static final ResourceLocation ID = ExtremeCrops.id("guide");

    private GuideBook() {}

    public static ItemStack item() {
        return Guides.createGuideItem(ID);
    }
}
