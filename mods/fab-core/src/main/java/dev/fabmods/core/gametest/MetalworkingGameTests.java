package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.metalworking.MetalworkingMenu;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Metalworking Bench: metal parts by hand, with a tool that wears, and no automation. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MetalworkingGameTests {
    private static final BlockPos BENCH = new BlockPos(1, 1, 1);

    @GameTest(template = "gametest_empty")
    public static void twoIngotsAndTheHammerMakeAPlate(GameTestHelper helper) {
        if (!ftbMaterials(helper)) {
            return;
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        MetalworkingMenu menu = bench(helper, player);
        menu.materialSlot.set(new ItemStack(Items.COPPER_INGOT, 5));
        menu.toolSlot.set(new ItemStack(ModContent.HAMMER.get()));
        select(helper, menu, player, "ftbmaterials:copper_plate");
        ItemStack part = menu.resultSlot.getItem();
        helper.assertTrue(part.is(ftb("copper_plate")), "The result is " + part);
        menu.clicked(MetalworkingMenu.RESULT_SLOT, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(ftb("copper_plate")), "The player holds " + menu.getCarried());
        helper.assertTrue(menu.materialSlot.getItem().getCount() == 3, "Left: " + menu.materialSlot.getItem());
        helper.assertTrue(menu.toolSlot.getItem().getDamageValue() == 1, "Hammer damage " + menu.toolSlot.getItem().getDamageValue());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theWrongToolMakesNothing(GameTestHelper helper) {
        if (!ftbMaterials(helper)) {
            return;
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        MetalworkingMenu menu = bench(helper, player);
        menu.materialSlot.set(new ItemStack(Items.IRON_INGOT, 4));
        menu.toolSlot.set(new ItemStack(ModContent.FILE.get()));
        select(helper, menu, player, "ftbmaterials:iron_gear");
        helper.assertTrue(menu.resultSlot.getItem().isEmpty(), "A file made " + menu.resultSlot.getItem());
        menu.toolSlot.set(new ItemStack(ModContent.HAMMER.get()));
        helper.assertTrue(menu.resultSlot.getItem().is(ftb("iron_gear")), "A hammer made " + menu.resultSlot.getItem());
        menu.materialSlot.set(new ItemStack(Items.IRON_INGOT, 3));
        helper.assertTrue(menu.resultSlot.getItem().isEmpty(), "Three ingots made " + menu.resultSlot.getItem());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void shiftClickMakesAsManyAsPossible(GameTestHelper helper) {
        if (!ftbMaterials(helper)) {
            return;
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        MetalworkingMenu menu = bench(helper, player);
        menu.materialSlot.set(new ItemStack(Items.COPPER_INGOT, 7));
        ItemStack hammer = new ItemStack(ModContent.HAMMER.get());
        hammer.setDamageValue(hammer.getMaxDamage() - 2);
        menu.toolSlot.set(hammer);
        select(helper, menu, player, "ftbmaterials:copper_plate");
        menu.clicked(MetalworkingMenu.RESULT_SLOT, 0, ClickType.QUICK_MOVE, player);
        int plates = player.getInventory().countItem(ftb("copper_plate"));
        helper.assertTrue(plates == 2, "Shift-click made " + plates + " plates");
        helper.assertTrue(menu.toolSlot.getItem().isEmpty(), "The hammer with two uses left did not break");
        helper.assertTrue(menu.materialSlot.getItem().getCount() == 3, "Left: " + menu.materialSlot.getItem());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void rodsBecomeWireWithTheDrawPlate(GameTestHelper helper) {
        if (!ftbMaterials(helper)) {
            return;
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        MetalworkingMenu menu = bench(helper, player);
        menu.materialSlot.set(new ItemStack(ftb("copper_rod"), 1));
        menu.toolSlot.set(new ItemStack(ModContent.DRAW_PLATE.get()));
        helper.assertTrue(menu.recipes().size() == 1, "A copper rod can become " + menu.recipes().size() + " forms");
        select(helper, menu, player, "ftbmaterials:copper_wire");
        helper.assertTrue(menu.resultSlot.getItem().is(ftb("copper_wire")), "The result is " + menu.resultSlot.getItem());
        helper.succeed();
    }

    /** Every metal is in, the late ones too: steel, aluminium and titanium plates come from the bench as well. */
    @GameTest(template = "gametest_empty")
    public static void everyMetalHasItsParts(GameTestHelper helper) {
        if (!ftbMaterials(helper)) {
            return;
        }
        var recipes = helper.getLevel().getRecipeManager().getAllRecipesFor(ModContent.METALWORKING.get());
        for (String part : new String[] {"steel_plate", "aluminum_rod", "titanium_gear", "bronze_blade", "tin_wire"}) {
            Item item = ftb(part);
            helper.assertTrue(recipes.stream().anyMatch(holder -> holder.value().result().is(item)), "No bench recipe for " + part);
        }
        helper.succeed();
    }

    /** No hoppers, pipes or AE2: the bench offers no item handler, and its recipes are no crafting recipes. */
    @GameTest(template = "gametest_empty")
    public static void theBenchCannotBeAutomated(GameTestHelper helper) {
        helper.setBlock(BENCH, ModContent.METALWORKING_BENCH.get());
        BlockPos pos = helper.absolutePos(BENCH);
        for (var side : net.minecraft.core.Direction.values()) {
            helper.assertTrue(helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos, side) == null,
                    "The bench has an item handler on " + side);
        }
        helper.assertTrue(helper.getLevel().getBlockEntity(pos) == null, "The bench has a block entity");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void copperAndSticksMakeTheTools(GameTestHelper helper) {
        Item c = Items.COPPER_INGOT;
        Item s = Items.STICK;
        Item p = Items.OAK_PLANKS;
        expect(helper, MaterialsGameTests.grid(2, 3, c, c, c, s, null, s), ModContent.HAMMER.get());
        expect(helper, MaterialsGameTests.grid(1, 3, c, c, s), ModContent.FILE.get());
        expect(helper, MaterialsGameTests.grid(3, 3, null, c, null, c, s, c, null, c, null), ModContent.DRAW_PLATE.get());
        expect(helper, MaterialsGameTests.grid(3, 3, c, c, c, p, p, p, p, null, p), ModContent.METALWORKING_BENCH_ITEM.get());
        helper.assertTrue(new ItemStack(ModContent.HAMMER.get()).getMaxDamage() == 128, "The hammer lasts not 128 uses");
        helper.succeed();
    }

    private static void expect(GameTestHelper helper, net.minecraft.world.item.crafting.CraftingInput input, Item expected) {
        ItemStack result = MaterialsGameTests.craft(helper, input);
        helper.assertTrue(result.is(expected), "Expected " + expected + ", got " + result);
    }

    private static boolean ftbMaterials(GameTestHelper helper) {
        if (!ModList.get().isLoaded("ftbmaterials")) {
            helper.succeed();
            return false;
        }
        return true;
    }

    private static MetalworkingMenu bench(GameTestHelper helper, Player player) {
        helper.setBlock(BENCH, ModContent.METALWORKING_BENCH.get());
        player.setPos(helper.absoluteVec(BENCH.above().getCenter()));
        MetalworkingMenu menu = new MetalworkingMenu(1, player.getInventory(),
                ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BENCH)));
        player.containerMenu = menu;
        return menu;
    }

    private static void select(GameTestHelper helper, MetalworkingMenu menu, Player player, String result) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(result));
        for (int i = 0; i < menu.recipes().size(); i++) {
            MetalworkingRecipe recipe = menu.recipes().get(i).value();
            if (recipe.result().is(item)) {
                menu.clickMenuButton(player, i);
                return;
            }
        }
        helper.fail("The bench offers no " + result + " for " + menu.materialSlot.getItem());
    }

    private static Item ftb(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ftbmaterials", path));
    }
}
