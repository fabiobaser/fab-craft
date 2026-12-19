package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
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

/** Crop families, with crops made only for these tests so that their tier and genes can be chosen. */
@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class FamilyGameTests {
    private static final Predicate<Crop> ANY_SOIL = crop -> true;

    @GameTest(template = "gametest_empty")
    public static void familyGivesEveryMemberTheSameChanceWhateverItsTier(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1);
        Holder.Reference<Crop> c = crop(helper, "c", 2);
        Holder.Reference<Crop> d = crop(helper, "d", 2);
        Holder.Reference<Crop> e = crop(helper, "e", 3);
        List<CropFamily> families = List.of(family("metal", a, b, c, d, e));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 1), plant(b, 1), ANY_SOIL, families);
        for (Holder.Reference<Crop> crop : List.of(a, b, c, d, e)) {
            assertChance(helper, chances, crop, 1.0 / 5, crop.key().location().getPath());
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void parentsMustShareTheFamily(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1);
        Holder.Reference<Crop> c = crop(helper, "c", 1);
        Holder.Reference<Crop> d = crop(helper, "d", 1);
        List<CropFamily> families = List.of(family("one", a, c), family("two", b, d));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 1), plant(b, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, 0, "a and b share no family");
        assertChance(helper, chances, a, 0.5, "parent a");

        // Two parents of the same crop can give another crop of their family.
        chances = chances(helper, plant(a, 1), plant(a, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, 0.5, "the other member");
        assertChance(helper, chances, a, 0.5, "the parents' crop");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void sharedFamiliesGiveEachCropOnce(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1);
        Holder.Reference<Crop> c = crop(helper, "c", 1);
        Holder.Reference<Crop> d = crop(helper, "d", 1);
        List<CropFamily> families = List.of(family("small", a, b, c), family("large", a, b, c, d));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 1), plant(b, 1), ANY_SOIL, families);
        assertChance(helper, chances, c, 1.0 / 4, "c is in both families, but counts once");
        assertChance(helper, chances, d, 1.0 / 4, "d");
        assertChance(helper, chances, a, 1.0 / 4, "parent a");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void familyCropNeedsGenesInBothParentsAndTheSoil(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1);
        GeneRequirements resilience6 = new GeneRequirements(
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.ANY,
                MinMaxBounds.Ints.atLeast(6),
                Optional.empty(),
                Optional.empty());
        Holder.Reference<Crop> tough = crop(helper, "tough", 1, resilience6);
        Holder.Reference<Crop> other = crop(helper, "other", 1);
        List<CropFamily> families = List.of(family("tough", a, b, tough, other));

        Chances<Holder.Reference<Crop>> chances = chances(helper, plant(a, 6), plant(b, 5), ANY_SOIL, families);
        assertChance(helper, chances, tough, 0, "one parent lacks the Resilience");
        assertChance(helper, chances, other, 1.0 / 3, "other");
        assertChance(helper, chances, a, 1.0 / 3, "parent a");

        chances = chances(helper, plant(a, 6), plant(b, 6), ANY_SOIL, families);
        assertChance(helper, chances, tough, 1.0 / 4, "both parents have the Resilience");

        // A parent crop is always possible, even if the parents lack the genes for it.
        chances = chances(helper, plant(tough, 1), plant(a, 1), ANY_SOIL, families);
        assertChance(helper, chances, tough, 1.0 / 4, "the parent tough");

        Predicate<Crop> notOther = crop -> crop != other.value();
        chances = chances(helper, plant(a, 1), plant(b, 1), notOther, families);
        assertChance(helper, chances, other, 0, "it cannot grow on the soil");
        assertChance(helper, chances, a, 0.5, "the crops on the soil share the chance");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void recipesComeBeforeTheFamily(GameTestHelper helper) {
        Holder.Reference<Crop> a = crop(helper, "a", 1);
        Holder.Reference<Crop> b = crop(helper, "b", 1);
        Holder.Reference<Crop> c = crop(helper, "c", 1);
        List<CropFamily> families = List.of(family("abc", a, b, c));
        ResourceKey<Crop> carrot = ResourceKey.create(Crop.REGISTRY, FabCrops.id("carrot"));
        CrossbreedingRecipe recipe = new CrossbreedingRecipe(
                List.of(a.key(), b.key()), carrot, 0.4F, GeneRequirements.NONE);

        Chances<Holder.Reference<Crop>> chances = Breeding.cropsOfChild(
                helper.getLevel().registryAccess(), plant(a, 1), plant(b, 1), ANY_SOIL, families, List.of(recipe));
        double carrotChance = chances.mostLikelyFirst().stream()
                .filter(entry -> entry.getKey().is(carrot))
                .mapToDouble(java.util.Map.Entry::getValue)
                .sum();
        helper.assertTrue(Math.abs(carrotChance - 0.4) < 1e-6, "carrot from the recipe: " + carrotChance);
        assertChance(helper, chances, c, 0.6 / 3, "the family shares the rest");
        assertChance(helper, chances, a, 0.6 / 3, "parent a");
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

    private static Holder.Reference<Crop> crop(GameTestHelper helper, String name, int tier) {
        return crop(helper, name, tier, GeneRequirements.NONE);
    }

    /** A crop like the potato that is not in the registry. */
    private static Holder.Reference<Crop> crop(
            GameTestHelper helper, String name, int tier, GeneRequirements requires) {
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
