package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.block.CropSticksBlock;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Trait;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class SoilGameTests {
    private static final BlockPos STICKS = new BlockPos(1, 2, 1);
    private static final int ONE_MINUTE = 1200;
    /** So many that the tolerance of the shares is more than five standard deviations. */
    private static final int CHILDREN = 40_000;
    private static final SoilAdditive WATER = new SoilAdditive(100, 0);
    private static final SoilAdditive FULL = new SoilAdditive(100, 100);

    @GameTest(template = "gametest_empty")
    public static void dryPlantsGrowSlower(GameTestHelper helper) {
        // Half the speed, and 5 % of the normal speed back for each point of Resilience.
        assertSpeed(helper, genome(1, 1, 1, Trait.NONE), new SoilAdditive(0, 0), 0.55);
        assertSpeed(helper, genome(1, 1, 6, Trait.NONE), new SoilAdditive(0, 0), 0.8);
        assertSpeed(helper, genome(1, 1, 10, Trait.NONE), new SoilAdditive(0, 0), 1);
        assertSpeed(helper, genome(1, 1, 1, Trait.NONE), new SoilAdditive(1, 0), 1);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void nutrientDemandIsGrowthPlusYieldLessFrugal(GameTestHelper helper) {
        // The EMI crop view shows this number, so it must be the one the sticks use.
        Settings.Soil soil = Settings.get(helper.getLevel().registryAccess()).soil();
        helper.assertValueEqual(soil.nutrientDemand(genome(3, 4, 1, Trait.NONE)), 7, "growth 3 and yield 4");
        helper.assertValueEqual(soil.nutrientDemand(genome(3, 4, 1, Trait.FRUGAL)), 3, "frugal");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void onlyDemandingPlantsNeedNutrients(GameTestHelper helper) {
        // Growth 3 is 1.5 times as fast, Growth 4 is 1.75 times as fast.
        assertSpeed(helper, genome(3, 3, 1, Trait.NONE), WATER, 1.5);
        assertSpeed(helper, genome(4, 3, 1, Trait.NONE), WATER, 1.75 / 2);
        assertSpeed(helper, genome(4, 3, 1, Trait.NONE), FULL, 1.75);
        assertSpeed(helper, genome(4, 6, 1, Trait.FRUGAL), WATER, 1.75);
        assertSpeed(helper, genome(4, 7, 1, Trait.FRUGAL), WATER, 1.75 / 2);
        helper.succeed();
    }

    /** Compares the progress of a minute with the 1/8 of a potato at Growth 1 (480 seconds). */
    private static void assertSpeed(GameTestHelper helper, Genome genome, SoilAdditive supply, double expected) {
        CropSticksBlockEntity sticks = plant(helper, Blocks.FARMLAND.defaultBlockState(), genome);
        sticks.improveSoil(supply);
        helper.assertValueEqual(
                sticks.isDry() || sticks.isUnderfed(),
                expected < 1 + (genome.growth().first() - 1) * 0.25 - 0.001,
                "warning for " + genome + " with " + supply);
        sticks.grow(ONE_MINUTE);
        double speed = sticks.progress() * 8;
        helper.assertTrue(
                Math.abs(speed - expected) < 0.001, genome + " with " + supply + " has speed " + speed + ", not " + expected);
    }

    @GameTest(template = "gametest_empty")
    public static void growingUsesWaterAndNutrients(GameTestHelper helper) {
        CropSticksBlockEntity sticks =
                plant(helper, Blocks.FARMLAND.defaultBlockState(), genome(10, 10, 1, Trait.NONE));
        sticks.improveSoil(FULL);
        sticks.grow(ONE_MINUTE);
        assertNear(helper, "moisture", sticks.soil().moisture(), 95);
        // The demand is 20, and the ground gives 6: 14 x 0.15.
        assertNear(helper, "nutrients", sticks.soil().nutrients(), 97.9);

        sticks.grow(20 * ONE_MINUTE);
        helper.assertTrue(sticks.isRipe(), "The plant must be ripe");
        float left = sticks.soil().nutrients();
        sticks.grow(ONE_MINUTE);
        assertNear(helper, "nutrients of a ripe plant", sticks.soil().nutrients(), left);

        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CropSticksBlockEntity reloaded = new CropSticksBlockEntity(sticks.getBlockPos(), sticks.getBlockState());
        reloaded.loadWithComponents(sticks.saveWithoutMetadata(registries), registries);
        helper.assertValueEqual(reloaded.soil(), sticks.soil(), "soil values after save and load");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void unbredCropsNeedNoFertilizer(GameTestHelper helper) {
        helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY).listElements().forEach(crop -> {
            CropSticksBlockEntity sticks = sticks(helper, STICKS, Blocks.FARMLAND.defaultBlockState(), false);
            sticks.plant(crop, crop.value().genome());
            helper.assertFalse(sticks.isUnderfed(), crop.key() + " needs fertilizer without breeding");
        });
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void richSoilGivesMoreNutrients(GameTestHelper helper) {
        if (ModList.get().isLoaded("farmersdelight")) {
            BlockState richSoil = BuiltInRegistries.BLOCK
                    .get(ResourceLocation.fromNamespaceAndPath("farmersdelight", "rich_soil_farmland"))
                    .defaultBlockState();
            helper.assertFalse(plant(helper, richSoil, genome(5, 5, 1, Trait.NONE)).isUnderfed(), "Demand 10");
            helper.assertTrue(plant(helper, richSoil, genome(5, 6, 1, Trait.NONE)).isUnderfed(), "Demand 11");
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty", timeoutTicks = 150)
    public static void wetFarmlandGivesWater(GameTestHelper helper) {
        BlockState wet = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE);
        CropSticksBlockEntity sticks = sticks(helper, STICKS, wet, false);
        helper.succeedWhen(() -> assertNear(helper, "moisture", sticks.soil().moisture(), 100));
    }

    @GameTest(template = "gametest_empty")
    public static void itemsImproveTheSoil(GameTestHelper helper) {
        CropSticksBlockEntity sticks = sticks(helper, STICKS, Blocks.FARMLAND.defaultBlockState(), true);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        ItemStack left = use(helper, player, new ItemStack(Items.BONE_MEAL, 5));
        helper.assertValueEqual(left.getCount(), 4, "bone meal left");
        assertNear(helper, "nutrients", sticks.soil().nutrients(), 25);

        use(helper, player, PotionContents.createItemStack(Items.POTION, Potions.HEALING));
        assertNear(helper, "moisture after a potion that is not water", sticks.soil().moisture(), 0);
        left = use(helper, player, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        helper.assertTrue(left.is(Items.GLASS_BOTTLE), "Expected a glass bottle, not " + left);
        assertNear(helper, "moisture after a water bottle", sticks.soil().moisture(), 35);

        left = use(helper, player, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(left.is(Items.BUCKET), "Expected an empty bucket, not " + left);
        assertNear(helper, "moisture after a bucket", sticks.soil().moisture(), 100);
        left = use(helper, player, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(left.is(Items.WATER_BUCKET), "Full sticks must not use up water");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void spadeKeepsTheSticksAndTheirSoil(GameTestHelper helper) {
        CropSticksBlockEntity sticks = plant(helper, Blocks.FARMLAND.defaultBlockState(), genome(9, 9, 1, Trait.NONE));
        sticks.improveSoil(new SoilAdditive(40, 60));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        ItemStack spade = use(helper, player, new ItemStack(ModContent.SPADE.get()));
        helper.assertFalse(sticks.hasPlant(), "The plant must be gone");
        helper.assertItemEntityCountIs(ModContent.SEED.get(), STICKS, 2, 1);
        helper.assertValueEqual(spade.getDamageValue(), 1, "damage of the spade");

        use(helper, player, spade);
        helper.assertValueEqual(spade.getDamageValue(), 1, "damage of the spade after using it on empty sticks");

        use(helper, player, new ItemStack(ModContent.CROP_STICKS_ITEM.get()));
        helper.assertBlockProperty(STICKS, CropSticksBlock.CROSSED, true);
        use(helper, player, spade);
        helper.assertBlockProperty(STICKS, CropSticksBlock.CROSSED, false);
        helper.assertItemEntityCountIs(ModContent.CROP_STICKS_ITEM.get(), STICKS, 2, 1);

        CropSticksBlockEntity after = helper.getBlockEntity(STICKS);
        assertNear(helper, "moisture", after.soil().moisture(), 40);
        assertNear(helper, "nutrients", after.soil().nutrients(), 60);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fertilizedParentsPayForTheirChild(GameTestHelper helper) {
        assertNutrientsAfterBreeding(helper, 60, 30, 45, 15);
        // If one of them has too few, nobody pays.
        assertNutrientsAfterBreeding(helper, 60, 10, 60, 10);
        helper.succeed();
    }

    private static void assertNutrientsAfterBreeding(
            GameTestHelper helper, float west, float east, float westAfter, float eastAfter) {
        CropSticksBlockEntity a = ripeParent(helper, STICKS.west(), west);
        CropSticksBlockEntity b = ripeParent(helper, STICKS.east(), east);
        CropSticksBlockEntity crossed = sticks(helper, STICKS, Blocks.FARMLAND.defaultBlockState(), true);
        for (int i = 0; i < 1000; i++) {
            crossed.breed();
        }
        helper.assertTrue(crossed.hasPlant(), "No child");
        assertNear(helper, "nutrients in the west", a.soil().nutrients(), westAfter);
        assertNear(helper, "nutrients in the east", b.soil().nutrients(), eastAfter);
    }

    private static CropSticksBlockEntity ripeParent(GameTestHelper helper, BlockPos pos, float nutrients) {
        CropSticksBlockEntity sticks = sticks(helper, pos, Blocks.FARMLAND.defaultBlockState(), false);
        sticks.plant(potato(helper), genome(1, 1, 1, Trait.NONE));
        sticks.grow(1_000_000);
        sticks.improveSoil(new SoilAdditive(0, nutrients));
        return sticks;
    }

    @GameTest(template = "gametest_empty")
    public static void fertilizerDoublesOnlyTheGoodMutations(GameTestHelper helper) {
        Breeding.Plant parent = new Breeding.Plant(potato(helper), genome(5, 1, 1, Trait.NONE));
        List<Breeding.Plant> children = IntStream.range(0, 2_000_000)
                .mapToObj(i -> Breeding.attempt(
                        helper.getLevel().registryAccess(),
                        List.of(parent, parent),
                        true,
                        false,
                        Blocks.FARMLAND.defaultBlockState(),
                        helper.getLevel().random))
                .flatMap(Optional::stream)
                .limit(CHILDREN)
                .toList();
        helper.assertValueEqual(children.size(), CHILDREN, "number of children");
        // Chances for each of the two alleles.
        assertShareOfAlleles(helper, "Growth 6", children, child -> child.growth(), 6, 0.1);
        assertShareOfAlleles(helper, "Growth 4", children, child -> child.growth(), 4, 0.05);
        assertShareOfAlleles(helper, "no Trait", children, child -> child.trait(), Trait.NONE, 0.98);
        assertShareOfAlleles(
                helper, "Temperate", children, child -> child.climate(), Climate.TEMPERATE, 0.9);
        helper.succeed();
    }

    private static <T extends Comparable<T>> void assertShareOfAlleles(
            GameTestHelper helper,
            String name,
            List<Breeding.Plant> children,
            Function<Genome, AllelePair<T>> gene,
            T allele,
            double expected) {
        double share = children.stream()
                        .map(child -> gene.apply(child.genome()))
                        .flatMap(pair -> Stream.of(pair.first(), pair.second()))
                        .filter(allele::equals)
                        .count()
                / (2.0 * children.size());
        helper.assertTrue(Math.abs(share - expected) < 0.008, name + ": " + share + " instead of " + expected);
    }

    private static void assertNear(GameTestHelper helper, String name, double value, double expected) {
        helper.assertTrue(Math.abs(value - expected) < 0.01, name + ": " + value + " instead of " + expected);
    }

    /** Uses the item on the sticks and returns what the player holds then. */
    private static ItemStack use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(STICKS, player);
        return player.getItemInHand(InteractionHand.MAIN_HAND);
    }

    private static CropSticksBlockEntity plant(GameTestHelper helper, BlockState ground, Genome genome) {
        CropSticksBlockEntity sticks = sticks(helper, STICKS, ground, false);
        sticks.plant(potato(helper), genome);
        return sticks;
    }

    private static CropSticksBlockEntity sticks(
            GameTestHelper helper, BlockPos pos, BlockState ground, boolean crossed) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos.below(), ground);
        helper.setBlock(
                pos, ModContent.CROP_STICKS.get().defaultBlockState().setValue(CropSticksBlock.CROSSED, crossed));
        return helper.getBlockEntity(pos);
    }

    private static Holder.Reference<Crop> potato(GameTestHelper helper) {
        return helper.getLevel()
                .registryAccess()
                .lookupOrThrow(Crop.REGISTRY)
                .getOrThrow(ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato")));
    }

    /** Fertility is 10. */
    private static Genome genome(int growth, int yield, int resilience, Trait trait) {
        return new Genome(
                AllelePair.purebred(growth),
                AllelePair.purebred(yield),
                AllelePair.purebred(10),
                AllelePair.purebred(resilience),
                AllelePair.purebred(Climate.TEMPERATE),
                AllelePair.purebred(trait));
    }
}
