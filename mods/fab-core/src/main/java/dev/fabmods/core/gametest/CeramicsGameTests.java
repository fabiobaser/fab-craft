package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The fire clay chain of stage 1: clay, sand and gravel, fire clay, unfired fire brick, fire brick, fire bricks. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class CeramicsGameTests {
    @GameTest(template = "gametest_empty")
    public static void claySandAndGravelMakeFireClay(GameTestHelper helper) {
        var input = CraftingInput.of(3, 1, List.of(new ItemStack(Items.CLAY_BALL), new ItemStack(Items.SAND),
                new ItemStack(Items.GRAVEL)));
        ItemStack result = craft(helper, input);
        helper.assertTrue(result.is(ModContent.FIRE_CLAY.get()) && result.getCount() == 2,
                "Clay ball + sand + gravel gave " + result);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fireClayMakesUnfiredFireBrick(GameTestHelper helper) {
        var input = CraftingInput.of(1, 1, List.of(new ItemStack(ModContent.FIRE_CLAY.get())));
        ItemStack result = craft(helper, input);
        helper.assertTrue(result.is(ModContent.UNFIRED_FIRE_BRICK.get()), "Fire clay gave " + result);
        helper.succeed();
    }

    /** Firing by hand in the vanilla furnace is meant to be slow: twice the time of a vanilla brick. */
    @GameTest(template = "gametest_empty")
    public static void unfiredFireBrickFiresSlowlyInFurnace(GameTestHelper helper) {
        var input = new SingleRecipeInput(new ItemStack(ModContent.UNFIRED_FIRE_BRICK.get()));
        var recipe = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, input, helper.getLevel())
                .orElseThrow(() -> new AssertionError("No smelting recipe for the unfired fire brick"));
        ItemStack result = recipe.value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModContent.FIRE_BRICK.get()), "Smelting gave " + result);
        helper.assertTrue(recipe.value().getCookingTime() > 200,
                "Firing takes " + recipe.value().getCookingTime() + " ticks, not longer than a vanilla brick");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fourFireBricksMakeTheBlock(GameTestHelper helper) {
        var brick = new ItemStack(ModContent.FIRE_BRICK.get());
        var input = CraftingInput.of(2, 2, List.of(brick.copy(), brick.copy(), brick.copy(), brick.copy()));
        ItemStack result = craft(helper, input);
        helper.assertTrue(result.is(ModContent.FIRE_BRICKS_ITEM.get()), "Four fire bricks gave " + result);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fireBricksDropThemselves(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModContent.FIRE_BRICKS.get());
        var drops = Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModContent.FIRE_BRICKS_ITEM.get()),
                "Fire bricks dropped " + drops);
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, CraftingInput input) {
        return helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
    }
}
