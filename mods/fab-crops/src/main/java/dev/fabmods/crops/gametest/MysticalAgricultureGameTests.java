package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.breeding.Forecast;
import dev.fabmods.crops.compat.mysticalagriculture.MysticalAgricultureCrops;
import dev.fabmods.crops.compat.mysticalagriculture.MysticalAgriculturePack;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.genetics.Climate;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Trait;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The crops of Mystical Agriculture. Without it, they and the families must be missing. */
@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class MysticalAgricultureGameTests {
    private static final String MA = MysticalAgriculturePack.MOD_ID;

    @GameTest(template = "gametest_empty")
    public static void everyCropOfMysticalAgricultureHasACropFile(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        var modFile = ModList.get().getModFileById(FabCrops.MOD_ID).getFile();
        List<ResourceLocation> missing = MysticalAgricultureCrops.ids().stream()
                .filter(id -> !Files.exists(modFile.findResource(
                        "data/fabcrops/datapacks/mystical_agriculture/data/" + id.getNamespace() + "/fabcrops/crop/"
                                + id.getPath() + ".json")))
                .toList();
        helper.assertTrue(missing.isEmpty(), "Crops missing from the table of the generator: " + missing);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void cropsHaveTheTierAndFarmlandOfMysticalAgriculture(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        if (!ModList.get().isLoaded(MA)) {
            helper.assertTrue(
                    registries.lookupOrThrow(Crop.REGISTRY).listElementIds()
                            .noneMatch(key -> key.location().getNamespace().equals(MA)),
                    "No crop of Mystical Agriculture without it");
            helper.assertTrue(CropFamily.all(registries).isEmpty(), "No families without Mystical Agriculture");
            helper.succeed();
            return;
        }
        Crop iron = crop(registries, "iron").value();
        helper.assertValueEqual(iron.tier(), 3, "tier of iron");
        helper.assertTrue(iron.growsOn(farmland("tertium")), "Iron grows on Tertium Farmland");
        helper.assertTrue(iron.growsOn(farmland("supremium")), "Iron grows on Supremium Farmland");
        helper.assertFalse(iron.growsOn(farmland("prudentium")), "Iron does not grow on Prudentium Farmland");
        helper.assertFalse(iron.growsOn(Blocks.FARMLAND.defaultBlockState()), "Iron does not grow on farmland");
        helper.assertValueEqual(crop(registries, "air").value().tier(), 2, "Elemental crops are tier 2");

        Holder.Reference<Crop> inferium = crop(registries, "inferium");
        CropFamily farm = CropFamily.all(registries).stream()
                .filter(family -> family.key().location().equals(FabCrops.id("farm")))
                .findFirst()
                .orElseThrow();
        helper.assertTrue(farm.contains(inferium), "Inferium is in the family Farm");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void wheatAndPotatoGiveInferiumOnlyOnItsFarmland(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        Breeding.Plant wheat = plant(registries, ResourceKey.create(Crop.REGISTRY, FabCrops.id("wheat")));
        Breeding.Plant potato = plant(registries, ResourceKey.create(Crop.REGISTRY, FabCrops.id("potato")));
        Holder.Reference<Crop> inferium = crop(registries, "inferium");

        BlockState inferiumFarmland = farmland("inferium");
        Chances<Holder.Reference<Crop>> onInferium =
                Breeding.cropsOfChild(registries, wheat, potato, crop -> crop.growsOn(inferiumFarmland));
        helper.assertTrue(onInferium.of(inferium) > 0, "Inferium on Inferium Farmland");

        BlockState farmland = Blocks.FARMLAND.defaultBlockState();
        Chances<Holder.Reference<Crop>> onFarmland =
                Breeding.cropsOfChild(registries, wheat, potato, crop -> crop.growsOn(farmland));
        helper.assertValueEqual(onFarmland.of(inferium), 0.0, "Inferium on normal farmland");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void forecastKnowsTheSoil(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        // Resilience 10 meets the genes that the crops of tier 2 need, so only their farmland keeps them out.
        Genome tough = new Genome(
                AllelePair.purebred(2),
                AllelePair.purebred(2),
                AllelePair.purebred(2),
                AllelePair.purebred(10),
                AllelePair.purebred(Climate.TEMPERATE),
                AllelePair.purebred(Trait.NONE));
        List<Breeding.Plant> parents = List.of(
                new Breeding.Plant(cropOf(registries, FabCrops.id("wheat")), tough),
                new Breeding.Plant(cropOf(registries, FabCrops.id("potato")), tough));
        Holder.Reference<Crop> inferium = crop(registries, "inferium");
        Holder.Reference<Crop> air = crop(registries, "air");

        Forecast anySoil = Forecast.of(registries, parents, false, false);
        helper.assertTrue(anySoil.crops().of(air) > 0, "Without a soil, Air is expected to grow");
        helper.assertTrue(anySoil.otherSoil().isEmpty(), "Without a soil, no crop needs another one");

        Forecast onInferium = Forecast.of(registries, parents, false, false, Optional.of(farmland("inferium")));
        helper.assertValueEqual(onInferium.crops().of(air), 0.0, "Air on Inferium Farmland");
        helper.assertTrue(onInferium.otherSoil().contains(air), "Air needs another soil");
        helper.assertTrue(!onInferium.otherSoil().contains(inferium), "Inferium grows on its farmland");
        // Wheat, Potato, Carrot, Beetroot and Inferium grow on Inferium Farmland and share the chance evenly.
        helper.assertTrue(
                Math.abs(onInferium.crops().of(inferium) - 1.0 / 5) < 1e-6,
                "Inferium: " + onInferium.crops().of(inferium));
        helper.succeed();
    }

    private static Holder.Reference<Crop> cropOf(HolderLookup.Provider registries, ResourceLocation id) {
        return registries.lookupOrThrow(Crop.REGISTRY).getOrThrow(ResourceKey.create(Crop.REGISTRY, id));
    }

    @GameTest(template = "gametest_empty")
    public static void noRecipeMakesSeedsOfMysticalAgriculture(GameTestHelper helper) {
        if (!ModList.get().isLoaded(MA)) {
            helper.succeed();
            return;
        }
        List<ResourceLocation> seedRecipes = helper.getLevel().getRecipeManager().getRecipes().stream()
                .filter(recipe -> {
                    ItemStack result = recipe.value().getResultItem(helper.getLevel().registryAccess());
                    ResourceLocation item = BuiltInRegistries.ITEM.getKey(result.getItem());
                    return item.getNamespace().equals(MA) && item.getPath().endsWith("_seeds");
                })
                .map(recipe -> recipe.id())
                .toList();
        helper.assertTrue(seedRecipes.isEmpty(), "Recipes for seeds: " + seedRecipes);
        helper.succeed();
    }

    private static Holder.Reference<Crop> crop(HolderLookup.Provider registries, String name) {
        Optional<Holder.Reference<Crop>> crop = registries.lookupOrThrow(Crop.REGISTRY)
                .get(ResourceKey.create(Crop.REGISTRY, ResourceLocation.fromNamespaceAndPath(MA, name)));
        return crop.orElseThrow(() -> new IllegalStateException("No crop " + name));
    }

    private static BlockState farmland(String tier) {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(MA, tier + "_farmland"));
        return block.defaultBlockState();
    }

    private static Breeding.Plant plant(HolderLookup.Provider registries, ResourceKey<Crop> key) {
        return new Breeding.Plant(
                registries.lookupOrThrow(Crop.REGISTRY).getOrThrow(key),
                new Genome(
                        AllelePair.purebred(2),
                        AllelePair.purebred(2),
                        AllelePair.purebred(2),
                        AllelePair.purebred(3),
                        AllelePair.purebred(Climate.TEMPERATE),
                        AllelePair.purebred(Trait.NONE)));
    }
}
