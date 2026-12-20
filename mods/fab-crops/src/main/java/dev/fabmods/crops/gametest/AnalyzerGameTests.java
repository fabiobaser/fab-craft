package dev.fabmods.crops.gametest;

import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.analyzer.AnalyzerMenu;
import dev.fabmods.crops.analyzer.BreedingSticks;
import dev.fabmods.crops.block.CropSticksBlock;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.breeding.Forecast;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.NumericGene;
import dev.fabmods.crops.genetics.Trait;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class AnalyzerGameTests {
    /** Slots of the menu: two parents, 27 of the inventory, then the hotbar. */
    private static final int FIRST_HOTBAR_SLOT = 29;

    @GameTest(template = "gametest_empty")
    public static void forecastOfTwoParents(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        List<Breeding.Plant> parents = List.of(plant(helper, "wheat"), plant(helper, "potato"));
        Forecast forecast = Forecast.of(registries, parents, false, false);
        // The forecast has the same chances that breeding picks from, also of new crops.
        Chances<Holder.Reference<Crop>> crops =
                Breeding.cropsOfChild(registries, parents.get(0), parents.get(1), crop -> true);
        for (String name : List.of("wheat", "potato")) {
            assertNear(helper, name, forecast.crops().of(crop(helper, name)), crops.of(crop(helper, name)));
        }
        assertNear(helper, "wheat as often as potato",
                forecast.crops().of(crop(helper, "wheat")), forecast.crops().of(crop(helper, "potato")));
        double allCrops = forecast.crops().mostLikelyFirst().stream().mapToDouble(entry -> entry.getValue()).sum();
        assertNear(helper, "sum of all crops", allCrops, 1);

        // An allele is passed on as 9 if it is picked and does not mutate.
        assertNear(helper, "[9 | 9]", forecast.growth().of(AllelePair.purebred(9)), 0.45 * 0.45);
        assertNear(helper, "[9 | 9] with fertilizer",
                Forecast.of(registries, parents, true, false).growth().of(AllelePair.purebred(9)), 0.425 * 0.425);
        // Fertility is [10 | 10], and cannot go higher. Two alleles of 9 give 9, and so do 9 and 10.
        assertNear(helper, "Fertility 10", forecast.fertility().map(NumericGene::express).of(10), 0.95 * 0.95);
        // 30 % per 5 seconds, tried at each growth tick.
        int interval = Settings.get(registries).growth().tickInterval();
        assertNear(helper, "seconds", forecast.averageSeconds(), interval / 20.0 / (1 - Math.pow(0.7, interval / 100.0)));
        double sum = forecast.trait().mostLikelyFirst().stream().mapToDouble(entry -> entry.getValue()).sum();
        assertNear(helper, "sum of all traits", sum, 1);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void forecastOfOneParentIsACopy(GameTestHelper helper) {
        Breeding.Plant potato = plant(helper, "potato");
        Forecast forecast = Forecast.of(helper.getLevel().registryAccess(), List.of(potato), true, false);
        assertNear(helper, "potato", forecast.crops().of(potato.crop()), 1);
        assertNear(helper, "growth", forecast.growth().of(potato.genome().growth()), 1);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void analyzerTakesSeedsAndGivesThemBack(GameTestHelper helper) {
        // Only a server player gets items back from a menu.
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        Breeding.Plant bred = plant(helper, "wheat");
        ItemStack bredSeed = bred.crop().value().seedWith(bred.crop().key(), bred.genome());
        player.getInventory().setItem(0, new ItemStack(Items.POTATO, 5));
        player.getInventory().setItem(1, bredSeed.copy());
        player.getInventory().setItem(2, new ItemStack(Items.DIRT, 5));
        AnalyzerMenu menu = new AnalyzerMenu(1, player.getInventory());

        menu.quickMoveStack(player, FIRST_HOTBAR_SLOT + 2);
        helper.assertTrue(menu.parents().isEmpty(), "Dirt is not a seed");
        menu.quickMoveStack(player, FIRST_HOTBAR_SLOT);
        helper.assertValueEqual(player.getInventory().getItem(0).getCount(), 4, "potatoes left");
        menu.quickMoveStack(player, FIRST_HOTBAR_SLOT + 1);
        Breeding.Plant potato =
                new Breeding.Plant(crop(helper, "potato"), crop(helper, "potato").value().genome());
        helper.assertValueEqual(menu.parents(), List.of(potato, bred), "parents");

        menu.quickMoveStack(player, 0);
        helper.assertValueEqual(player.getInventory().getItem(0).getCount(), 5, "potatoes after taking one back");
        menu.quickMoveStack(player, FIRST_HOTBAR_SLOT);
        menu.removed(player);
        helper.assertValueEqual(player.getInventory().countItem(Items.POTATO), 5, "potatoes after closing");
        helper.assertValueEqual(player.getInventory().countItem(ModContent.SEED.get()), 1, "bred seeds after closing");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void plantsAreSelectedInTheWorld(GameTestHelper helper) {
        Breeding.Plant wheat = plant(helper, "wheat");
        Breeding.Plant potato = plant(helper, "potato");
        Breeding.Plant carrot = plant(helper, "carrot");
        BlockPos a = new BlockPos(0, 2, 0);
        BlockPos b = new BlockPos(2, 2, 2);
        BlockPos c = new BlockPos(0, 2, 2);
        CropSticksBlockEntity ripe = sticks(helper, a, wheat);
        ripe.grow(1_000_000);
        sticks(helper, b, potato);
        sticks(helper, c, carrot);
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        player.getInventory().setItem(2, new ItemStack(Items.CARROT));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.CROP_ANALYZER.get()));
        AnalyzerMenu menu = new AnalyzerMenu(1, player.getInventory());

        click(helper, player, a);
        helper.assertTrue(ripe.isRipe(), "The analyzer must not harvest");
        click(helper, player, b);
        helper.assertValueEqual(menu.parents(), List.of(wheat, potato), "parents after two clicks");
        click(helper, player, a);
        helper.assertValueEqual(menu.parents(), List.of(potato), "parents after deselecting one");

        menu.quickMoveStack(player, FIRST_HOTBAR_SLOT + 2);
        helper.assertValueEqual(menu.parents().getLast(), potato, "second parent together with a seed");
        helper.assertValueEqual(menu.parents().size(), 2, "number of parents together with a seed");
        menu.quickMoveStack(player, 0);

        click(helper, player, a);
        click(helper, player, c);
        helper.assertValueEqual(menu.parents(), List.of(carrot), "a third plant starts a new selection");

        helper.setBlock(c, Blocks.AIR);
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(menu.parents().isEmpty(), "A broken plant must not stay selected");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void analyzerKnowsWhetherThePlantsAreFertilized(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 2, 0);
        BlockPos b = new BlockPos(2, 2, 2);
        sticks(helper, a, plant(helper, "wheat")).improveSoil(new SoilAdditive(0, 60));
        CropSticksBlockEntity second = sticks(helper, b, plant(helper, "potato"));
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        player.getInventory().setItem(2, new ItemStack(Items.CARROT));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.CROP_ANALYZER.get()));
        AnalyzerMenu menu = new AnalyzerMenu(1, player.getInventory());

        click(helper, player, a);
        helper.assertFalse(menu.fertilized(), "One plant has no other parent that can pay");
        click(helper, player, b);
        helper.assertFalse(menu.fertilized(), "The second plant has no nutrients");
        second.improveSoil(new SoilAdditive(0, 60));
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(menu.fertilized(), "Both plants have enough nutrients");
        menu.quickMoveStack(player, FIRST_HOTBAR_SLOT + 2);
        helper.assertFalse(menu.fertilized(), "A seed has no nutrients");
        menu.removed(player);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void soilComesFromTheSelectedCrossedSticks(GameTestHelper helper) {
        // The crossed sticks need not be in a line between the parents.
        BlockPos a = new BlockPos(0, 2, 0);
        BlockPos b = new BlockPos(3, 2, 0);
        BlockPos child = new BlockPos(1, 2, 2);
        BlockPos other = new BlockPos(3, 2, 3);
        sticks(helper, a, plant(helper, "wheat"));
        sticks(helper, b, plant(helper, "potato"));
        BlockState crossed = ModContent.CROP_STICKS.get().defaultBlockState().setValue(CropSticksBlock.CROSSED, true);
        helper.setBlock(child.below(), Blocks.FARMLAND);
        helper.setBlock(child, crossed);
        helper.setBlock(other.below(), Blocks.MYCELIUM);
        helper.setBlock(other, crossed);
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.CROP_ANALYZER.get()));
        AnalyzerMenu menu = new AnalyzerMenu(1, player.getInventory());

        click(helper, player, a);
        click(helper, player, child);
        helper.assertTrue(BreedingSticks.heldBy(player).isEmpty(), "Crossed sticks come after both parents");
        click(helper, player, b);
        helper.assertTrue(menu.soil().isEmpty(), "Without crossed sticks the soil is unknown");

        click(helper, player, child);
        helper.assertValueEqual(
                menu.soil().map(BlockState::getBlock), Optional.of(Blocks.FARMLAND), "soil of the selected sticks");
        click(helper, player, other);
        helper.assertValueEqual(
                menu.soil().map(BlockState::getBlock), Optional.of(Blocks.MYCELIUM), "soil of other selected sticks");
        click(helper, player, other);
        helper.assertTrue(menu.soil().isEmpty(), "Deselected sticks have no soil");

        click(helper, player, child);
        click(helper, player, a);
        helper.assertTrue(BreedingSticks.heldBy(player).isEmpty(), "A change of the parents forgets the sticks");

        click(helper, player, a);
        click(helper, player, child);
        helper.setBlock(child, ModContent.CROP_STICKS.get());
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(BreedingSticks.heldBy(player).isEmpty(), "Sticks that are no longer crossed are forgotten");
        menu.removed(player);
        helper.succeed();
    }

    private static CropSticksBlockEntity sticks(GameTestHelper helper, BlockPos pos, Breeding.Plant plant) {
        helper.setBlock(pos.below(), Blocks.FARMLAND);
        helper.setBlock(pos, ModContent.CROP_STICKS.get());
        CropSticksBlockEntity sticks = helper.getBlockEntity(pos);
        sticks.plant(plant.crop(), plant.genome());
        return sticks;
    }

    /** The complete way of a right-click, in which the item can come before the block. */
    private static void click(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        BlockPos target = helper.absolutePos(pos);
        player.gameMode.useItemOn(
                player,
                helper.getLevel(),
                player.getMainHandItem(),
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false));
    }

    private static void assertNear(GameTestHelper helper, String name, double value, double expected) {
        helper.assertTrue(Math.abs(value - expected) < 0.0001, name + ": " + value + " instead of " + expected);
    }

    /** With a hidden 9 for Growth. */
    private static Breeding.Plant plant(GameTestHelper helper, String crop) {
        return new Breeding.Plant(
                crop(helper, crop),
                new Genome(
                        new AllelePair<>(5, 9),
                        AllelePair.purebred(3),
                        AllelePair.purebred(10),
                        AllelePair.purebred(6),
                        AllelePair.purebred(Climate.TEMPERATE),
                        AllelePair.purebred(Trait.NONE)));
    }

    private static Holder.Reference<Crop> crop(GameTestHelper helper, String name) {
        return helper.getLevel()
                .registryAccess()
                .lookupOrThrow(Crop.REGISTRY)
                .getOrThrow(ResourceKey.create(Crop.REGISTRY, FabCrops.id(name)));
    }
}
