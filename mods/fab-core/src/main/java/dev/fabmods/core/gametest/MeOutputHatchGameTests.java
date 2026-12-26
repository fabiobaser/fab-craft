package dev.fabmods.core.gametest;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.StorageCells;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandler;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ae2.MeOutputTrait;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MeOutputHatchGameTests {
    private static MeOutputTrait hatch(GameTestHelper helper, BlockPos rel) {
        return HatchAutoIOGameTests.trait(HatchAutoIOGameTests.place(helper, rel, "me_output_hatch"), MeOutputTrait.class);
    }

    @SuppressWarnings("unchecked")
    private static List<SizedIngredient> outputItems(MeOutputTrait trait, ItemStack stack, boolean simulate) {
        var handler = (IRecipeHandler<SizedIngredient>) trait.getRecipeHandlerTraits().get(0);
        return handler.handleRecipeInner(IO.OUT, null, new ArrayList<>(List.of(SizedIngredient.of(stack.getItem(), stack.getCount()))), null, simulate);
    }

    /** Products go into the cell; without a cell, or with a full cell, they do not fit and the machine waits. */
    @GameTest(template = "gametest_empty")
    public static void productsGoIntoTheCell(GameTestHelper helper) {
        MeOutputTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        helper.assertTrue(outputItems(trait, new ItemStack(Items.IRON_INGOT, 10), true) != null, "Without a cell nothing should fit");
        helper.assertFalse(trait.takesProducts(), "Without a cell the hatch takes nothing");
        trait.cell.setStackInSlot(0, AEItems.ITEM_CELL_1K.stack());
        helper.assertTrue(outputItems(trait, new ItemStack(Items.IRON_INGOT, 10), true) == null, "10 iron should fit into the cell");
        helper.assertTrue(trait.storage().getAvailableStacks().isEmpty(), "Simulating should not put anything in");
        helper.assertTrue(outputItems(trait, new ItemStack(Items.IRON_INGOT, 10), false) == null, "10 iron should go in");
        long iron = trait.storage().getAvailableStacks().get(AEItemKey.of(Items.IRON_INGOT));
        helper.assertTrue(iron == 10, "The cell should hold 10 iron, holds " + iron);
        helper.succeed();
    }

    /** A fluid cell takes fluid products; an item cell does not. */
    @GameTest(template = "gametest_empty")
    @SuppressWarnings("unchecked")
    public static void fluidProductsNeedAFluidCell(GameTestHelper helper) {
        MeOutputTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        var handler = (IRecipeHandler<SizedFluidIngredient>) trait.getRecipeHandlerTraits().get(1);
        trait.cell.setStackInSlot(0, AEItems.ITEM_CELL_1K.stack());
        var water = new ArrayList<>(List.of(SizedFluidIngredient.of(new FluidStack(Fluids.WATER, 1000))));
        helper.assertTrue(handler.handleRecipeInner(IO.OUT, null, water, null, true) != null, "An item cell should not take water");
        trait.cell.setStackInSlot(0, AEItems.FLUID_CELL_1K.stack());
        helper.assertTrue(handler.handleRecipeInner(IO.OUT, null, new ArrayList<>(water), null, false) == null, "A fluid cell should take water");
        long mb = trait.storage().getAvailableStacks().get(AEFluidKey.of(Fluids.WATER));
        helper.assertTrue(mb == 1000, "The cell should hold 1000 mB water, holds " + mb);
        helper.succeed();
    }

    /** The item entities in the test area. */
    static List<ItemStack> dropped(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(BlockPos.ZERO)).inflate(8)).stream().map(e -> e.getItem()).toList();
    }

    /** Only storage cells go into the slot; the cell drops once, with what it holds, when the hatch is broken. */
    @GameTest(template = "gametest_empty")
    public static void theCellDropsWithItsContents(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        MeOutputTrait trait = hatch(helper, rel);
        helper.assertFalse(trait.cell.isItemValid(0, new ItemStack(Items.DIRT)), "Dirt is no storage cell");
        trait.cell.setStackInSlot(0, AEItems.ITEM_CELL_1K.stack());
        outputItems(trait, new ItemStack(Items.COPPER_INGOT, 20), false);
        var player = TestPlayers.create(helper.getLevel(), helper.absolutePos(rel)); // broken by a player in survival: the block's loot drops too
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.gameMode.destroyBlock(helper.absolutePos(rel));
        List<ItemStack> cells = dropped(helper).stream().filter(s -> s.is(AEItems.ITEM_CELL_1K.asItem())).toList();
        helper.assertTrue(cells.size() == 1, "The cell should drop once, dropped " + dropped(helper));
        long copper = StorageCells.getCellInventory(cells.get(0), null).getAvailableStacks().get(AEItemKey.of(Items.COPPER_INGOT));
        helper.assertTrue(copper == 20, "The dropped cell should hold 20 copper, holds " + copper);
        helper.assertTrue(dropped(helper).stream().anyMatch(s -> s.is(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(FabCore.id("me_output_hatch")))),
                "The hatch itself should drop, dropped " + dropped(helper));
        helper.succeed();
    }

    /** Removed without loot (as in creative), the cell still drops. */
    @GameTest(template = "gametest_empty")
    public static void theCellDropsInCreativeToo(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        MeOutputTrait trait = hatch(helper, rel);
        trait.cell.setStackInSlot(0, AEItems.ITEM_CELL_1K.stack());
        helper.getLevel().removeBlock(helper.absolutePos(rel), false);
        helper.assertTrue(dropped(helper).stream().filter(s -> s.is(AEItems.ITEM_CELL_1K.asItem())).count() == 1,
                "The cell should drop, dropped " + dropped(helper));
        helper.succeed();
    }

    /** With a network next to it (a creative energy cell and a drive), the hatch moves the cell's contents into it. */
    @GameTest(template = "gametest_empty", timeoutTicks = 100)
    public static void theHatchMovesIntoTheNetwork(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 1), AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(new BlockPos(2, 1, 1), AEBlocks.DRIVE.block());
        var drive = (DriveBlockEntity) helper.getBlockEntity(new BlockPos(2, 1, 1));
        drive.getInternalInventory().insertItem(0, AEItems.ITEM_CELL_1K.stack(), false);
        MeOutputTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        trait.cell.setStackInSlot(0, AEItems.ITEM_CELL_1K.stack());
        trait.storage().insert(AEItemKey.of(Items.GOLD_INGOT), 12, Actionable.MODULATE, IActionSource.empty());
        helper.succeedWhen(() -> {
            var network = drive.getCellInventory(0);
            long gold = network == null ? 0 : network.getAvailableStacks().get(AEItemKey.of(Items.GOLD_INGOT));
            helper.assertTrue(gold == 12, "The drive should hold 12 gold, holds " + gold + " (online: " + trait.isOnline() + ")");
            helper.assertTrue(trait.storage().getAvailableStacks().isEmpty(), "The hatch's cell should be empty");
        });
    }

    /** A chemical cell of Applied Mekanistics takes chemical products. */
    @GameTest(template = "gametest_empty")
    @SuppressWarnings("unchecked")
    public static void chemicalProductsGoIntoAChemicalCell(GameTestHelper helper) {
        MeOutputTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        var handler = (IRecipeHandler<mekanism.api.recipes.ingredients.ChemicalStackIngredient>) trait.getRecipeHandlerTraits().get(2);
        var steam = mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(net.minecraft.resources.ResourceLocation.parse("mekanism:steam"));
        var products = new ArrayList<>(List.of(mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess.chemicalStack().from(steam, 500)));
        trait.cell.setStackInSlot(0, AEItems.ITEM_CELL_1K.stack());
        helper.assertTrue(handler.handleRecipeInner(IO.OUT, null, products, null, true) != null, "An item cell should not take steam");
        trait.cell.setStackInSlot(0, new ItemStack(me.ramidzkh.mekae2.AMItems.CHEMICAL_CELL_1K.get()));
        helper.assertTrue(handler.handleRecipeInner(IO.OUT, null, new ArrayList<>(products), null, false) == null, "A chemical cell should take steam");
        long held = trait.storage().getAvailableStacks().get(me.ramidzkh.mekae2.ae2.MekanismKey.of(
                new mekanism.api.chemical.ChemicalStack(mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(steam), 1)));
        helper.assertTrue(held == 500, "The cell should hold 500 mB steam, holds " + held);
        helper.succeed();
    }
}
