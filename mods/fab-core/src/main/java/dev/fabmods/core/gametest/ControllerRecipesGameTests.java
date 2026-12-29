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
            "edge_runner_mill", "roasting_kiln", "lime_kiln", "bloomery", "hammer_mill", "vending_machine",
            "boiler", "blowing_engine", "jumbo_dynamo", "jaw_crusher", "steam_hammer", "coking_oven", "sinter_plant",
            "blast_furnace", "bessemer_converter", "rubber_mixing_mill", "vulcanizer", "orbital_anchor",
            "cable_coater", "ball_mill", "leaching_plant", "calciner", "extrusion_press", "electrolytic_cell",
            "electrolyzer", "chemical_reactor", "haber_bosch_converter", "steam_cracker",
            "magnet_separator", "slag_furnace", "chlorinator", "kroll_reactor", "air_separator",
            "rolling_mill", "polymerization_reactor",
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

    /**
     * A machine of stage 5: Steel Casing, glass, a cauldron, the Insulated Copper Wire every electric controller needs,
     * and the components of its stage: a Motor for the agitator and two Pressure Valves.
     */
    @GameTest(template = "gametest_empty")
    public static void componentsAndSteelMakeTheLeachingPlant(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(FabCore.MOD_ID, "leaching_plant");
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            helper.fail("The Leaching Plant is not loaded in this run");
            return;
        }
        var parts = java.util.Map.of(
                'E', item("fabcore:steel_casing"), 'g', item("minecraft:glass"), 'K', item("minecraft:cauldron"),
                'W', item("fabcore:insulated_copper_wire"), 'M', item("fabcore:motor"),
                'V', item("fabcore:pressure_valve"));
        var stacks = new ArrayList<ItemStack>();
        for (String row : List.of("EgE", "WKW", "VMV")) {
            for (char ch : row.toCharArray()) {
                stacks.add(parts.get(ch).copy());
            }
        }
        var input = CraftingInput.of(3, 3, stacks);
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(BuiltInRegistries.ITEM.get(id)), "Steel, a Motor and Pressure Valves gave " + result);
        helper.succeed();
    }

    /** The controllers of stages 4 to 6 are built from the components of their stage, not from plain metal alone. */
    private static final List<String> STAGES_4_TO_6 = List.of(
            "boiler", "blowing_engine", "jumbo_dynamo", "jaw_crusher", "steam_hammer", "coking_oven", "sinter_plant",
            "blast_furnace", "bessemer_converter", "rubber_mixing_mill", "vulcanizer",
            "cable_coater", "ball_mill", "leaching_plant", "calciner", "extrusion_press", "electrolytic_cell",
            "electrolyzer", "chemical_reactor", "haber_bosch_converter", "steam_cracker",
            "assembler",
            "magnet_separator", "slag_furnace", "chlorinator", "kroll_reactor", "air_separator",
            "rolling_mill", "polymerization_reactor",
            "vacuum_remelter", "arc_furnace",
            "flotation_cell", "matte_smelter", "peirce_smith_converter", "pressure_leach_vessel");

    private static final Set<String> COMPONENTS = Set.of(
            "iron_bolts", "spring", "pressure_gauge", "redstone_control_module", "gearbox", "pressure_valve",
            "small_piston", "small_heat_exchanger", "motor", "pump", "conveyor_module", "analog_circuit",
            "vacuum_tube", "copper_coil", "electronic_circuit", "sensor", "advanced_motor");

    @GameTest(template = "gametest_empty")
    public static void controllersOfStages4To6NeedComponents(GameTestHelper helper) {
        var level = helper.getLevel();
        var without = new ArrayList<String>();
        for (var holder : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            var result = BuiltInRegistries.ITEM.getKey(holder.value().getResultItem(level.registryAccess()).getItem());
            if (!result.getNamespace().equals(FabCore.MOD_ID) || !STAGES_4_TO_6.contains(result.getPath())) {
                continue;
            }
            boolean hasComponent = holder.value().getIngredients().stream().anyMatch(ingredient ->
                    java.util.Arrays.stream(ingredient.getItems()).anyMatch(stack -> {
                        var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
                        return key.getNamespace().equals(FabCore.MOD_ID) && COMPONENTS.contains(key.getPath());
                    }));
            if (!hasComponent) {
                without.add(result.getPath());
            }
        }
        helper.assertTrue(without.isEmpty(), "Controllers of stages 4 to 6 without a component: " + without);
        helper.succeed();
    }

    /** From the Assembler on, every controller takes at least two circuits of its stage. */
    private static final List<String> WITH_CIRCUITS = List.of(
            "assembler", "magnet_separator", "slag_furnace", "chlorinator", "kroll_reactor", "air_separator",
            "haber_bosch_converter", "steam_cracker",
            "rolling_mill", "polymerization_reactor", "vacuum_remelter", "arc_furnace", "flotation_cell",
            "matte_smelter", "peirce_smith_converter", "pressure_leach_vessel",
            "carbon_oven", "autoclave", "resin_reactor", "siemens_reactor", "crystal_puller", "wafer_saw",
            "lapping_machine", "oxidation_furnace", "spin_coater", "lithography_stepper", "wet_bench",
            "ion_implanter", "sputter_chamber", "packaging_line");

    @GameTest(template = "gametest_empty")
    public static void laterControllersNeedCircuits(GameTestHelper helper) {
        var without = new ArrayList<String>();
        for (String name : WITH_CIRCUITS) {
            var recipe = helper.getLevel().getRecipeManager().byKey(FabCore.id("controller/" + name));
            long circuits = recipe.map(holder -> holder.value().getIngredients().stream()
                    .filter(ingredient -> ingredient.test(item("fabcore:analog_circuit"))
                            || ingredient.test(item("fabcore:electronic_circuit"))).count()).orElse(0L);
            if (circuits < 2) {
                without.add(name + " (" + circuits + ")");
            }
        }
        helper.assertTrue(without.isEmpty(), "Controllers with fewer than two circuits: " + without);
        helper.succeed();
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }
}
