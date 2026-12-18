package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.genetics.GeneRequirements;
import dev.fabmods.crops.genetics.Genome;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Crop families, with crops made only for these tests so that their tier, weight and genes can be chosen. */
@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class FamilyGameTests {
    private static final double FAMILY_CHANCE = 0.05;
    private static final Predicate<Crop> ANY_SOIL = crop -> true;

    @GameTest(template = "gametest_empty")
    public static void familyGivesOtherMembersByWeightUpToTheNextTier(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1, 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1, 1);
        Holder.Reference<Crop> c = crop(helper, "c", 2, 1);
        Holder.Reference<Crop> d = crop(helper, "d", 2, 3);
        Holder.Reference<Crop> e = crop(helper, "e", 3, 1);
        List<CropFamily> families = List.of(family("metal", a, b, c, d, e));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 1), plant(b, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, FAMILY_CHANCE / 4, "weight 1 of 4");
        assertChance(helper, chances, d, FAMILY_CHANCE * 3 / 4, "weight 3 of 4");
        assertChance(helper, chances, e, 0, "tier 3 is two steps above the parents");
        assertChance(helper, chances, a, (1 - FAMILY_CHANCE) / 2, "parent a");
        assertChance(helper, chances, b, (1 - FAMILY_CHANCE) / 2, "parent b");

        // The highest parent counts: with a tier 2 parent, tier 3 is possible, and so is the other tier 1 crop.
        chances = chances(helper, plant(a, 1), plant(c, 1), ANY_SOIL, families);
        assertChance(helper, chances, b, FAMILY_CHANCE / 5, "tier 1 with weight 1 of 5");
        assertChance(helper, chances, d, FAMILY_CHANCE * 3 / 5, "tier 2 with weight 3 of 5");
        assertChance(helper, chances, e, FAMILY_CHANCE / 5, "tier 3 with weight 1 of 5");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void parentsMustShareTheFamily(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1, 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1, 1);
        Holder.Reference<Crop> c = crop(helper, "c", 1, 1);
        Holder.Reference<Crop> d = crop(helper, "d", 1, 1);
        List<CropFamily> families = List.of(family("one", a, c), family("two", b, d));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 1), plant(b, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, 0, "a and b share no family");
        assertChance(helper, chances, a, 0.5, "parent a");

        // Two parents of the same crop can give another crop of their family.
        chances = chances(helper, plant(a, 1), plant(a, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, FAMILY_CHANCE, "the other member");
        assertChance(helper, chances, a, 1 - FAMILY_CHANCE, "the parents' crop");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void sharedFamiliesGiveEachCropOnce(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1, 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1, 1);
        Holder.Reference<Crop> c = crop(helper, "c", 1, 1);
        Holder.Reference<Crop> d = crop(helper, "d", 1, 1);
        List<CropFamily> families = List.of(family("small", a, b, c), family("large", a, b, c, d));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 1), plant(b, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, FAMILY_CHANCE / 2, "c is in both families, but counts once");
        assertChance(helper, chances, d, FAMILY_CHANCE / 2, "d");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void familyCropNeedsGenesInBothParentsAndTheSoil(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1, 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1, 1);
        GeneRequirements resilience6 = new GeneRequirements(
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.atLeast(6),
                Optional.empty(),
                Optional.empty());
        Holder.Reference<Crop> tough = crop(helper, "tough", 1, 1, resilience6);
        Holder.Reference<Crop> other = crop(helper, "other", 1, 1);
        List<CropFamily> families = List.of(family("tough", a, b, tough, other));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 6), plant(b, 5), ANY_SOIL, families);
        assertChance(helper, chances, tough, 0, "one parent lacks the Resilience");
        assertChance(helper, chances, other, FAMILY_CHANCE, "the only possible crop");

        chances = chances(helper, plant(a, 6), plant(b, 6), ANY_SOIL, families);
        assertChance(helper, chances, tough, FAMILY_CHANCE / 2, "both parents have the Resilience");

        Predicate<Crop> notOther = crop -> crop != other.value();
        chances = chances(helper, plant(a, 1), plant(b, 1), notOther, families);
        assertChance(helper, chances, other, 0, "it cannot grow on the soil");
        assertChance(helper, chances, a, 0.5, "no family crop is possible, so the parents keep the chance");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void familyChanceComesFromTheSettings(GameTestHelper helper) {
        Settings settings = Settings.get(helper.getLevel().registryAccess());
        helper.assertValueEqual(settings.breeding().familyChance(), (float) FAMILY_CHANCE, "family_chance");
        helper.succeed();
    }

    private static Chances<Holder.Reference<Crop>> chances(
            GameTestHelper helper,
            Breeding.Plant a,
            Breeding.Plant b,
            Predicate<Crop> growsOnSoil,
            List<CropFamily> families) {
        return Breeding.cropsOfChild(helper.getLevel().registryAccess(), a, b, growsOnSoil, families);
    }

    private static void assertChance(
            GameTestHelper helper,
            Chances<Holder.Reference<Crop>> chances,
            Holder.Reference<Crop> crop,
            double expected,
            String name) {
        double chance = chances.of(crop);
        helper.assertTrue(Math.abs(chance - expected) < 1e-6, name + ": " + chance + " instead of " + expected);
    }

    @SafeVarargs
    private static CropFamily family(String name, Holder.Reference<Crop>... members) {
        return new CropFamily(TagKey.create(Crop.REGISTRY, FabCrops.id("test/" + name)), List.of(members));
    }

    private static Breeding.Plant plant(Holder.Reference<Crop> crop, int resilience) {
        AllelePair<Integer> low = AllelePair.purebred(1);
        Genome base = crop.value().genome();
        return new Breeding.Plant(
                crop,
                new Genome(low, low, low, AllelePair.purebred(resilience), base.climate(), base.trait()));
    }

    private static Holder.Reference<Crop> crop(GameTestHelper helper, String name, int tier, float weight) {
        return crop(helper, name, tier, weight, GeneRequirements.NONE);
    }

    /** A crop like the potato that is not in the registry. */
    private static Holder.Reference<Crop> crop(
            GameTestHelper helper, String name, int tier, float weight, GeneRequirements requires) {
        var crops = helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY);
        Crop potato = crops.getOrThrow(ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato"))).value();
        Crop crop = new Crop(
                potato.seed(),
                potato.icon(),
                potato.plant(),
                potato.soil(),
                potato.growthSeconds(),
                potato.harvest(),
                potato.genome(),
                tier,
                weight,
                requires);
        Holder.Reference<Crop> holder =
                Holder.Reference.createStandAlone(crops, ResourceKey.create(Crop.REGISTRY, FabCrops.id("test/" + name)));
        try {
            Method bindValue = Holder.Reference.class.getDeclaredMethod("bindValue", Object.class);
            bindValue.setAccessible(true);
            bindValue.invoke(holder, crop);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
        return holder;
    }
}
