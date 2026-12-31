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
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class WeedsGameTests {
    private static final BlockPos STICKS = new BlockPos(1, 2, 1);
    private static final int GROWTH_TICK = 100;
    private static final int WEED_GROWTH_TICKS = 120 * 20;
    /** So many that the tolerance of the shares is more than five standard deviations. */
    private static final int CHILDREN = 40_000;

    @GameTest(template = "gametest_empty")
    public static void weedsAppearOnlyInEmptySticks(GameTestHelper helper) {
        RandomSource random = helper.getLevel().random;
        // 0.2 % per growth tick (0.5 % per 5 seconds): after 20,000 growth ticks there are weeds for sure.
        CropSticksBlockEntity empty = sticks(helper, STICKS, false);
        CropSticksBlockEntity crossed = sticks(helper, STICKS.east(2), true);
        CropSticksBlockEntity planted = plant(helper, STICKS.west(), genome(1, 1));
        CropSticksBlockEntity mulched = sticks(helper, STICKS.north(), false);
        mulched.mulch();
        for (int i = 0; i < 20_000; i++) {
            Stream.of(empty, crossed, planted, mulched).forEach(sticks -> sticks.spawnWeeds(random));
        }
        helper.assertTrue(empty.hasWeeds(), "Empty sticks must get weeds");
        helper.assertTrue(crossed.hasWeeds(), "Crossed sticks must get weeds");
        helper.assertFalse(planted.hasWeeds(), "Sticks with a plant must not get weeds");
        helper.assertFalse(planted.isInfested(), "Weeds must not appear in a plant");
        helper.assertFalse(mulched.hasWeeds(), "Mulch must keep weeds away");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void nutrientsAndUnderfedNeighborsAttractWeeds(GameTestHelper helper) {
        assertSpawnChance(helper, false, 0, 0.005);
        assertSpawnChance(helper, true, 0, 0.015);
        assertSpawnChance(helper, false, 50, 0.01);
        assertSpawnChance(helper, false, 100, 0.015);
        assertSpawnChance(helper, true, 100, 0.045);
        helper.succeed();
    }

    /** Rolls just below and just above the chance, instead of counting many random attempts. */
    private static void assertSpawnChance(
            GameTestHelper helper, boolean underfedNeighbor, float nutrients, double expected) {
        CropSticksBlockEntity sticks = sticks(helper, STICKS, false);
        sticks.improveSoil(new SoilAdditive(0, nutrients));
        CropSticksBlockEntity neighbor = sticks(helper, STICKS.west(), false);
        if (underfedNeighbor) {
            // Demand 20 without nutrients in the sticks.
            neighbor.plant(potato(helper), genome(10, 1));
            helper.assertTrue(neighbor.isUnderfed(), "The neighbor must be underfed");
        }
        // The expected chance is per 5 seconds; the sticks try once per growth tick.
        double chance = Settings.get(helper.getLevel().registryAccess()).growth().chancePerTick(expected);
        String name = "with " + nutrients + " Nutrients and underfed neighbor " + underfedNeighbor + ", expected " + chance;
        sticks.spawnWeeds(rolling(chance * 1.001));
        helper.assertFalse(sticks.hasWeeds(), "Chance is too high " + name);
        sticks.spawnWeeds(rolling(chance * 0.999));
        helper.assertTrue(sticks.hasWeeds(), "Chance is too low " + name);
    }

    /** A random source whose {@code nextDouble} always gives the same value. */
    private static RandomSource rolling(double value) {
        return new LegacyRandomSource(0) {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    @GameTest(template = "gametest_empty")
    public static void grownWeedsSpread(GameTestHelper helper) {
        RandomSource random = helper.getLevel().random;
        CropSticksBlockEntity weeds = weeds(helper, STICKS);
        CropSticksBlockEntity empty = sticks(helper, STICKS.north(), false);
        CropSticksBlockEntity weak = plant(helper, STICKS.east(), genome(1, 1));
        CropSticksBlockEntity immune = plant(helper, STICKS.south(), genome(1, 10));
        CropSticksBlockEntity mulched = sticks(helper, STICKS.west(), false);
        mulched.mulch();

        for (int i = 0; i < 1000; i++) {
            weeds.spreadWeeds(random);
        }
        helper.assertFalse(empty.hasWeeds(), "Young weeds must not spread");

        weeds.growWeeds(WEED_GROWTH_TICKS - GROWTH_TICK);
        helper.assertFalse(weeds.areWeedsGrown(), "Weeds grown too early");
        weeds.growWeeds(GROWTH_TICK);
        helper.assertTrue(weeds.areWeedsGrown(), "Weeds must be grown after 2 minutes");
        helper.assertValueEqual(weeds.weedStage(), 2, "stage of grown weeds");

        // 0.5 % per growth tick for each side (5 % per 5 seconds for all four).
        for (int i = 0; i < 10_000; i++) {
            weeds.spreadWeeds(random);
        }
        helper.assertTrue(empty.hasWeeds(), "Empty sticks next to grown weeds must get weeds");
        helper.assertValueEqual(empty.weedProgress(), 0F, "growth of new weeds");
        helper.assertTrue(weak.isInfested(), "A plant with Resilience 1 must become infested");
        helper.assertFalse(weak.hasWeeds(), "An infested plant has no weeds of its own");
        helper.assertFalse(immune.isInfested(), "Resilience 10 must be immune");
        helper.assertFalse(mulched.hasWeeds(), "Mulch must keep weeds away");

        // Infested plants do not spread.
        CropSticksBlockEntity behindWeak = sticks(helper, STICKS.east(2), false);
        for (int i = 0; i < 2000; i++) {
            weak.spreadWeeds(random);
        }
        helper.assertFalse(behindWeak.hasWeeds(), "Infested plants must not spread weeds");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void resilienceLowersTheInfestChance(GameTestHelper helper) {
        RandomSource random = helper.getLevel().random;
        CropSticksBlockEntity plant = plant(helper, STICKS, genome(1, 6));
        int trials = 20_000;
        int infested = 0;
        for (int i = 0; i < trials; i++) {
            plant.attackByWeeds(random);
            if (plant.removeWeeds()) {
                infested++;
            }
        }
        double share = (double) infested / trials;
        helper.assertTrue(Math.abs(share - 0.4) < 0.02, "Resilience 6 is infested with " + share + " instead of 0.4");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void infestedPlantsGrowSlowerAndGiveLess(GameTestHelper helper) {
        CropSticksBlockEntity healthy = plant(helper, STICKS.west(), genome(1, 1));
        CropSticksBlockEntity infested = infested(helper, STICKS.east(), genome(1, 1));
        healthy.grow(1200);
        infested.grow(1200);
        helper.assertTrue(
                Math.abs(infested.progress() - healthy.progress() / 2) < 0.0001,
                "Infested progress " + infested.progress() + " instead of half of " + healthy.progress());

        // A potato gives 2 at Yield 1, so an infested one gives 1.5 on average.
        infested.grow(1_000_000);
        int potatoes = 0;
        int harvests = 2000;
        for (int i = 0; i < harvests; i++) {
            potatoes += infested.harvest().stream()
                    .filter(stack -> stack.is(Items.POTATO))
                    .mapToInt(ItemStack::getCount)
                    .sum();
            infested.grow(1_000_000);
        }
        double average = (double) potatoes / harvests;
        helper.assertTrue(Math.abs(average - 1.5) < 0.05, "Infested potato gives " + average + " instead of 1.5");
        helper.assertTrue(infested.isInfested(), "A harvest must not clean the plant");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void weedsTakeNutrients(GameTestHelper helper) {
        CropSticksBlockEntity weeds = weeds(helper, STICKS);
        weeds.improveSoil(new SoilAdditive(50, 20));
        weeds.feedWeeds(5 * 1200);
        helper.assertTrue(Math.abs(weeds.soil().nutrients() - 10) < 0.01, "Nutrients: " + weeds.soil().nutrients());
        helper.assertTrue(Math.abs(weeds.soil().moisture() - 50) < 0.01, "Moisture: " + weeds.soil().moisture());

        CropSticksBlockEntity infested = infested(helper, STICKS.east(2), genome(1, 1));
        infested.improveSoil(new SoilAdditive(0, 20));
        infested.feedWeeds(5 * 1200);
        helper.assertTrue(Math.abs(infested.soil().nutrients() - 10) < 0.01, "Infested: " + infested.soil().nutrients());

        CropSticksBlockEntity healthy = plant(helper, STICKS.west(2), genome(1, 1));
        healthy.improveSoil(new SoilAdditive(0, 20));
        healthy.feedWeeds(5 * 1200);
        helper.assertTrue(Math.abs(healthy.soil().nutrients() - 20) < 0.01, "Healthy: " + healthy.soil().nutrients());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void hoeRemovesWeedsAndCleansPlants(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        weeds(helper, STICKS);
        ItemStack hoe = use(helper, player, STICKS, new ItemStack(Items.IRON_HOE));
        helper.assertFalse(helper.<CropSticksBlockEntity>getBlockEntity(STICKS).hasWeeds(), "Weeds must be gone");
        helper.assertValueEqual(hoe.getDamageValue(), 1, "damage of the hoe");
        assertFiberDropped(helper, STICKS);
        helper.assertBlockPresent(ModContent.CROP_STICKS.get(), STICKS);

        BlockPos plantPos = STICKS.east(2);
        CropSticksBlockEntity plant = infested(helper, plantPos, genome(1, 1));
        hoe = use(helper, player, plantPos, hoe);
        helper.assertFalse(plant.isInfested(), "The plant must be clean");
        helper.assertTrue(plant.hasPlant(), "The plant must stay");
        helper.assertValueEqual(hoe.getDamageValue(), 2, "damage of the hoe");
        assertFiberDropped(helper, plantPos);

        use(helper, player, plantPos, hoe);
        helper.assertValueEqual(hoe.getDamageValue(), 2, "A hoe on a healthy plant must do nothing");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void breakingSticksWithWeedsGivesFiber(GameTestHelper helper) {
        weeds(helper, STICKS);
        helper.getLevel().destroyBlock(helper.absolutePos(STICKS), true);
        helper.assertItemEntityPresent(ModContent.CROP_STICKS_ITEM.get(), STICKS, 2);
        assertFiberDropped(helper, STICKS);
        helper.succeed();
    }

    private static void assertFiberDropped(GameTestHelper helper, BlockPos pos) {
        int count = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(2)).stream()
                .map(ItemEntity::getItem)
                .filter(stack -> stack.is(ModContent.PLANT_FIBER.get()))
                .mapToInt(ItemStack::getCount)
                .sum();
        helper.assertTrue(count >= 1 && count <= 2, "Expected 1 or 2 Plant Fiber, not " + count);
        helper.killAllEntitiesOfClass(ItemEntity.class);
    }

    @GameTest(template = "gametest_empty")
    public static void sticksWithWeedsCannotBePlanted(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        CropSticksBlockEntity sticks = weeds(helper, STICKS);
        ItemStack left = use(helper, player, STICKS, new ItemStack(Items.POTATO, 3));
        helper.assertFalse(sticks.hasPlant(), "Planted into weeds");
        helper.assertValueEqual(left.getCount(), 3, "potatoes left");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void weedsBlockBreeding(GameTestHelper helper) {
        for (BlockPos pos : List.of(STICKS.west(), STICKS.east())) {
            plant(helper, pos, genome(1, 1)).grow(1_000_000);
        }
        CropSticksBlockEntity crossed = sticks(helper, STICKS, true);
        crossed.attackByWeeds(helper.getLevel().random);
        for (int i = 0; i < 1000; i++) {
            crossed.breed();
        }
        helper.assertFalse(crossed.hasPlant(), "Crossed sticks with weeds must not breed");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void mulchProtectsForSomeTime(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        CropSticksBlockEntity sticks = sticks(helper, STICKS, false);
        ItemStack left = use(helper, player, STICKS, new ItemStack(ModContent.MULCH.get(), 3));
        helper.assertValueEqual(left.getCount(), 2, "mulch left");
        helper.assertBlockProperty(STICKS, CropSticksBlock.MULCHED, true);
        left = use(helper, player, STICKS, left);
        helper.assertValueEqual(left.getCount(), 2, "Fresh mulch must not use up more");

        sticks = helper.getBlockEntity(STICKS);
        sticks.attackByWeeds(helper.getLevel().random);
        helper.assertFalse(sticks.hasWeeds(), "Mulch must keep weeds away");

        // 60 minutes.
        sticks.useUpMulch(60 * 1200 - GROWTH_TICK);
        helper.assertTrue(sticks.isMulched(), "Mulch used up too early");
        sticks.useUpMulch(GROWTH_TICK);
        helper.assertFalse(sticks.isMulched(), "Mulch must be used up after 60 minutes");
        helper.assertBlockProperty(STICKS, CropSticksBlock.MULCHED, false);
        sticks.attackByWeeds(helper.getLevel().random);
        helper.assertTrue(sticks.hasWeeds(), "Weeds must come back without mulch");

        left = use(helper, player, STICKS, left);
        helper.assertValueEqual(left.getCount(), 2, "Mulch must not work on weeds");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void plantFiberFertilizesAndComposts(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        CropSticksBlockEntity sticks = sticks(helper, STICKS, false);
        use(helper, player, STICKS, new ItemStack(ModContent.PLANT_FIBER.get(), 2));
        helper.assertTrue(Math.abs(sticks.soil().nutrients() - 5) < 0.01, "Nutrients: " + sticks.soil().nutrients());
        helper.assertTrue(
                ComposterBlock.getValue(new ItemStack(ModContent.PLANT_FIBER.get()))
                        > 0,
                "Plant Fiber must be compostable");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void infestedParentsMutateMore(GameTestHelper helper) {
        Breeding.Plant parent = new Breeding.Plant(potato(helper), genome(5, 5));
        List<Breeding.Plant> children = IntStream.range(0, 2_000_000)
                .mapToObj(i -> Breeding.attempt(
                        helper.getLevel().registryAccess(),
                        List.of(parent, parent),
                        false,
                        true,
                        Blocks.FARMLAND.defaultBlockState(),
                        helper.getLevel().random))
                .flatMap(Optional::stream)
                .limit(CHILDREN)
                .toList();
        helper.assertValueEqual(children.size(), CHILDREN, "number of children");
        // 10 % up, 10 % down and 20 % for a new climate.
        assertShare(helper, "Growth 6", children, g -> g.growth().first() == 6, g -> g.growth().second() == 6, 0.1);
        assertShare(helper, "Growth 4", children, g -> g.growth().first() == 4, g -> g.growth().second() == 4, 0.1);
        assertShare(
                helper,
                "Temperate",
                children,
                g -> g.climate().first() == Climate.TEMPERATE,
                g -> g.climate().second() == Climate.TEMPERATE,
                0.8);
        helper.succeed();
    }

    private static void assertShare(
            GameTestHelper helper,
            String name,
            List<Breeding.Plant> children,
            Predicate<Genome> first,
            Predicate<Genome> second,
            double expected) {
        long count = children.stream()
                .mapToLong(child -> (first.test(child.genome()) ? 1 : 0) + (second.test(child.genome()) ? 1 : 0))
                .sum();
        double share = count / (2.0 * children.size());
        helper.assertTrue(Math.abs(share - expected) < 0.008, name + ": " + share + " instead of " + expected);
    }

    @GameTest(template = "gametest_empty")
    public static void weedsAndMulchAreSaved(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CropSticksBlockEntity weeds = weeds(helper, STICKS);
        weeds.growWeeds(WEED_GROWTH_TICKS / 2);
        CropSticksBlockEntity reloaded = reload(weeds, registries);
        helper.assertTrue(Math.abs(reloaded.weedProgress() - 0.5) < 0.001, "weeds after loading");

        CropSticksBlockEntity plant = infested(helper, STICKS.east(), genome(1, 1));
        plant.mulch();
        reloaded = reload(plant, registries);
        helper.assertTrue(reloaded.isInfested(), "infestation after loading");
        helper.assertValueEqual(reloaded.mulchTicks(), plant.mulchTicks(), "mulch after loading");
        helper.succeed();
    }

    private static CropSticksBlockEntity reload(CropSticksBlockEntity sticks, HolderLookup.Provider registries) {
        CropSticksBlockEntity reloaded = new CropSticksBlockEntity(sticks.getBlockPos(), sticks.getBlockState());
        reloaded.loadWithComponents(sticks.saveWithoutMetadata(registries), registries);
        return reloaded;
    }

    /** Uses the item on the sticks and returns what the player holds then. */
    private static ItemStack use(GameTestHelper helper, Player player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(pos, player);
        return player.getItemInHand(InteractionHand.MAIN_HAND);
    }

    private static CropSticksBlockEntity weeds(GameTestHelper helper, BlockPos pos) {
        CropSticksBlockEntity sticks = sticks(helper, pos, false);
        sticks.attackByWeeds(helper.getLevel().random);
        helper.assertTrue(sticks.hasWeeds(), "Empty sticks must get weeds");
        return sticks;
    }

    private static CropSticksBlockEntity infested(GameTestHelper helper, BlockPos pos, Genome genome) {
        CropSticksBlockEntity sticks = plant(helper, pos, genome);
        for (int i = 0; i < 100 && !sticks.isInfested(); i++) {
            sticks.attackByWeeds(helper.getLevel().random);
        }
        helper.assertTrue(sticks.isInfested(), "The plant must be infested");
        return sticks;
    }

    private static CropSticksBlockEntity plant(GameTestHelper helper, BlockPos pos, Genome genome) {
        CropSticksBlockEntity sticks = sticks(helper, pos, false);
        sticks.plant(potato(helper), genome);
        // Enough water, so that nothing else slows the plant down.
        sticks.improveSoil(new SoilAdditive(100, 0));
        return sticks;
    }

    private static CropSticksBlockEntity sticks(GameTestHelper helper, BlockPos pos, boolean crossed) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos.below(), Blocks.FARMLAND);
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

    /** Fertility 10, Climate temperate, no Trait. */
    private static Genome genome(int growth, int resilience) {
        return new Genome(
                AllelePair.purebred(growth),
                AllelePair.purebred(1),
                AllelePair.purebred(10),
                AllelePair.purebred(resilience),
                AllelePair.purebred(Climate.TEMPERATE),
                AllelePair.purebred(Trait.NONE));
    }
}
