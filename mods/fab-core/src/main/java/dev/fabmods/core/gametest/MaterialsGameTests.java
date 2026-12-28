package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.fluid.ModFluids;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The materials of stages 2 to 7: clay moulds, building blocks, fluids and gases. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MaterialsGameTests {
    /**
     * Only Raw Rubber is in c:rubbers: the tag unlocks the Rubber crop of Mystical Agriculture, which so replaces only
     * the first step of the rubber chain. Six Raw Rubber make two Create belts.
     */
    @GameTest(template = "gametest_empty")
    public static void rawRubberIsTheOnlyCommonRubber(GameTestHelper helper) {
        var rubbers = net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "rubbers"));
        helper.assertTrue(new ItemStack(ModContent.RAW_RUBBER.get()).is(rubbers), "Raw Rubber is not in c:rubbers");
        for (Item other : List.of(ModContent.LATEX.get(), ModContent.RUBBER_COMPOUND.get(), ModContent.VULCANIZED_RUBBER.get())) {
            helper.assertFalse(new ItemStack(other).is(rubbers), other + " is in c:rubbers");
        }
        if (net.neoforged.fml.ModList.get().isLoaded("create")) {
            Item r = ModContent.RAW_RUBBER.get();
            ItemStack belts = craft(helper, grid(3, 2, r, r, r, r, r, r));
            helper.assertTrue(belts.getCount() == 2
                    && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(belts.getItem()).toString().equals("create:belt_connector"),
                    "Six Raw Rubber gave " + belts);
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fireClayShapesMoulds(GameTestHelper helper) {
        Item clay = ModContent.FIRE_CLAY.get();
        expectCraft(helper, grid(3, 2, clay, null, clay, clay, clay, clay), ModContent.UNFIRED_INGOT_MOULD.get());
        expectCraft(helper, grid(3, 2, clay, clay, clay, clay, clay, clay), ModContent.UNFIRED_PLATE_MOULD.get());
        expectCraft(helper, grid(1, 3, clay, clay, clay), ModContent.UNFIRED_ROD_MOULD.get());
        expectCraft(helper, grid(3, 3, null, clay, null, clay, null, clay, null, clay, null),
                ModContent.UNFIRED_GEAR_MOULD.get());
        expectCraft(helper, grid(3, 3, null, null, clay, null, clay, null, clay, null, null),
                ModContent.UNFIRED_BLADE_MOULD.get());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void unfiredMouldsFireInFurnace(GameTestHelper helper) {
        expectSmelt(helper, ModContent.UNFIRED_INGOT_MOULD.get(), ModContent.INGOT_MOULD.get());
        expectSmelt(helper, ModContent.UNFIRED_PLATE_MOULD.get(), ModContent.PLATE_MOULD.get());
        expectSmelt(helper, ModContent.UNFIRED_ROD_MOULD.get(), ModContent.ROD_MOULD.get());
        expectSmelt(helper, ModContent.UNFIRED_GEAR_MOULD.get(), ModContent.GEAR_MOULD.get());
        expectSmelt(helper, ModContent.UNFIRED_BLADE_MOULD.get(), ModContent.BLADE_MOULD.get());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void copperIngotsBindPlanks(GameTestHelper helper) {
        Item p = Items.OAK_PLANKS;
        Item i = Items.COPPER_INGOT;
        var input = grid(3, 3, p, i, p, i, null, i, p, i, p);
        ItemStack result = craft(helper, input);
        helper.assertTrue(result.is(ModContent.COPPER_BOUND_PLANKS_ITEM.get()) && result.getCount() == 4,
                "Planks and copper ingots gave " + result);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void boundPlanksDropThemselves(GameTestHelper helper) {
        for (Block block : List.of(ModContent.COPPER_BOUND_PLANKS.get(), ModContent.BRONZE_BOUND_PLANKS.get())) {
            BlockPos pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, block);
            var drops = Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(block.asItem()), block + " dropped " + drops);
        }
        helper.succeed();
    }

    /** Each fluid has a source, a flowing form, a block and a bucket that holds it, so pipes and tanks can use it. */
    @GameTest(template = "gametest_empty")
    public static void fluidsHaveBucketsAndBlocks(GameTestHelper helper) {
        helper.assertTrue(ModFluids.ALL.size() == 12, "Expected 12 fluids, got " + ModFluids.ALL.size());
        for (ModFluids.FabFluid fluid : ModFluids.ALL) {
            helper.assertTrue(fluid.source().get().getFluidType() == fluid.type().get(), fluid.name() + " type");
            helper.assertTrue(fluid.flowing().get().getSource() == fluid.source().get(), fluid.name() + " flowing");
            helper.assertTrue(fluid.bucket().get().content == fluid.source().get(), fluid.name() + " bucket");
            helper.assertTrue(fluid.source().get().getBucket() == fluid.bucket().get(), fluid.name() + " fluid's bucket");
            BlockPos pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, fluid.block().get());
            helper.assertTrue(helper.getLevel().getFluidState(helper.absolutePos(pos)).getType() == fluid.source().get(),
                    fluid.name() + " block holds no source");
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void casingsAndRefractoryBricksDropThemselves(GameTestHelper helper) {
        for (Block block : List.of(ModContent.REFRACTORY_BRICKS.get(), ModContent.RIVETED_IRON_CASING.get(),
                ModContent.STEEL_CASING.get(), ModContent.ALUMINIUM_CASING.get(), ModContent.TITANIUM_CASING.get())) {
            BlockPos pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, block);
            var drops = Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(block.asItem()), block + " dropped " + drops);
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fireBricksAndQuicklimeMakeRefractoryBricks(GameTestHelper helper) {
        Item b = ModContent.FIRE_BRICK.get();
        Item q = ModContent.QUICKLIME.get();
        ItemStack result = craft(helper, grid(3, 3, b, q, b, q, b, q, b, q, b));
        helper.assertTrue(result.is(ModContent.REFRACTORY_BRICKS_ITEM.get()) && result.getCount() == 4,
                "Fire bricks and quicklime gave " + result);
        helper.succeed();
    }

    /** Argon is a Mekanism chemical, so it exists only when Mekanism is loaded (the development runs load it). */
    @GameTest(template = "gametest_empty")
    public static void argonIsAMekanismChemical(GameTestHelper helper) {
        if (net.neoforged.fml.ModList.get().isLoaded("mekanism")) {
            helper.assertTrue(dev.fabmods.core.compat.mekanism.ModChemicals.ARGON.isBound(), "Argon is not registered");
        }
        helper.succeed();
    }

    /** With GuideME (the development runs load it), a book and a fire brick make the Fab Core guide. */
    @GameTest(template = "gametest_empty")
    public static void bookAndFireBrickMakeTheGuide(GameTestHelper helper) {
        if (net.neoforged.fml.ModList.get().isLoaded("guideme")) {
            ItemStack result = craft(helper, grid(2, 1, net.minecraft.world.item.Items.BOOK, ModContent.FIRE_BRICK.get()));
            ItemStack guide = dev.fabmods.core.compat.guideme.GuideBook.item();
            helper.assertTrue(ItemStack.isSameItemSameComponents(result, guide), "Book and fire brick gave " + result);
        }
        helper.succeed();
    }

    static CraftingInput grid(int w, int h, Item... items) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : items) {
            stacks.add(item == null ? ItemStack.EMPTY : new ItemStack(item));
        }
        return CraftingInput.of(w, h, stacks);
    }

    private static void expectCraft(GameTestHelper helper, CraftingInput input, Item expected) {
        ItemStack result = craft(helper, input);
        helper.assertTrue(result.is(expected), "Expected " + expected + " but crafting gave " + result);
    }

    private static void expectSmelt(GameTestHelper helper, Item input, Item expected) {
        var recipeInput = new SingleRecipeInput(new ItemStack(input));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, recipeInput, helper.getLevel())
                .map(r -> r.value().assemble(recipeInput, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(expected), "Smelting " + input + " gave " + result);
    }

    static ItemStack craft(GameTestHelper helper, CraftingInput input) {
        return helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
    }
}
