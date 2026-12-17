package dev.fabmods.core.compat.guideme;

import dev.fabmods.core.FabCore;
import guideme.Guides;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The guide book of Fab Core's machines, shown by GuideME. Its pages are in {@code assets/fabcore/guides/fabcore/guide}.
 * Only use this class if GuideME is loaded.
 */
public final class GuideBook {
    public static final ResourceLocation ID = FabCore.id("guide");

    private GuideBook() {
    }

    public static ItemStack item() {
        return Guides.createGuideItem(ID);
    }
}
