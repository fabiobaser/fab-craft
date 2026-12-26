package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The ore multiplication: 2 or 5 ingots per raw ore, see {@link MachineBatch}. The Washing Trommel turns with Create
 * rotation, and the Flotation Cell and the Pressure Leach Vessel are no plain boxes, so only the presence of their
 * recipes is checked.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class OreChainGameTests {
    private static final String FTB = "ftbmaterials:";
    private static final String FAB = "fabcore:";
    private static final List<String> METALS = List.of("iron", "copper", "gold", "tin", "zinc", "lead", "osmium", "uranium");

    @GameTest(template = "gametest_empty", batch = "ore_1", timeoutTicks = 500)
    public static void jawCrusherBreaksRawGold(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("jaw_crusher", "fabcore:riveted_iron_casing", 3, 3, 0), 100,
                Map.of("minecraft:raw_gold", 1, "mekanism:steam", 50), Map.of(FTB + "gold_chunk", 1));
    }

    @GameTest(template = "gametest_empty", batch = "ore_2", timeoutTicks = 500)
    public static void ballMillDoublesTheChunk(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("ball_mill", "fabcore:steel_casing", 5, 3, 0), 160,
                Map.of(FTB + "tin_chunk", 1, "minecraft:water", 250), Map.of(FTB + "tin_dirty_dust", 2));
    }

    @GameTest(template = "gametest_empty", batch = "ore_3", timeoutTicks = 500)
    public static void leachingPlantGrowsCrystals(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("leaching_plant", "fabcore:steel_casing", 3, 4, 0), 200,
                Map.of(FTB + "zinc_shard", 5, FAB + "epoxy_resin", 50, "mekanism:hydrogen_chloride", 200),
                Map.of(FTB + "zinc_crystal", 5));
    }

    @GameTest(template = "gametest_empty", batch = "ore_4", timeoutTicks = 500)
    public static void electrolyticCellMakesFiveIngots(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("electrolytic_cell", "fabcore:steel_casing", 5, 3, 0), 200,
                Map.of(FTB + "lead_crystal", 5), Map.of(FTB + "lead_ingot", 5));
    }

    @GameTest(template = "gametest_empty", batch = "ore_5", timeoutTicks = 500)
    public static void sinterPlantTakesIronDust(GameTestHelper helper) {
        sinter(helper, FTB + "iron_dust", 4, FAB + "iron_sinter");
    }

    @GameTest(template = "gametest_empty", batch = "ore_6", timeoutTicks = 500)
    public static void sinterPlantTakesOsmiumClumps(GameTestHelper helper) {
        sinter(helper, FTB + "osmium_clump", 2, FTB + "osmium_ingot");
    }

    private static void sinter(GameTestHelper helper, String in, int count, String out) {
        MachineBatch.run(helper, new MachineBatch.Machine("sinter_plant", "fabcore:riveted_iron_casing", 5, 2, 0, true), 200,
                Map.of(in, count, FAB + "quicklime", 1, FTB + "coal_coke_dust", 1, FAB + "compressed_air", 200), Map.of(out, count));
    }

    @GameTest(template = "gametest_empty", batch = "ore_7", timeoutTicks = 500)
    public static void clayKilnMeltsGoldDust(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("clay_kiln", "fabcore:fire_bricks", 3, 3, 0), 160,
                Map.of(FTB + "gold_dust", 1), Map.of("minecraft:gold_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "ore_8", timeoutTicks = 500)
    public static void roastingKilnMeltsLeadClump(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("roasting_kiln", "minecraft:stone_bricks", 3, 2, 0), 160,
                Map.of(FTB + "lead_clump", 1), Map.of(FTB + "lead_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "ore_9", timeoutTicks = 500)
    public static void leachingPlantTakesUraniumDust(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("leaching_plant", "fabcore:steel_casing", 3, 4, 0), 200,
                Map.of(FTB + "uranium_dust", 1, "mekanism:sulfuric_acid", 250), Map.of("mekanism:yellow_cake_uranium", 1));
    }

    @GameTest(template = "gametest_empty", batch = "ore_10", timeoutTicks = 500)
    public static void arcFurnaceMeltsByProduct(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("arc_furnace", "fabcore:aluminium_casing", 3, 4, 2, true), 200,
                Map.of(FTB + "silver_dirty_dust", 1, FTB + "coal_coke_gem", 1), Map.of(FTB + "silver_ingot", 1));
    }

    @GameTest(template = "gametest_empty")
    public static void everyMetalHasTheWholeChain(GameTestHelper helper) {
        if (BuiltInRegistries.BLOCK.containsKey(FabCore.id("flotation_cell"))) {
            for (String metal : METALS) {
                for (String recipe : new String[] {"jaw_crusher/raw_%s", "ball_mill/%s_chunk", "washing_trommel/%s_dirty_dust",
                        "flotation_cell/%s_dirty_dust", "pressure_leach_vessel/%s_clump", "leaching_plant/%s_shard",
                        "electrolytic_cell/%s_crystal"}) {
                    String id = recipe.formatted(metal);
                    helper.assertTrue(helper.getLevel().getRecipeManager().byKey(FabCore.id(id)).isPresent(), "No " + id);
                }
            }
        }
        helper.succeed();
    }
}
