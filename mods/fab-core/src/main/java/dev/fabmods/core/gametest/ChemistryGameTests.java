package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.compat.mekanism.ModChemicals;
import dev.fabmods.core.multiblock.Hatches;
import java.util.Map;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The chemistry machines (docs/decisions/chemistry.md) run for real: the gases of the Electrolyzer, the acids of the
 * Chemical Reactor, and the way from air to fertilizer. See {@link MachineBatch}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChemistryGameTests {
    private static final MachineBatch.Machine ELECTROLYZER =
            new MachineBatch.Machine("electrolyzer", "fabcore:steel_casing", 5, 3, 0);
    private static final MachineBatch.Machine REACTOR =
            new MachineBatch.Machine("chemical_reactor", "fabcore:steel_casing", 3, 5, 0);
    private static final MachineBatch.Machine CONVERTER =
            new MachineBatch.Machine("haber_bosch_converter", "fabcore:aluminium_casing", 3, 6, 0);
    private static final MachineBatch.Machine CRACKER =
            new MachineBatch.Machine("steam_cracker", "fabcore:aluminium_casing", 5, 5, 2, true);

    @GameTest(template = "gametest_empty", batch = "chemistry_water", timeoutTicks = 600)
    public static void electrolyzerSplitsWater(GameTestHelper helper) {
        MachineBatch.run(helper, ELECTROLYZER, 200, Map.of("minecraft:water", 500),
                Map.of("mekanism:hydrogen", 500, "mekanism:oxygen", 250));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_brine", timeoutTicks = 600)
    public static void electrolyzerSplitsBrine(GameTestHelper helper) {
        MachineBatch.run(helper, ELECTROLYZER, 200, Map.of("mekanism:brine", 2000),
                Map.of("mekanism:sodium", 200, "mekanism:chlorine", 200));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_hydrogen_chloride", timeoutTicks = 600)
    public static void reactorMakesHydrogenChloride(GameTestHelper helper) {
        MachineBatch.run(helper, REACTOR, 100, Map.of("mekanism:hydrogen", 500, "mekanism:chlorine", 500),
                Map.of("mekanism:hydrogen_chloride", 500));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_sulfur_dioxide", timeoutTicks = 600)
    public static void reactorBurnsSulfur(GameTestHelper helper) {
        MachineBatch.run(helper, REACTOR, 100, Map.of("ftbmaterials:sulfur_dust", 5, "mekanism:oxygen", 500),
                Map.of("mekanism:sulfur_dioxide", 500));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_sulfuric_acid", timeoutTicks = 600)
    public static void reactorMakesSulfuricAcid(GameTestHelper helper) {
        MachineBatch.run(helper, REACTOR, 200,
                Map.of("mekanism:sulfur_dioxide", 500, "mekanism:oxygen", 250, "minecraft:water", 500),
                Map.of("mekanism:sulfuric_acid", 500));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_hydrofluoric_acid", timeoutTicks = 600)
    public static void reactorMakesHydrofluoricAcid(GameTestHelper helper) {
        MachineBatch.run(helper, REACTOR, 200, Map.of("ftbmaterials:fluorite_gem", 1, "mekanism:sulfuric_acid", 100),
                Map.of("mekanism:hydrofluoric_acid", 1000));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_ammonia", timeoutTicks = 600)
    public static void converterMakesAmmonia(GameTestHelper helper) {
        MachineBatch.run(helper, CONVERTER, 200, Map.of("fabcore:nitrogen", 500, "mekanism:hydrogen", 1500),
                Map.of("fabcore:ammonia", 1000));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_ammonium_sulfate", timeoutTicks = 600)
    public static void reactorMakesAmmoniumSulfate(GameTestHelper helper) {
        MachineBatch.run(helper, REACTOR, 200, Map.of("fabcore:ammonia", 500, "mekanism:sulfuric_acid", 250),
                Map.of("fabcore:ammonium_sulfate", 4));
    }

    @GameTest(template = "gametest_empty", batch = "chemistry_npk", timeoutTicks = 600)
    public static void reactorMixesFertilizer(GameTestHelper helper) {
        MachineBatch.run(helper, REACTOR, 200,
                Map.of("fabcore:ammonium_sulfate", 4, "fabcore:phosphorus", 1, "ftbmaterials:niter_dust", 2),
                Map.of("fabcore:npk_fertilizer", 4));
    }

    /** The fuels come from Mekanism Diesel Generators; without it the machine still forms, but has nothing to crack. */
    @GameTest(template = "gametest_empty", batch = "chemistry_ethene", timeoutTicks = 800)
    public static void crackerMakesEthene(GameTestHelper helper) {
        if (ModList.get().isLoaded("mekanismdieselgenerators")) {
            MachineBatch.run(helper, CRACKER, 300, Map.of("mekanismdieselgenerators:kerosene", 1000, "mekanism:steam", 500),
                    Map.of("mekanism:ethene", 250));
        } else {
            MachineBatch.run(helper, CRACKER, 20, Map.of(), Map.of());
        }
    }

    /** A full nitrogen tank does not stop the Air Separator: it voids gases by default (machine_defaults). */
    @GameTest(template = "gametest_empty", batch = "chemistry_nitrogen_void", timeoutTicks = 600)
    public static void airSeparatorVoidsWhatDoesNotFit(GameTestHelper helper) {
        if (!BuiltInRegistries.BLOCK.containsKey(FabCore.id("air_separator"))) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 0));
        var casing = BuiltInRegistries.BLOCK.get(FabCore.id("aluminium_casing")).defaultBlockState();
        BlockPos.betweenClosed(pos.offset(-1, 0, 0), pos.offset(1, 6, 2))
                .forEach(p -> helper.getLevel().setBlockAndUpdate(p, casing));
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(FabCore.id("air_separator")).defaultBlockState());
        MachineBatch.whenFormed(helper, pos, "The Air Separator does not form", machine -> {
            var gases = MachineBatch.traits(machine, ChemicalTankCapabilityTrait.class).filter(Hatches::isOutput)
                    .findFirst().orElseThrow();
            var tank = gases.storages[0];
            tank.setStack(new ChemicalStack(ModChemicals.NITROGEN, tank.getCapacity()));
            int full = (int) tank.getCapacity();
            MachineBatch.traits(machine, FluidTankCapabilityTrait.class).findFirst().orElseThrow().storages[0]
                    .setFluid(new FluidStack(BuiltInRegistries.FLUID.get(FabCore.id("compressed_air")), 1000));
            for (int delay = 0; delay <= 200; delay += 20) {
                helper.runAfterDelay(delay, () -> MachineBatch.charge(machine));
            }
            helper.runAfterDelay(230, () -> {
                var found = MachineBatch.contents(machine);
                helper.assertTrue(found.equals(Map.of("fabcore:nitrogen", full, "mekanism:oxygen", 200, "fabcore:argon", 50)),
                        "The Air Separator holds " + found);
                helper.succeed();
            });
        });
    }
}
