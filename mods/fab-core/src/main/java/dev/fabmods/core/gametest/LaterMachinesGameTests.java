package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The machines of stages 5 to 7 also make what the machines before them make, see {@link MachineBatch}. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class LaterMachinesGameTests {
    private static final String FTB = "ftbmaterials:";
    private static final String FAB = "fabcore:";
    private static final MachineBatch.Machine CALCINER = new MachineBatch.Machine("calciner", "fabcore:steel_casing", 3, 5, 2);
    private static final MachineBatch.Machine PRESS = new MachineBatch.Machine("extrusion_press", "fabcore:steel_casing", 5, 3, 0);
    private static final MachineBatch.Machine ROLLING_MILL = new MachineBatch.Machine("rolling_mill", "fabcore:aluminium_casing", 5, 3, 0);
    private static final MachineBatch.Machine ARC_FURNACE = new MachineBatch.Machine("arc_furnace", "fabcore:aluminium_casing", 3, 4, 2, true);
    private static final MachineBatch.Machine AUTOCLAVE = new MachineBatch.Machine("autoclave", "fabcore:titanium_casing", 5, 3, 0);

    @GameTest(template = "gametest_empty", batch = "later_1", timeoutTicks = 500)
    public static void calcinerBurnsCalcite(GameTestHelper helper) {
        MachineBatch.run(helper, CALCINER, 100, Map.of("minecraft:calcite", 1), Map.of(FAB + "quicklime", 2));
    }

    @GameTest(template = "gametest_empty", batch = "later_2", timeoutTicks = 500)
    public static void calcinerCokesCoal(GameTestHelper helper) {
        MachineBatch.run(helper, CALCINER, 150, Map.of("minecraft:coal", 1), Map.of(FTB + "coal_coke_gem", 1));
    }

    @GameTest(template = "gametest_empty", batch = "later_3", timeoutTicks = 500)
    public static void ballMillGrindsRawOre(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("ball_mill", "fabcore:steel_casing", 5, 3, 0), 240,
                Map.of("minecraft:raw_copper", 1, "minecraft:water", 250), Map.of(FTB + "copper_dirty_dust", 2));
    }

    @GameTest(template = "gametest_empty", batch = "later_4", timeoutTicks = 500)
    public static void pressMakesRodsWithoutAMould(GameTestHelper helper) {
        MachineBatch.run(helper, PRESS, 60, Map.of("minecraft:copper_ingot", 1), Map.of(FTB + "copper_rod", 2));
    }

    @GameTest(template = "gametest_empty", batch = "later_5", timeoutTicks = 500)
    public static void pressMakesAGearWithTheMould(GameTestHelper helper) {
        MachineBatch.run(helper, PRESS, 160, Map.of("minecraft:iron_ingot", 4, FAB + "gear_mould", 1),
                Map.of(FTB + "iron_gear", 1, FAB + "gear_mould", 1));
    }

    @GameTest(template = "gametest_empty", batch = "later_6", timeoutTicks = 500)
    public static void pressMakesABladeWithTheMould(GameTestHelper helper) {
        MachineBatch.run(helper, PRESS, 80, Map.of(FTB + "bronze_ingot", 2, FAB + "blade_mould", 1),
                Map.of(FTB + "bronze_blade", 1, FAB + "blade_mould", 1));
    }

    /** Three ingots are too few for a gear: with the mould in it the press waits and makes no rods of them. */
    @GameTest(template = "gametest_empty", batch = "later_7", timeoutTicks = 500)
    public static void pressWithAMouldMakesNoRods(GameTestHelper helper) {
        MachineBatch.run(helper, PRESS, 160, Map.of("minecraft:iron_ingot", 3, FAB + "gear_mould", 1),
                Map.of("minecraft:iron_ingot", 3, FAB + "gear_mould", 1));
    }

    @GameTest(template = "gametest_empty", batch = "later_8", timeoutTicks = 500)
    public static void rollingMillMakesCopperWire(GameTestHelper helper) {
        rollingMill(helper, FTB + "copper_rod", 1, FTB + "copper_wire", 2);
    }

    @GameTest(template = "gametest_empty", batch = "later_9", timeoutTicks = 500)
    public static void rollingMillMakesBeams(GameTestHelper helper) {
        rollingMill(helper, FTB + "steel_plate", 2, FAB + "steel_beam", 1);
    }

    /** Two blocks deep, unlike the machines of {@link MachineBatch}: the third row is a wall behind it. */
    private static void rollingMill(GameTestHelper helper, String in, int count, String out, int made) {
        MachineBatch.run(helper, ROLLING_MILL, 100, Map.of(in, count), Map.of(out, made));
    }

    @GameTest(template = "gametest_empty", batch = "later_10", timeoutTicks = 500)
    public static void arcFurnaceMakesSteel(GameTestHelper helper) {
        MachineBatch.run(helper, ARC_FURNACE, 200, Map.of("minecraft:iron_ingot", 4, FTB + "coal_coke_gem", 1),
                Map.of(FTB + "steel_ingot", 4));
    }

    @GameTest(template = "gametest_empty", batch = "later_11", timeoutTicks = 500)
    public static void arcFurnaceMakesBronze(GameTestHelper helper) {
        MachineBatch.run(helper, ARC_FURNACE, 200, Map.of("minecraft:copper_ingot", 3, FTB + "tin_ingot", 1),
                Map.of(FTB + "bronze_ingot", 4));
    }

    @GameTest(template = "gametest_empty", batch = "later_12", timeoutTicks = 500)
    public static void arcFurnaceMeltsOreDust(GameTestHelper helper) {
        MachineBatch.run(helper, ARC_FURNACE, 60, Map.of(FTB + "osmium_dust", 1), Map.of(FTB + "osmium_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "later_13", timeoutTicks = 500)
    public static void autoclaveVulcanizes(GameTestHelper helper) {
        MachineBatch.run(helper, AUTOCLAVE, 60, Map.of(FAB + "rubber_compound", 1), Map.of(FAB + "vulcanized_rubber", 1));
    }

    @GameTest(template = "gametest_empty", batch = "later_14", timeoutTicks = 500)
    public static void autoclavePressesPhenolicBoard(GameTestHelper helper) {
        MachineBatch.run(helper, AUTOCLAVE, 60, Map.of(FTB + "copper_plate", 3, "minecraft:paper", 2, FAB + "coal_tar", 250),
                Map.of(FAB + "phenolic_board", 2));
    }

    @GameTest(template = "gametest_empty")
    public static void everyFormOfTheEarlyMetalsIsThere(GameTestHelper helper) {
        if (BuiltInRegistries.BLOCK.containsKey(FabCore.id("rolling_mill"))) {
            for (String metal : List.of("copper", "iron", "bronze")) {
                for (String recipe : new String[] {"extrusion_press/%s_rod", "extrusion_press/%s_gear", "extrusion_press/%s_blade",
                        "rolling_mill/%s_plate", "rolling_mill/%s_wire"}) {
                    String id = recipe.formatted(metal);
                    helper.assertTrue(helper.getLevel().getRecipeManager().byKey(FabCore.id(id)).isPresent(), "No " + id);
                }
            }
        }
        helper.succeed();
    }
}
