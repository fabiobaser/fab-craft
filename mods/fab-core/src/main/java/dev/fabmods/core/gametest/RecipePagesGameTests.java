package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.math.Size;
import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.RecipePages;
import java.util.List;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class RecipePagesGameTests {
    private static int count(Map<RecipeCapability<?>, List<Content>> contents, String kind) {
        return contents.entrySet().stream().filter(e -> e.getKey().name.contains(kind)).mapToInt(e -> e.getValue().size()).sum();
    }

    /** The page of every recipe has a slot for each item, a tank for each fluid and chemical, and names power and rotation. */
    @GameTest(template = "gametest_empty")
    public static void pagesShowEverything(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        int pages = 0;
        for (MBDRecipeType type : MBDRegistries.RECIPE_TYPES) {
            if (!RecipePages.covers(type)) {
                continue;
            }
            for (RecipeHolder<MBDRecipe> holder : recipes.getAllRecipesFor(type)) {
                MBDRecipe recipe = holder.value();
                UI ui = RecipePages.create(recipe, recipes);
                String id = holder.id().toString();
                for (var side : List.of(Map.entry(".fab-inputs", recipe.inputs), Map.entry(".fab-outputs", recipe.outputs))) {
                    long items = ui.getRootElement().select(side.getKey() + " item-slot").count();
                    long tanks = ui.getRootElement().select(side.getKey() + " .fab-tank").count();
                    helper.assertTrue(items == count(side.getValue(), "item"), id + side.getKey() + " shows " + items + " items");
                    helper.assertTrue(tanks == count(side.getValue(), "fluid") + count(side.getValue(), "chemical"),
                            id + side.getKey() + " shows " + tanks + " tanks");
                }
                int words = count(recipe.inputs, "energy") + count(recipe.inputs, "rotation") + count(recipe.outputs, "energy");
                helper.assertTrue(RecipePages.words(recipe).size() >= words, id + " does not name its power");
                helper.assertTrue(ui.getRootElement().select(".fab-fuel-slot").findAny().isPresent() == type.isRequireFuelForWorking(),
                        id + " shows a fuel slot, or misses it");
                pages++;
            }
        }
        helper.assertTrue(pages > 0, "No recipes");
        helper.succeed();
    }

    /** JEI has one size for all recipes of a type; no page may be larger. */
    @GameTest(template = "gametest_empty")
    public static void largestPageHoldsAll(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (MBDRecipeType type : MBDRegistries.RECIPE_TYPES) {
            if (RecipePages.covers(type)) {
                Size size = RecipePages.largest(type, recipes);
                for (RecipeHolder<MBDRecipe> holder : recipes.getAllRecipesFor(type)) {
                    helper.assertTrue(RecipePages.width(holder.value()) <= size.width && RecipePages.height(holder.value()) <= size.height,
                            holder.id() + " is larger than " + size);
                }
            }
        }
        helper.succeed();
    }

    /** Every machine that burns fuel knows its fuels, and the page of a fuel names the machines. */
    @GameTest(template = "gametest_empty")
    public static void fuelsAreKnown(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (MBDRecipeType type : MBDRegistries.RECIPE_TYPES) {
            if (RecipePages.covers(type) && type.isRequireFuelForWorking()) {
                var fuels = RecipePages.fuels(type, recipes);
                helper.assertTrue(!fuels.isEmpty(), type.getRegistryName() + " has no fuels");
                helper.assertTrue(fuels.stream().allMatch(f -> f.ticks() > 0 && !f.stack().isEmpty()), type.getRegistryName() + " burns " + fuels);
            }
            if (RecipePages.covers(type) && RecipePages.isFuel(type)) {
                for (RecipeHolder<MBDRecipe> holder : recipes.getAllRecipesFor(type)) {
                    helper.assertTrue(holder.value().inputs.containsKey(ItemRecipeCapability.CAP), holder.id() + " burns no item");
                }
            }
        }
        helper.succeed();
    }
}
