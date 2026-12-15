package dev.extremecrops.gametest;

import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.ModContent;
import dev.extremecrops.block.CropSticksBlock;
import dev.extremecrops.block.CropSticksBlockEntity;
import dev.extremecrops.genetics.AllelePair;
import dev.extremecrops.genetics.Climate;
import dev.extremecrops.genetics.Genome;
import dev.extremecrops.genetics.NumericGene;
import dev.extremecrops.genetics.Trait;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ExtremeCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class CropSticksGameTests {
    private static final BlockPos FARMLAND = new BlockPos(0, 1, 0);
    private static final BlockPos STICKS = FARMLAND.above();

    @GameTest(template = "gametest_empty")
    public static void potatoCanBePlantedAndKeepsItsGenome(GameTestHelper helper) {
        CropSticksBlockEntity sticks = placeSticks(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        use(helper, player, new ItemStack(Items.STICK));
        helper.assertFalse(sticks.hasPlant(), "A stick is not a seed");

        ItemStack potatoes = new ItemStack(Items.POTATO, 2);
        use(helper, player, potatoes);
        helper.assertTrue(sticks.hasPlant(), "Potato was not planted");
        helper.assertValueEqual(potatoes.getCount(), 1, "potatoes left after planting");
        use(helper, player, potatoes);
        helper.assertValueEqual(potatoes.getCount(), 1, "potatoes left after using occupied sticks");

        Genome genome = sticks.genome().orElseThrow();
        helper.assertValueEqual(NumericGene.express(genome.growth()), 3, "expressed growth");

        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CropSticksBlockEntity reloaded = new CropSticksBlockEntity(sticks.getBlockPos(), sticks.getBlockState());
        reloaded.loadWithComponents(sticks.getUpdateTag(registries), registries);
        helper.assertValueEqual(reloaded.genome().orElseThrow(), genome, "genome after save and load");
        helper.succeed();
    }

    /** The recipe must be skipped without GuideME, because its result is an item of GuideME. */
    @GameTest(template = "gametest_empty")
    public static void guideBookHasARecipe(GameTestHelper helper) {
        boolean hasRecipe = helper.getLevel()
                .getRecipeManager()
                .byKey(ExtremeCrops.id("guide"))
                .isPresent();
        helper.assertValueEqual(hasRecipe, ModList.get().isLoaded("guideme"), "guide book has a recipe");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void breakingTakesOneSecondWithAnAxe(GameTestHelper helper) {
        placeSticks(helper);
        assertTicksToBreak(helper, ItemStack.EMPTY, 60);
        assertTicksToBreak(helper, new ItemStack(Items.NETHERITE_HOE), 60);
        assertTicksToBreak(helper, new ItemStack(Items.WOODEN_AXE), 20);
        assertTicksToBreak(helper, new ItemStack(Items.NETHERITE_AXE), 20);
        helper.succeed();
    }

    private static void assertTicksToBreak(GameTestHelper helper, ItemStack tool, int expected) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        float progress = helper.getBlockState(STICKS)
                .getDestroyProgress(player, helper.getLevel(), helper.absolutePos(STICKS));
        helper.assertValueEqual(Math.round(1 / progress), expected, "ticks to break with " + tool);
    }

    @GameTest(template = "gametest_empty")
    public static void losingTheSoilDropsSticksAndSeed(GameTestHelper helper) {
        placeSticks(helper);
        use(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(Items.POTATO));
        helper.setBlock(FARMLAND, Blocks.STONE);
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(ModContent.CROP_STICKS.get(), STICKS);
            helper.assertItemEntityCountIs(ModContent.CROP_STICKS_ITEM.get(), STICKS, 3, 1);
            helper.assertItemEntityCountIs(Items.POTATO, STICKS, 3, 1);
        });
    }

    @GameTest(template = "gametest_empty")
    public static void sticksStandOnDirtButNotOnStone(GameTestHelper helper) {
        for (Block soil : List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.FARMLAND)) {
            helper.setBlock(FARMLAND, soil);
            helper.assertTrue(canPlaceSticks(helper), "Sticks must stand on " + soil);
        }
        helper.setBlock(FARMLAND, Blocks.STONE);
        helper.assertFalse(canPlaceSticks(helper), "Sticks must not stand on stone");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void potatoNeedsFarmland(GameTestHelper helper) {
        CropSticksBlockEntity sticks = placeSticks(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.setBlock(FARMLAND, Blocks.DIRT);
        ItemStack potatoes = new ItemStack(Items.POTATO, 2);
        use(helper, player, potatoes);
        helper.assertFalse(sticks.hasPlant(), "Potato must not grow on dirt");
        helper.assertValueEqual(potatoes.getCount(), 2, "potatoes left after refused planting");

        helper.setBlock(FARMLAND, Blocks.FARMLAND);
        use(helper, player, potatoes);
        helper.assertTrue(sticks.hasPlant(), "Potato must grow on farmland");
        helper.setBlock(FARMLAND, Blocks.DIRT);
        helper.assertFalse(sticks.hasPlant(), "Potato must fall out when farmland turns to dirt");
        helper.assertBlockPresent(ModContent.CROP_STICKS.get(), STICKS);
        helper.assertItemEntityCountIs(Items.POTATO, STICKS, 3, 1);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void secondSticksMakeCrossedSticks(GameTestHelper helper) {
        CropSticksBlockEntity sticks = placeSticks(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertBlockProperty(STICKS, CropSticksBlock.CROSSED, false);
        ItemStack items = new ItemStack(ModContent.CROP_STICKS_ITEM.get(), 2);
        use(helper, player, items);
        helper.assertBlockProperty(STICKS, CropSticksBlock.CROSSED, true);
        helper.assertValueEqual(items.getCount(), 1, "crop sticks left after crossing");

        ItemStack potatoes = new ItemStack(Items.POTATO, 2);
        use(helper, player, potatoes);
        helper.assertFalse(sticks.hasPlant(), "Crossed sticks must not be planted");
        helper.assertValueEqual(potatoes.getCount(), 2, "potatoes left after refused planting");

        helper.getLevel().destroyBlock(helper.absolutePos(STICKS), true);
        helper.assertItemEntityCountIs(ModContent.CROP_STICKS_ITEM.get(), STICKS, 3, 2);
        helper.succeed();
    }

    private static boolean canPlaceSticks(GameTestHelper helper) {
        return ModContent.CROP_STICKS.get().defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(STICKS));
    }

    @GameTest(template = "gametest_empty")
    public static void dominanceDecidesTheExpressedValue(GameTestHelper helper) {
        assertExpressed(helper, 4, 6, 6); // both dominant: the higher one
        assertExpressed(helper, 5, 9, 5); // the dominant one hides the recessive one
        assertExpressed(helper, 9, 5, 5);
        assertExpressed(helper, 7, 8, 7);
        assertExpressed(helper, 8, 10, 9); // both recessive: the average
        assertExpressed(helper, 8, 9, 8);
        helper.assertValueEqual(
                Climate.express(new AllelePair<>(Climate.COLD, Climate.HOT)), Climate.TEMPERATE, "cold with hot");
        helper.assertValueEqual(Climate.express(AllelePair.purebred(Climate.HOT)), Climate.HOT, "purebred hot");
        helper.assertValueEqual(
                Trait.express(new AllelePair<>(Trait.NONE, Trait.FRUGAL)), Trait.NONE, "hidden frugal");
        helper.assertValueEqual(Trait.express(AllelePair.purebred(Trait.FRUGAL)), Trait.FRUGAL, "purebred frugal");
        helper.succeed();
    }

    private static void assertExpressed(GameTestHelper helper, int first, int second, int expected) {
        helper.assertValueEqual(
                NumericGene.express(new AllelePair<>(first, second)), expected, "[" + first + " | " + second + "]");
    }

    private static CropSticksBlockEntity placeSticks(GameTestHelper helper) {
        helper.setBlock(FARMLAND, Blocks.FARMLAND);
        helper.setBlock(STICKS, ModContent.CROP_STICKS.get());
        return helper.getBlockEntity(STICKS);
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(STICKS, player);
    }
}
