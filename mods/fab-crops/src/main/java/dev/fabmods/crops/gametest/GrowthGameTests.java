package dev.fabmods.crops.gametest;

import dev.fabmods.crops.compat.mysticalagriculture.MysticalAgricultureCrops;
import dev.fabmods.crops.compat.mysticalagriculture.MysticalAgriculturePack;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.SeedItem;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Trait;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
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

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class GrowthGameTests {
    private static final BlockPos STICKS = new BlockPos(0, 2, 0);
    private static final ResourceKey<Crop> POTATO = ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato"));

    @GameTest(template = "gametest_empty", timeoutTicks = 150)
    public static void plantGrowsByItself(GameTestHelper helper) {
        CropSticksBlockEntity sticks = plant(helper, new ItemStack(Items.POTATO));
        helper.assertValueEqual(sticks.progress(), 0F, "progress after planting");
        helper.succeedWhen(() -> helper.assertTrue(sticks.progress() > 0, "Plant does not grow"));
    }

    @GameTest(template = "gametest_empty")
    public static void chancesPerFiveSecondsDoNotDependOnTheTickInterval(GameTestHelper helper) {
        Settings.Growth growth = Settings.get(helper.getLevel().registryAccess()).growth();
        helper.assertValueEqual(growth.tickInterval(), 40, "default tick interval");
        for (int interval : List.of(20, 40, 100, 200)) {
            Settings.Growth other = new Settings.Growth(interval, growth.speedPerPoint());
            for (double chance : List.of(0.005, 0.3, 0.9)) {
                // The chance that nothing happens in 5 seconds must be the same with every interval.
                double ticksInFiveSeconds = Settings.Growth.CHANCE_TICKS / (double) interval;
                double nothing = Math.pow(1 - other.chancePerTick(chance), ticksInFiveSeconds);
                helper.assertTrue(
                        Math.abs(nothing - (1 - chance)) < 1e-9,
                        "Interval " + interval + ", chance " + chance + ": nothing happens with " + nothing);
            }
            helper.assertValueEqual(other.chancePerTick(0), 0.0, "chance 0 at interval " + interval);
            helper.assertValueEqual(other.chancePerTick(1), 1.0, "chance 1 at interval " + interval);
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void growthGeneSetsTheTimeUntilRipe(GameTestHelper helper) {
        // 480 seconds at Growth 1, and 25 % more speed per point.
        assertSecondsUntilRipe(helper, 1, 480);
        assertSecondsUntilRipe(helper, 5, 480 / 2.0);
        assertSecondsUntilRipe(helper, 10, 480 / 3.25);
        helper.succeed();
    }

    private static void assertSecondsUntilRipe(GameTestHelper helper, int growth, double expected) {
        CropSticksBlockEntity sticks = plant(helper, bred(genome(growth, 1, 1)));
        double seconds = sticks.ticksUntilRipe().orElseThrow() / 20.0;
        // Up to one growth tick has already passed when a plant is put in.
        helper.assertTrue(
                seconds <= expected + 0.1 && seconds >= expected - 5.1,
                "Growth " + growth + " needs " + seconds + " s instead of " + expected);
        sticks.grow((int) ((expected - 10) * 20));
        helper.assertFalse(sticks.isRipe(), "Ripe too early at Growth " + growth);
        sticks.grow(20 * 20);
        helper.assertTrue(sticks.isRipe(), "Not ripe in time at Growth " + growth);
        helper.assertValueEqual(sticks.ticksUntilRipe().orElseThrow(), 0, "time left when ripe");
    }

    @GameTest(template = "gametest_empty")
    public static void harvestDropsProductsAndKeepsThePlant(GameTestHelper helper) {
        // Not even the highest Fertility gives a seed.
        Genome genome = genome(3, 5, 10);
        CropSticksBlockEntity sticks = plant(helper, bred(genome));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        helper.useBlock(STICKS, player);
        helper.assertItemEntityNotPresent(Items.POTATO, STICKS, 3);

        ripen(sticks);
        helper.useBlock(STICKS, player);
        helper.assertValueEqual(sticks.progress(), 0F, "progress after harvest");
        helper.assertValueEqual(sticks.genome().orElseThrow(), genome, "genome after harvest");
        helper.assertItemEntityPresent(Items.POTATO, STICKS, 3);
        helper.assertItemEntityNotPresent(ModContent.SEED.get(), STICKS, 3);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void yieldGeneSetsTheAmount(GameTestHelper helper) {
        // 2 potatoes at Yield 1, and 25 % more per point.
        assertAveragePotatoes(helper, 1, 2);
        assertAveragePotatoes(helper, 5, 4.0);
        assertAveragePotatoes(helper, 10, 6.5);
        helper.succeed();
    }

    private static void assertAveragePotatoes(GameTestHelper helper, int yield, double expected) {
        CropSticksBlockEntity sticks = plant(helper, bred(genome(1, yield, 1)));
        int harvests = 2000;
        int potatoes = 0;
        for (int i = 0; i < harvests; i++) {
            ripen(sticks);
            potatoes += sticks.harvest().stream()
                    .filter(stack -> stack.is(Items.POTATO))
                    .mapToInt(ItemStack::getCount)
                    .sum();
        }
        double average = (double) potatoes / harvests;
        helper.assertTrue(
                Math.abs(average - expected) < 0.1, "Yield " + yield + " gives " + average + " instead of " + expected);
    }

    @GameTest(template = "gametest_empty")
    public static void seedsKeepABredGenome(GameTestHelper helper) {
        Genome genome = genome(9, 8, 4);
        CropSticksBlockEntity sticks = plant(helper, bred(genome));
        helper.assertValueEqual(sticks.genome().orElseThrow(), genome, "genome of the plant");
        List<ItemStack> drops = sticks.uproot();
        helper.assertValueEqual(drops.size(), 1, "drops of an unripe plant");
        helper.assertTrue(
                ItemStack.isSameItemSameComponents(drops.getFirst(), bred(genome)), "A bred plant must give a bred seed");

        List<ItemStack> plain = plant(helper, new ItemStack(Items.POTATO)).uproot();
        helper.assertTrue(
                ItemStack.isSameItemSameComponents(plain.getFirst(), new ItemStack(Items.POTATO)),
                "A seed that was not bred must stack with normal potatoes");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void seedsWithEqualAllelesStack(GameTestHelper helper) {
        Genome defaults = genome(1, 1, 1);
        ItemStack one = bred(withGrowth(defaults, new AllelePair<>(5, 9)));
        ItemStack other = bred(withGrowth(defaults, new AllelePair<>(9, 5)));
        helper.assertTrue(ItemStack.isSameItemSameComponents(one, other), "[5 | 9] and [9 | 5] must stack");
        helper.succeed();
    }

    private static Genome withGrowth(Genome genome, AllelePair<Integer> growth) {
        return new Genome(
                growth, genome.yield(), genome.fertility(), genome.resilience(), genome.climate(), genome.trait());
    }

    @GameTest(template = "gametest_empty")
    public static void cropWithoutVanillaSeedGivesASeedItem(GameTestHelper helper) {
        Crop potato = helper.getLevel().registryAccess().registryOrThrow(Crop.REGISTRY).getOrThrow(POTATO);
        Crop bredOnly = new Crop(
                Optional.empty(),
                Optional.empty(),
                potato.plant(),
                potato.soil(),
                potato.growthSeconds(),
                potato.harvest(),
                potato.genome(),
                potato.tier(),
                potato.requires());
        ResourceKey<Crop> key = ResourceKey.create(Crop.REGISTRY, FabCrops.id("iron_wheat"));
        ItemStack seed = bredOnly.seedWith(key, bredOnly.genome());
        helper.assertTrue(ItemStack.isSameItemSameComponents(seed, SeedItem.of(key)), "Expected a plain seed item");
        helper.assertValueEqual(seed.getHoverName().getString(), "Iron Wheat Seeds", "name without translation");
        helper.assertValueEqual(
                SeedItem.of(POTATO).getHoverName().getString(), "Potato Seeds", "name with translation");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void allCropsGrowAndGiveProducts(GameTestHelper helper) {
        List<Holder.Reference<Crop>> crops =
                helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY).listElements().toList();
        assertCropCount(helper, crops, FabCrops.MOD_ID, 5);
        // The Rubber Dandelion is in the namespace of Fab Core and needs it.
        assertCropCount(helper, crops, "fabcore", ModList.get().isLoaded("fabcore") ? 1 : 0);
        // The files for other mods must be skipped when the mod is missing.
        assertCropCount(helper, crops, "farmersdelight", ModList.get().isLoaded("farmersdelight") ? 4 : 0);
        // Mystical Agriculture leaves out crops whose material no installed mod has, and so does Fab Crops.
        assertCropCount(helper, crops, MysticalAgriculturePack.MOD_ID,
                ModList.get().isLoaded(MysticalAgriculturePack.MOD_ID)
                        ? MysticalAgricultureCrops.availableIds().size()
                        : 0);
        for (Holder.Reference<Crop> crop : crops) {
            // On farmland if it can, otherwise on the first block of its soil.
            Block soil = crop.value().growsOn(Blocks.FARMLAND.defaultBlockState())
                    ? Blocks.FARMLAND
                    : crop.value().soil().stream().findFirst().orElseThrow().value();
            CropSticksBlockEntity sticks =
                    plant(helper, crop.value().seedWith(crop.key(), crop.value().genome()), soil);
            helper.assertTrue(
                    crop.value().plantState(0) != crop.value().plantState(1), crop.key() + " does not change its look");
            ripen(sticks);
            helper.assertFalse(sticks.harvest().isEmpty(), crop.key() + " gives nothing");
        }
        helper.succeed();
    }

    private static void assertCropCount(
            GameTestHelper helper, List<Holder.Reference<Crop>> crops, String namespace, long expected) {
        long count = crops.stream()
                .filter(crop -> crop.key().location().getNamespace().equals(namespace))
                .count();
        FabCrops.LOGGER.info("Crops of {}: {}", namespace, count);
        helper.assertValueEqual(count, expected, "number of crops of " + namespace);
    }

    private static Genome genome(int growth, int yield, int fertility) {
        return new Genome(
                AllelePair.purebred(growth),
                AllelePair.purebred(yield),
                AllelePair.purebred(fertility),
                AllelePair.purebred(1),
                AllelePair.purebred(Climate.TEMPERATE),
                AllelePair.purebred(Trait.NONE));
    }

    private static ItemStack bred(Genome genome) {
        ItemStack stack = SeedItem.of(POTATO);
        stack.set(ModContent.GENOME, genome);
        return stack;
    }

    private static CropSticksBlockEntity plant(GameTestHelper helper, ItemStack seed) {
        return plant(helper, seed, Blocks.FARMLAND);
    }

    private static CropSticksBlockEntity plant(GameTestHelper helper, ItemStack seed, Block soil) {
        helper.setBlock(STICKS, Blocks.AIR);
        helper.setBlock(STICKS.below(), soil);
        helper.setBlock(STICKS, ModContent.CROP_STICKS.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, seed);
        helper.useBlock(STICKS, player);
        CropSticksBlockEntity sticks = helper.getBlockEntity(STICKS);
        helper.assertTrue(sticks.hasPlant(), seed + " was not planted");
        sticks.improveSoil(new SoilAdditive(100, 100));
        return sticks;
    }

    private static void ripen(CropSticksBlockEntity sticks) {
        sticks.grow(1_000_000);
    }
}
