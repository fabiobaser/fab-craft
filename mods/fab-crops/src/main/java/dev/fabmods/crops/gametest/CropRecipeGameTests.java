package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropRecipe;
import dev.fabmods.crops.crop.SeedItem;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Crops as recipes for mods that plan with recipes. */
@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class CropRecipeGameTests {
    @GameTest(template = "gametest_empty")
    public static void wheatIsGrownFromEitherSeed(GameTestHelper helper) {
        CropRecipe wheat = CropRecipe.growing(helper.getLevel().registryAccess()).stream()
                .filter(recipe -> recipe.id().equals(FabCrops.id("crop/wheat"))).findFirst().orElseThrow();
        helper.assertTrue(wheat.plants().size() == 1 && wheat.plants().getFirst().size() == 2
                && wheat.plants().getFirst().getFirst().is(Items.WHEAT_SEEDS), "Seeds: " + wheat.plants());
        helper.assertTrue(ItemStack.matches(wheat.results().getFirst(), new ItemStack(Items.WHEAT)), "Harvest: " + wheat.results());
        helper.assertTrue(wheat.ticks() > 0 && wheat.ticks() <= 480 * 20, "Time: " + wheat.ticks());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void everyRecipeHasItsOwnIdAndWholeAmounts(GameTestHelper helper) {
        RegistryAccess registries = helper.getLevel().registryAccess();
        for (var recipes : List.of(CropRecipe.growing(registries), CropRecipe.breeding(registries))) {
            helper.assertTrue(recipes.stream().map(CropRecipe::id).distinct().count() == recipes.size(), "An ID is there twice");
            for (CropRecipe recipe : recipes) {
                helper.assertTrue(!recipe.results().isEmpty() && recipe.results().stream().noneMatch(ItemStack::isEmpty), "No result: " + recipe.id());
                helper.assertTrue(recipe.plants().stream().noneMatch(List::isEmpty), "No plants: " + recipe.id());
            }
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void breedingGivesTheSeedOfTheNewCrop(GameTestHelper helper) {
        ResourceKey<Crop> rubber = ResourceKey.create(Crop.REGISTRY, ResourceLocation.parse("fabcore:rubber_dandelion"));
        CropRecipe breeding = CropRecipe.breeding(helper.getLevel().registryAccess()).stream()
                .filter(recipe -> recipe.id().equals(ResourceLocation.parse("fabcore:crossbreeding/rubber_dandelion"))).findFirst().orElseThrow();
        helper.assertTrue(breeding.plants().size() == 2, "Parents: " + breeding.plants());
        helper.assertTrue(ItemStack.matches(breeding.results().getFirst(), SeedItem.of(rubber)), "Seed: " + breeding.results());
        helper.succeed();
    }
}
