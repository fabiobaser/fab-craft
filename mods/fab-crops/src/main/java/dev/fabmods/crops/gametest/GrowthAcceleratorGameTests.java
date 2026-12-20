package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Trait;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The growth accelerators of Mystical Agriculture below the soil. Without MA there are none, and nothing is tested. */
@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class GrowthAcceleratorGameTests {
    private static final String MA = "mysticalagriculture";
    /** High up, so that there is room for a column of 54 accelerators below the soil. */
    private static final BlockPos SOIL = new BlockPos(1, 60, 1);
    private static final BlockPos STICKS = SOIL.above();
    private static final int COLUMN = 60;
    private static final ResourceKey<Crop> POTATO = ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato"));
    private static final List<String> TIERS =
            List.of("inferium", "prudentium", "tertium", "imperium", "supremium", "awakened_supremium");
    private static final float INFERIUM_BONUS = 0.1165F;

    @GameTest(template = "gametest_empty")
    public static void fullColumnRipensATier1CropWithGrowth10InOneGrowthTick(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        CropSticksBlockEntity sticks = plant(helper, 10);
        // 9 of each tier, the lower tiers nearest to the soil.
        int distance = 1;
        for (String tier : TIERS) {
            for (int i = 0; i < 9; i++) {
                helper.setBlock(SOIL.below(distance++), accelerator(tier));
            }
        }
        assertNear(helper, "acceleration of a full column", sticks.acceleration(), 73.85F, 0.01F);

        int interval = Settings.get(helper.getLevel().registryAccess()).growth().tickInterval();
        helper.assertValueEqual(interval, 40, "tick interval");
        // 480 s / 3.25 / 73.85 = 2 s = 40 game ticks.
        sticks.grow(interval - 1);
        helper.assertFalse(sticks.isRipe(), "Ripe before the growth tick");
        CropSticksBlockEntity fresh = plant(helper, 10);
        fresh.grow(interval);
        helper.assertTrue(fresh.isRipe(), "Not ripe after one growth tick of 2 seconds");
        clearColumn(helper);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void onlyAcceleratorsInRangeCountAndAtMostNineOfAKind(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        CropSticksBlockEntity sticks = plant(helper, 1);
        assertNear(helper, "without accelerators", sticks.acceleration(), 1, 0.0001F);

        // Gaps do not matter.
        helper.setBlock(SOIL.below(1), accelerator("inferium"));
        helper.setBlock(SOIL.below(5), accelerator("inferium"));
        assertNear(helper, "two with a gap", sticks.acceleration(), 1 + 2 * INFERIUM_BONUS, 0.0001F);

        // An Inferium Accelerator reaches 9 blocks.
        clearColumn(helper);
        helper.setBlock(SOIL.below(10), accelerator("inferium"));
        assertNear(helper, "out of range", sticks.acceleration(), 1, 0.0001F);
        helper.setBlock(SOIL.below(9), accelerator("inferium"));
        assertNear(helper, "at the edge of its range", sticks.acceleration(), 1 + INFERIUM_BONUS, 0.0001F);

        // A tenth Prudentium Accelerator is in range, but only 9 count.
        clearColumn(helper);
        for (int distance = 1; distance <= 10; distance++) {
            helper.setBlock(SOIL.below(distance), accelerator("prudentium"));
        }
        assertNear(helper, "ten of a kind", sticks.acceleration(), 1 + 9 * 0.2386F, 0.0001F);
        clearColumn(helper);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void acceleratedPlantsUseUpWaterFaster(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        CropSticksBlockEntity sticks = plant(helper, 1);
        helper.setBlock(SOIL.below(1), accelerator("inferium"));
        // 5 per minute without accelerators.
        sticks.grow(20 * 60);
        float expected = 100 - 5 * (1 + INFERIUM_BONUS);
        assertNear(helper, "moisture after a minute", sticks.soil().moisture(), expected, 0.001F);
        clearColumn(helper);
        helper.succeed();
    }

    private static CropSticksBlockEntity plant(GameTestHelper helper, int growth) {
        helper.setBlock(STICKS, Blocks.AIR);
        helper.setBlock(SOIL, Blocks.FARMLAND);
        helper.setBlock(STICKS, ModContent.CROP_STICKS.get());
        CropSticksBlockEntity sticks = helper.getBlockEntity(STICKS);
        sticks.plant(
                helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY).getOrThrow(POTATO),
                new Genome(
                        AllelePair.purebred(growth),
                        AllelePair.purebred(1),
                        AllelePair.purebred(1),
                        AllelePair.purebred(1),
                        AllelePair.purebred(Climate.TEMPERATE),
                        AllelePair.purebred(Trait.NONE)));
        sticks.improveSoil(new SoilAdditive(100, 100));
        return sticks;
    }

    private static Block accelerator(String tier) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(MA, tier + "_growth_accelerator"));
    }

    /** The column is outside the test structure, so the test removes it itself. */
    private static void clearColumn(GameTestHelper helper) {
        for (int distance = 1; distance <= COLUMN; distance++) {
            helper.setBlock(SOIL.below(distance), Blocks.AIR);
        }
    }

    private static void assertNear(GameTestHelper helper, String name, float value, float expected, float tolerance) {
        helper.assertTrue(Math.abs(value - expected) <= tolerance, name + ": " + value + " instead of " + expected);
    }
}
