package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class CreativeTabGameTests {
    /** The tab lists Fab Core's own items and the machine items Multiblocked2 registers for Fab Core. */
    @GameTest(template = "gametest_empty")
    public static void tabHoldsAllFabCoreItems(GameTestHelper helper) {
        CreativeModeTab tab = ModContent.TAB.get();
        var level = helper.getLevel();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()));
        var items = tab.getDisplayItems();
        helper.assertTrue(items.stream().anyMatch(stack -> stack.is(ModContent.FIRE_CLAY.get())),
                "The Fab Core tab has no Fire Clay");
        helper.assertTrue(items.stream().anyMatch(stack -> stack.is(ModContent.FIRE_BRICKS_ITEM.get())),
                "The Fab Core tab has no Fire Bricks");
        var vendingMachine = BuiltInRegistries.ITEM.get(FabCore.id("vending_machine"));
        helper.assertTrue(items.stream().anyMatch(stack -> stack.is(vendingMachine)),
                "The Fab Core tab has no vending machine");
        // besides Fab Core's items only the guide book, which is GuideME's item with Fab Core's guide id
        helper.assertTrue(items.stream().map(ItemStack::getItem).map(BuiltInRegistries.ITEM::getKey)
                        .allMatch(key -> key.getNamespace().equals(FabCore.MOD_ID) || key.toString().equals("guideme:guide")),
                "The Fab Core tab holds items of other mods");
        if (net.neoforged.fml.ModList.get().isLoaded("guideme")) {
            helper.assertTrue(items.stream().anyMatch(stack -> ItemStack.isSameItemSameComponents(stack,
                    dev.fabmods.core.compat.guideme.GuideBook.item())), "The Fab Core tab has no guide book");
        }
        helper.succeed();
    }
}
