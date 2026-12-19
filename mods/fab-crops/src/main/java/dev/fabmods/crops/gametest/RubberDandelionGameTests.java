package dev.fabmods.crops.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Trait;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Dandelion and the Rubber Dandelion, which Fab Crops grows for Fab Core's rubber chain. */
@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class RubberDandelionGameTests {
    private static final ResourceKey<Crop> DANDELION = ResourceKey.create(Crop.REGISTRY, FabCrops.id("dandelion"));
    private static final ResourceKey<Crop> RUBBER_DANDELION =
            ResourceKey.create(Crop.REGISTRY, ResourceLocation.fromNamespaceAndPath("fabcore", "rubber_dandelion"));

    @GameTest(template = "gametest_empty")
    public static void dandelionIsPlantedFromAVanillaDandelion(GameTestHelper helper) {
        Holder.Reference<Crop> crop = Crop.bySeed(helper.getLevel().registryAccess(), new ItemStack(Items.DANDELION))
                .orElseThrow(() -> new IllegalStateException("A dandelion plants no crop"));
        helper.assertValueEqual(crop.key(), DANDELION, "crop of a dandelion");
        helper.assertTrue(crop.value().plantState(0).is(ModContent.DANDELION.get()), "look of the plant");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void rubberDandelionNeedsFabCore(GameTestHelper helper) {
        boolean present = helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY).get(RUBBER_DANDELION)
                .isPresent();
        helper.assertValueEqual(present, ModList.get().isLoaded("fabcore"), "Rubber Dandelion loaded");
        helper.succeed();
    }

    /**
     * The recipe file, read as it is shipped: two dandelions with Yield 6 or more. Without Fab Core its result does
     * not exist, so the share is checked with carrots in its place.
     */
    @GameTest(template = "gametest_empty")
    public static void twoDandelionsWithHighYieldGiveTheRubberDandelion(GameTestHelper helper) throws IOException {
        ResourceLocation file =
                ResourceLocation.fromNamespaceAndPath("fabcore", "fabcrops/crossbreeding/rubber_dandelion.json");
        JsonObject json;
        try (Reader reader = helper.getLevel().getServer().getResourceManager().openAsReader(file)) {
            json = JsonParser.parseReader(reader).getAsJsonObject();
        }
        json.remove("neoforge:conditions");
        CrossbreedingRecipe recipe = CrossbreedingRecipe.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
        helper.assertValueEqual(recipe.parents(), List.of(DANDELION, DANDELION), "parents");
        helper.assertValueEqual(recipe.result(), RUBBER_DANDELION, "result");
        ResourceKey<Crop> result = ModList.get().isLoaded("fabcore")
                ? RUBBER_DANDELION
                : ResourceKey.create(Crop.REGISTRY, FabCrops.id("carrot"));
        CrossbreedingRecipe testable =
                new CrossbreedingRecipe(recipe.parents(), result, recipe.chance(), recipe.requires());
        assertShare(helper, testable, 6, 6, recipe.chance());
        assertShare(helper, testable, 6, 5, 0);
        helper.succeed();
    }

    private static void assertShare(
            GameTestHelper helper, CrossbreedingRecipe recipe, int firstYield, int secondYield, double share) {
        var crops = helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY);
        Holder.Reference<Crop> dandelion = crops.getOrThrow(DANDELION);
        Breeding.Plant first = new Breeding.Plant(dandelion, genome(firstYield));
        Breeding.Plant second = new Breeding.Plant(dandelion, genome(secondYield));
        Chances<Holder.Reference<Crop>> chances = Breeding.cropsOfChild(
                helper.getLevel().registryAccess(), first, second, crop -> true, List.of(), List.of(recipe));
        double actual = chances.of(crops.getOrThrow(recipe.result()));
        helper.assertTrue(Math.abs(actual - share) < 1e-6,
                "share at Yield " + firstYield + " and " + secondYield + ": " + actual + " instead of " + share);
    }

    private static Genome genome(int yield) {
        return new Genome(
                AllelePair.purebred(1),
                AllelePair.purebred(yield),
                AllelePair.purebred(5),
                AllelePair.purebred(5),
                AllelePair.purebred(Climate.TEMPERATE),
                AllelePair.purebred(Trait.NONE));
    }
}
