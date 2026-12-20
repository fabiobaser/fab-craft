package dev.fabmods.core;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Items players never hold, such as the Create rotation inputs that Fab Core swaps in for a shaft: the item tag
 * {@code fabcore:hidden} takes them out of every creative tab. The tag is part of {@code c:hidden_from_recipe_viewers},
 * which hides them in EMI and other recipe viewers. A modpack changes the tag to hide more or fewer items.
 */
public final class HiddenItems {
    public static final TagKey<Item> HIDDEN = TagKey.create(Registries.ITEM, FabCore.id("hidden"));

    private HiddenItems() {
    }

    public static void register(IEventBus modEventBus) {
        // Last, so items that other listeners add to a tab are removed too.
        modEventBus.addListener(EventPriority.LOWEST, BuildCreativeModeTabContentsEvent.class, HiddenItems::onBuildTab);
    }

    private static void onBuildTab(BuildCreativeModeTabContentsEvent event) {
        List<ItemStack> parent = event.getParentEntries().stream().filter(s -> s.is(HIDDEN)).toList();
        List<ItemStack> search = event.getSearchEntries().stream().filter(s -> s.is(HIDDEN)).toList();
        parent.forEach(s -> event.remove(s, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
        search.forEach(s -> event.remove(s, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY));
    }
}
