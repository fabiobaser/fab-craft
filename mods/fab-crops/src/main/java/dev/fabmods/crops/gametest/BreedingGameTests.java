package dev.fabmods.crops.gametest;

import net.minecraft.advancements.critereon.MinMaxBounds;
import dev.fabmods.crops.genetics.GeneRequirements;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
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
import dev.fabmods.crops.genetics.Inheritance;
import dev.fabmods.crops.genetics.Trait;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class BreedingGameTests {
    private static final int SAMPLES = 20_000;
    private static final BlockPos MIDDLE = new BlockPos(1, 2, 1);

    @GameTest(template = "gametest_empty")
    public static void oneRipeParentIsCopiedExactly(GameTestHelper helper) {
        Genome genome = genome(new AllelePair<>(5, 9), 10, 3);
        CropSticksBlockEntity parent = sticks(helper, MIDDLE.west(), false);
        parent.plant(crop(helper, "potato"), genome);
        CropSticksBlockEntity crossed = sticks(helper, MIDDLE, true);
        // A plant at the corner is not a neighbour.
        CropSticksBlockEntity corner = sticks(helper, MIDDLE.north().east(), false);
        corner.plant(crop(helper, "wheat"), genome);
        corner.grow(1_000_000);

        breed(crossed);
        helper.assertFalse(crossed.hasPlant(), "An unripe plant is not a parent");

        parent.grow(1_000_000);
        breed(crossed);
        helper.assertValueEqual(crossed.genome(), Optional.of(genome), "genome of the copy");
        helper.assertValueEqual(crossed.cropName(), parent.cropName(), "crop of the copy");
        helper.assertValueEqual(crossed.progress(), 0F, "progress of the copy");
        helper.assertBlockProperty(MIDDLE, CropSticksBlock.CROSSED, false);
        helper.assertTrue(parent.isRipe(), "The parent must stay as it is");
        helper.succeed();
    }

    /** At Fertility 10 there is a chance of 10 % every 100 ticks, so this fails once in about 70,000 runs. */
    @GameTest(template = "gametest_empty", timeoutTicks = 11_000)
    public static void crossedSticksBreedByThemselves(GameTestHelper helper) {
        CropSticksBlockEntity parent = sticks(helper, MIDDLE.west(), false);
        parent.plant(crop(helper, "potato"), genome(AllelePair.purebred(1), 10, 1));
        parent.grow(1_000_000);
        CropSticksBlockEntity crossed = sticks(helper, MIDDLE, true);
        helper.succeedWhen(() -> helper.assertTrue(crossed.hasPlant(), "No plant yet"));
    }

    @GameTest(template = "gametest_empty")
    public static void fertilitySetsTheChance(GameTestHelper helper) {
        Breeding.Plant poor = new Breeding.Plant(crop(helper, "carrot"), genome(AllelePair.purebred(1), 2, 1));
        Breeding.Plant good = new Breeding.Plant(crop(helper, "carrot"), genome(AllelePair.purebred(1), 10, 1));
        // 3 % per 5 seconds for each point of Fertility; each attempt is one growth tick.
        Settings.Growth growth = Settings.get(helper.getLevel().registryAccess()).growth();
        assertNear(helper, "one parent", successes(helper, List.of(poor)), growth.chancePerTick(0.06), 0.01);
        assertNear(
                helper, "two parents", successes(helper, List.of(poor, good)), growth.chancePerTick(0.18), 0.015);
        helper.assertTrue(children(helper, List.of(), Blocks.FARMLAND).isEmpty(), "No child without parents");
        helper.succeed();
    }

    private static double successes(GameTestHelper helper, List<Breeding.Plant> parents) {
        return children(helper, parents, Blocks.FARMLAND).size() / (double) SAMPLES;
    }

    @GameTest(template = "gametest_empty")
    public static void newCropNeedsTheGenesInBothParents(GameTestHelper helper) {
        // A recipe made only for this test: wheat and potato with Resilience 6 give carrots.
        GeneRequirements resilience6 = new GeneRequirements(
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.atLeast(6),
                Optional.empty(),
                Optional.empty());
        CrossbreedingRecipe recipe =
                new CrossbreedingRecipe(List.of(key("wheat"), key("potato")), key("carrot"), 0.15F, resilience6);
        assertRecipeShare(helper, recipe, 6, 6, 0.15);
        assertRecipeShare(helper, recipe, 6, 5, 0);
        helper.succeed();
    }

    private static void assertRecipeShare(
            GameTestHelper helper, CrossbreedingRecipe recipe, int wheatResilience, int potatoResilience, double share) {
        Breeding.Plant wheat =
                new Breeding.Plant(crop(helper, "wheat"), genome(AllelePair.purebred(1), 10, wheatResilience));
        Breeding.Plant potato =
                new Breeding.Plant(crop(helper, "potato"), genome(AllelePair.purebred(1), 10, potatoResilience));
        Chances<Holder.Reference<Crop>> chances = Breeding.cropsOfChild(
                helper.getLevel().registryAccess(), wheat, potato, crop -> true, List.of(), List.of(recipe));
        assertNear(helper, "share of the new crop", chances.of(crop(helper, "carrot")), share, 1e-6);
        assertNear(helper, "share of wheat", chances.of(wheat.crop()), (1 - share) / 2, 1e-6);
        assertNear(helper, "share of potatoes", chances.of(potato.crop()), (1 - share) / 2, 1e-6);
    }

    @GameTest(template = "gametest_empty")
    public static void childMustGrowOnTheSoil(GameTestHelper helper) {
        Breeding.Plant potato = new Breeding.Plant(crop(helper, "potato"), genome(AllelePair.purebred(1), 10, 6));
        Breeding.Plant wheat = new Breeding.Plant(crop(helper, "wheat"), genome(AllelePair.purebred(1), 10, 6));
        helper.assertTrue(children(helper, List.of(potato), Blocks.DIRT).isEmpty(), "Potatoes do not grow on dirt");
        helper.assertTrue(children(helper, List.of(potato, wheat), Blocks.DIRT).isEmpty(), "No child grows on dirt");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void childGetsOneAlleleOfEachParent(GameTestHelper helper) {
        Inheritance noMutation = new Inheritance(0, 0, 0.5F);
        Genome hybrid = genome(new AllelePair<>(5, 9), 1, 1);
        List<Genome> children = genomes(helper, noMutation, hybrid, hybrid);
        assertNear(helper, "[5 | 5]", share(children, c -> c.growth().equals(new AllelePair<>(5, 5))), 0.25, 0.02);
        assertNear(helper, "[5 | 9]", share(children, c -> c.growth().equals(new AllelePair<>(5, 9))), 0.5, 0.02);
        assertNear(helper, "[9 | 9]", share(children, c -> c.growth().equals(new AllelePair<>(9, 9))), 0.25, 0.02);

        Genome low = genome(AllelePair.purebred(2), 1, 1);
        Genome high = genome(AllelePair.purebred(7), 1, 1);
        helper.assertTrue(
                genomes(helper, noMutation, low, high).stream()
                        .allMatch(child -> child.growth().equals(new AllelePair<>(2, 7))),
                "A child of [2 | 2] and [7 | 7] must be [2 | 7]");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void allelesMutateByOneStep(GameTestHelper helper) {
        Genome parent = genome(AllelePair.purebred(7), 10, 1);
        for (Genome child : genomes(helper, new Inheritance(1, 1, 0.5F), parent, parent)) {
            helper.assertTrue(isOneOf(child.growth(), 6, 8), "growth after mutation: " + child.growth());
            helper.assertTrue(isOneOf(child.fertility(), 9, 10), "fertility after mutation: " + child.fertility());
            helper.assertTrue(isOneOf(child.resilience(), 1, 2), "resilience after mutation: " + child.resilience());
            helper.assertTrue(
                    isOneOf(child.climate(), Climate.COLD, Climate.HOT), "climate after mutation: " + child.climate());
            helper.assertTrue(
                    child.trait().first() != Trait.NONE && child.trait().second() != Trait.NONE,
                    "trait after mutation: " + child.trait());
        }
        // Each of the two alleles stays the same with a chance of 95 %.
        List<Genome> children = genomes(helper, new Inheritance(0.05F, 0.005F, 0.5F), parent, parent);
        double unchanged = share(children, child -> child.growth().equals(parent.growth()));
        assertNear(helper, "children without a mutation of Growth", unchanged, 0.95 * 0.95, 0.01);
        helper.succeed();
    }

    private static <T extends Comparable<T>> boolean isOneOf(AllelePair<T> alleles, T one, T other) {
        List<T> allowed = List.of(one, other);
        return allowed.contains(alleles.first()) && allowed.contains(alleles.second());
    }

    private static List<Genome> genomes(GameTestHelper helper, Inheritance inheritance, Genome a, Genome b) {
        return IntStream.range(0, SAMPLES)
                .mapToObj(i -> inheritance.child(a, b, helper.getLevel().random))
                .toList();
    }

    /** The children of many attempts. */
    private static List<Breeding.Plant> children(GameTestHelper helper, List<Breeding.Plant> parents, Block soil) {
        return IntStream.range(0, SAMPLES)
                .mapToObj(i -> Breeding.attempt(
                        helper.getLevel().registryAccess(),
                        parents,
                        false,
                        false,
                        soil.defaultBlockState(),
                        helper.getLevel().random))
                .flatMap(Optional::stream)
                .toList();
    }

    private static <T> double share(List<T> values, Predicate<T> predicate) {
        return values.stream().filter(predicate).count() / (double) values.size();
    }

    private static void assertNear(
            GameTestHelper helper, String name, double value, double expected, double tolerance) {
        helper.assertTrue(Math.abs(value - expected) <= tolerance, name + ": " + value + " instead of " + expected);
    }

    private static void breed(CropSticksBlockEntity sticks) {
        for (int i = 0; i < 500; i++) {
            sticks.breed();
        }
    }

    private static CropSticksBlockEntity sticks(GameTestHelper helper, BlockPos pos, boolean crossed) {
        helper.setBlock(pos.below(), Blocks.FARMLAND);
        helper.setBlock(
                pos, ModContent.CROP_STICKS.get().defaultBlockState().setValue(CropSticksBlock.CROSSED, crossed));
        return helper.getBlockEntity(pos);
    }

    private static ResourceKey<Crop> key(String name) {
        return ResourceKey.create(Crop.REGISTRY, FabCrops.id(name));
    }

    private static Holder.Reference<Crop> crop(GameTestHelper helper, String name) {
        return helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY).getOrThrow(key(name));
    }

    private static Genome genome(AllelePair<Integer> growth, int fertility, int resilience) {
        return new Genome(
                growth,
                AllelePair.purebred(1),
                AllelePair.purebred(fertility),
                AllelePair.purebred(resilience),
                AllelePair.purebred(Climate.TEMPERATE),
                AllelePair.purebred(Trait.NONE));
    }
}
