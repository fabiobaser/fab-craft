package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The line from raw titanium to the ingot, with the argon and the graphite it depends on, run for real. See
 * {@link MachineBatch}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class TitaniumLineGameTests {
    @GameTest(template = "gametest_empty", batch = "titanium_graphite", timeoutTicks = 600)
    public static void calcinerMakesGraphite(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("calciner", "fabcore:steel_casing", 3, 5, 2), 200,
                Map.of("ftbmaterials:coal_coke_dust", 2),
                Map.of("ftbmaterials:graphite_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "titanium_argon", timeoutTicks = 600)
    public static void airSeparatorMakesArgon(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("air_separator", "fabcore:aluminium_casing", 3, 7, 0), 200,
                Map.of("fabcore:compressed_air", 1000),
                Map.of("fabcore:nitrogen", 750, "mekanism:oxygen", 200, "fabcore:argon", 50));
    }

    @GameTest(template = "gametest_empty", batch = "titanium_slag", timeoutTicks = 600)
    public static void slagFurnaceTakesRawTitanium(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("slag_furnace", "fabcore:aluminium_casing", 3, 4, 2), 240,
                Map.of("ftbmaterials:titanium_raw_ore", 1, "ftbmaterials:coal_coke_gem", 1),
                Map.of("fabcore:titanium_slag", 2));
    }

    @GameTest(template = "gametest_empty", batch = "titanium_chloride", timeoutTicks = 600)
    public static void chlorinatorMakesTetrachloride(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("chlorinator", "fabcore:aluminium_casing", 3, 4, 0), 200,
                Map.of("fabcore:titanium_slag", 1, "ftbmaterials:coal_coke_gem", 1, "mekanism:chlorine", 500),
                Map.of("fabcore:titanium_tetrachloride", 500));
    }

    @GameTest(template = "gametest_empty", batch = "titanium_sponge", timeoutTicks = 600)
    public static void krollReactorMakesSponge(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("kroll_reactor", "fabcore:aluminium_casing", 3, 4, 0), 400,
                Map.of("fabcore:titanium_tetrachloride", 500, "fabcore:magnesium_ingot", 2, "fabcore:argon", 100),
                Map.of("fabcore:titanium_sponge", 1, "fabcore:magnesium_chloride", 2));
    }

    @GameTest(template = "gametest_empty", batch = "titanium_ingot", timeoutTicks = 600)
    public static void vacuumRemelterMakesTitanium(GameTestHelper helper) {
        MachineBatch.run(helper, new MachineBatch.Machine("vacuum_remelter", "fabcore:aluminium_casing", 3, 5, 0), 300,
                Map.of("fabcore:titanium_sponge", 2),
                Map.of("ftbmaterials:titanium_ingot", 1));
    }
}
