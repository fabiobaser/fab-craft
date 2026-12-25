package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The ways from the raw metals to their ingots, run for real, see {@link MachineBatch}. The Stamp Mill and the Jig Table
 * turn with Create rotation, so only the presence of their recipes is checked.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class RawMetalGameTests {
    @GameTest(template = "gametest_empty", batch = "metal_lead", timeoutTicks = 600)
    public static void roastingKilnMakesLead(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("roasting_kiln", "minecraft:stone_bricks", 3, 2, 0), 160,
                Map.of("ftbmaterials:lead_cluster", 1),
                Map.of("ftbmaterials:lead_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_zinc", timeoutTicks = 600)
    public static void clayKilnMakesZinc(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("clay_kiln", "fabcore:fire_bricks", 3, 3, 0), 160,
                Map.of("ftbmaterials:zinc_cluster", 1),
                Map.of("ftbmaterials:zinc_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_osmium_1", timeoutTicks = 600)
    public static void jawCrusherBreaksRawOsmium(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("jaw_crusher", "fabcore:riveted_iron_casing", 3, 3, 0), 100,
                Map.of("ftbmaterials:osmium_raw_ore", 1, "mekanism:steam", 50),
                Map.of("ftbmaterials:osmium_chunk", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_coke", timeoutTicks = 600)
    public static void jawCrusherGrindsCoke(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("jaw_crusher", "fabcore:riveted_iron_casing", 3, 3, 0), 80,
                Map.of("ftbmaterials:coal_coke_gem", 1, "mekanism:steam", 50),
                Map.of("ftbmaterials:coal_coke_dust", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_osmium_2", timeoutTicks = 600)
    public static void sinterPlantMakesOsmium(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("sinter_plant", "fabcore:riveted_iron_casing", 5, 2, 0, true), 200,
                Map.of("ftbmaterials:osmium_chunk", 2, "fabcore:quicklime", 1, "ftbmaterials:coal_coke_dust", 1, "fabcore:compressed_air", 200),
                Map.of("ftbmaterials:osmium_ingot", 2));
    }

    @GameTest(template = "gametest_empty", batch = "metal_bauxite", timeoutTicks = 600)
    public static void jawCrusherBreaksBauxite(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("jaw_crusher", "fabcore:riveted_iron_casing", 3, 3, 0), 100,
                Map.of("ftbmaterials:bauxite_stone_ore", 1, "mekanism:steam", 50),
                Map.of("ftbmaterials:bauxite_dust", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_aluminium", timeoutTicks = 600)
    public static void jawCrusherBreaksRawAluminium(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("jaw_crusher", "fabcore:riveted_iron_casing", 3, 3, 0), 100,
                Map.of("ftbmaterials:aluminum_raw_ore", 1, "mekanism:steam", 50),
                Map.of("ftbmaterials:bauxite_dust", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_uranium_1", timeoutTicks = 600)
    public static void leachingPlantMakesYellowCake(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("leaching_plant", "fabcore:steel_casing", 3, 4, 0), 200,
                Map.of("ftbmaterials:uranium_raw_ore", 1, "mekanism:sulfuric_acid", 250),
                Map.of("mekanism:yellow_cake_uranium", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_uranium_2", timeoutTicks = 600)
    public static void krollReactorMakesUranium(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("kroll_reactor", "fabcore:aluminium_casing", 3, 4, 0), 400,
                Map.of("mekanism:yellow_cake_uranium", 1, "fabcore:magnesium_ingot", 2),
                Map.of("ftbmaterials:uranium_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "metal_nickel", timeoutTicks = 600)
    public static void arcFurnaceMakesNickel(GameTestHelper helper) {
        arcFurnace(helper, "nickel");
    }

    @GameTest(template = "gametest_empty", batch = "metal_silver", timeoutTicks = 600)
    public static void arcFurnaceMakesSilver(GameTestHelper helper) {
        arcFurnace(helper, "silver");
    }

    @GameTest(template = "gametest_empty", batch = "metal_antimony", timeoutTicks = 600)
    public static void arcFurnaceMakesAntimony(GameTestHelper helper) {
        arcFurnace(helper, "antimony");
    }

    @GameTest(template = "gametest_empty", batch = "metal_tungsten", timeoutTicks = 600)
    public static void arcFurnaceMakesTungsten(GameTestHelper helper) {
        arcFurnace(helper, "tungsten");
    }

    @GameTest(template = "gametest_empty", batch = "metal_iridium", timeoutTicks = 600)
    public static void arcFurnaceMakesIridium(GameTestHelper helper) {
        arcFurnace(helper, "iridium");
    }

    private static void arcFurnace(GameTestHelper helper, String metal) {
        MachineBatch.run(helper, new MachineBatch.Machine("arc_furnace", "fabcore:aluminium_casing", 3, 4, 2, true), 200,
                Map.of("ftbmaterials:" + metal + "_raw_ore", 1, "ftbmaterials:coal_coke_gem", 1),
                Map.of("ftbmaterials:" + metal + "_ingot", 1));
    }

    @GameTest(template = "gametest_empty")
    public static void rotationMachinesHaveTheRecipes(GameTestHelper helper) {
        if (BuiltInRegistries.BLOCK.containsKey(FabCore.id("stamp_mill"))) {
            for (String metal : new String[] {"tin", "zinc", "lead"}) {
                for (String recipe : new String[] {"stamp_mill/raw_" + metal, "jig_table/" + metal + "_chunk"}) {
                    helper.assertTrue(helper.getLevel().getRecipeManager().byKey(FabCore.id(recipe)).isPresent(), "No " + recipe);
                }
            }
        }
        helper.succeed();
    }
}
