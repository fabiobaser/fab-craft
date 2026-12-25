package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The steps of the platinum line in the machines that other lines use too, run for real. See
 * {@link MachineBatch}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class PlatinumLineGameTests {
    private static final String FTB = "ftbmaterials:";
    private static final String MEK = "mekanism:";
    private static final String FAB = "fabcore:";

    @GameTest(template = "gametest_empty", batch = "platinum_1", timeoutTicks = 500)
    public static void jawCrusherBreaksRawPlatinum(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("jaw_crusher", "fabcore:riveted_iron_casing", 3, 3, 0), 100,
                Map.of(FTB + "platinum_raw_ore", 1, MEK + "steam", 50), Map.of(FTB + "platinum_chunk", 1));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_2", timeoutTicks = 500)
    public static void ballMillGrindsPlatinumChunk(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("ball_mill", "fabcore:steel_casing", 5, 3, 0), 160,
                Map.of(FTB + "platinum_chunk", 1, "minecraft:water", 250), Map.of(FTB + "platinum_dirty_dust", 2));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_7", timeoutTicks = 500)
    public static void chlorinatorDissolvesResidue(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("chlorinator", "fabcore:aluminium_casing", 3, 4, 0), 300,
                Map.of(FAB + "pgm_residue", 1, MEK + "hydrogen_chloride", 200, MEK + "chlorine", 200),
                Map.of(FAB + "chloroplatinic_acid", 250), FTB + "osmium_chunk");
    }

    @GameTest(template = "gametest_empty", batch = "platinum_8", timeoutTicks = 500)
    public static void leachingPlantPrecipitatesSalt(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("leaching_plant", "fabcore:steel_casing", 3, 4, 0), 200,
                Map.of(FAB + "chloroplatinic_acid", 250, FAB + "ammonium_chloride", 1), Map.of(FAB + "platinum_salt", 1));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_9", timeoutTicks = 500)
    public static void calcinerBurnsSalt(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("calciner", "fabcore:steel_casing", 3, 5, 2), 200,
                Map.of(FAB + "platinum_salt", 1), Map.of(FAB + "platinum_sponge", 1, MEK + "chlorine", 100));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_10", timeoutTicks = 500)
    public static void vacuumRemelterMeltsSponge(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("vacuum_remelter", "fabcore:aluminium_casing", 3, 5, 0), 300,
                Map.of(FAB + "platinum_sponge", 2), Map.of(FTB + "platinum_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_copper", timeoutTicks = 500)
    public static void electrolyticCellReturnsCopper(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("electrolytic_cell", "fabcore:steel_casing", 5, 3, 0), 200,
                Map.of(FAB + "copper_sulfate", 1000), Map.of("minecraft:copper_ingot", 1, MEK + "sulfuric_acid", 250));
    }
}
