package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Every multiblock controller of stages 1 to 7 has a crafting recipe (`data/fabcore/recipe/controller`). A recipe loads
 * only when its controller exists: most MBD2 definitions are in the playground instance, so the development run checks
 * those it has.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ControllerRecipesGameTests {
    private static final List<String> CONTROLLERS = List.of(
            "stamp_mill", "wooden_sluice", "clay_kiln",
            "washing_trommel", "jig_table", "smelting_pit", "crucible_furnace", "foundry", "coagulation_vat",
            "edge_runner_mill", "roasting_kiln", "lime_kiln", "bloomery", "hammer_mill",
            "boiler", "blowing_engine", "jaw_crusher", "steam_hammer", "coking_oven", "sinter_plant",
            "blast_furnace", "bessemer_converter", "rubber_mixing_mill", "vulcanizer",
            "cable_coater", "ball_mill", "leaching_plant", "calciner", "extrusion_press", "electrolytic_cell",
            "magnet_separator", "slag_furnace", "chlorinator", "kroll_reactor", "rolling_mill", "polymerization_reactor",
            "vacuum_remelter", "arc_furnace",
            "flotation_cell", "matte_smelter", "peirce_smith_converter", "pressure_leach_vessel",
            "siemens_reactor", "crystal_puller", "resin_reactor", "carbon_oven", "autoclave",
            "assembler", "wafer_saw", "lapping_machine", "oxidation_furnace", "spin_coater", "lithography_stepper",
            "wet_bench", "ion_implanter", "sputter_chamber", "packaging_line");

    /** Their recipes need a Create shaft or belt, so they load only with Create. */
    private static final Set<String> NEED_CREATE = Set.of(
            "stamp_mill", "washing_trommel", "jig_table", "edge_runner_mill", "hammer_mill", "sinter_plant");

    @GameTest(template = "gametest_empty")
    public static void everyControllerHasARecipe(GameTestHelper helper) {
        boolean create = ModList.get().isLoaded("create");
        var level = helper.getLevel();
        var made = new ArrayList<ResourceLocation>();
        for (var holder : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            made.add(BuiltInRegistries.ITEM.getKey(holder.value().getResultItem(level.registryAccess()).getItem()));
        }
        var missing = new ArrayList<String>();
        for (String name : CONTROLLERS) {
            var id = ResourceLocation.fromNamespaceAndPath(FabCore.MOD_ID, name);
            boolean checked = BuiltInRegistries.ITEM.containsKey(id) && (create || !NEED_CREATE.contains(name));
            if (checked && Collections.frequency(made, id) != 1) {
                missing.add(name + " (" + Collections.frequency(made, id) + " recipes)");
            }
        }
        helper.assertTrue(missing.isEmpty(), "Controllers without exactly one recipe: " + missing);
        helper.succeed();
    }

    /** Fire Bricks with copper ingots in the top middle and on both sides of the empty centre. */
    @GameTest(template = "gametest_empty")
    public static void fireBricksAndCopperMakeTheCrucibleFurnace(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(FabCore.MOD_ID, "crucible_furnace");
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            helper.fail("The Crucible Furnace is not loaded in this run");
            return;
        }
        var bricks = new ItemStack(ModContent.FIRE_BRICKS_ITEM.get());
        var copper = new ItemStack(Items.COPPER_INGOT);
        var stacks = new ArrayList<ItemStack>();
        for (String row : List.of("FcF", "c c", "FFF")) {
            for (char ch : row.toCharArray()) {
                stacks.add(ch == 'F' ? bricks.copy() : ch == 'c' ? copper.copy() : ItemStack.EMPTY);
            }
        }
        var input = CraftingInput.of(3, 3, stacks);
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(BuiltInRegistries.ITEM.get(id)), "Fire Bricks and copper gave " + result);
        helper.succeed();
    }

    /** A machine of stage 5: Steel Casing, glass, a cauldron and the Insulated Copper Wire every electric controller needs. */
    @GameTest(template = "gametest_empty")
    public static void insulatedWireAndSteelMakeTheLeachingPlant(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(FabCore.MOD_ID, "leaching_plant");
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            helper.fail("The Leaching Plant is not loaded in this run");
            return;
        }
        var parts = java.util.Map.of(
                'E', item("fabcore:steel_casing"), 'G', item("minecraft:glass"), 'K', item("minecraft:cauldron"),
                'W', item("fabcore:insulated_copper_wire"), 'p', item("ftbmaterials:steel_plate"));
        var stacks = new ArrayList<ItemStack>();
        for (String row : List.of("EGE", "WKW", "EpE")) {
            for (char ch : row.toCharArray()) {
                stacks.add(parts.get(ch).copy());
            }
        }
        var input = CraftingInput.of(3, 3, stacks);
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(BuiltInRegistries.ITEM.get(id)), "Steel, glass and insulated wire gave " + result);
        helper.succeed();
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }
}
