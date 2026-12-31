package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalStorage;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.MachineDefaults;
import dev.fabmods.core.multiblock.MachineSettings;
import dev.fabmods.core.multiblock.RepeatedColumns;
import java.util.stream.Stream;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Boiler with its repeated middle layer and the Jumbo Dynamo, run for real. Their definitions are in the playground
 * instance: the tests that build them pass unchecked where the development run does not have a copy in
 * {@code ldlib2/assets/mbd2}. Each has a batch of its own, since it builds beyond the test area.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class SteamPowerGameTests {
    private static final ResourceLocation BOILER = FabCore.id("boiler");
    private static final ResourceLocation JUMBO = FabCore.id("jumbo_dynamo");

    @GameTest(template = "gametest_empty")
    public static void settingsAreLoaded(GameTestHelper helper) {
        RepeatedColumns.Settings boiler = RepeatedColumns.get(BOILER);
        helper.assertTrue(boiler != null && boiler.axis() == RepeatedColumns.Axis.HEIGHT && boiler.fuelPerRecipe()
                && RepeatedColumns.maxParallel(boiler, 4) == 4, "repeated_columns/boiler.json reads as " + boiler);
        RepeatedColumns.Settings jumbo = RepeatedColumns.get(JUMBO);
        helper.assertTrue(jumbo != null && jumbo.axis() == RepeatedColumns.Axis.NONE
                && RepeatedColumns.maxParallel(jumbo, 1) == 8, "repeated_columns/jumbo_dynamo.json reads as " + jumbo);
        helper.assertTrue(MachineDefaults.voids(JUMBO, MachineSettings.Void.FLUIDS)
                && !MachineDefaults.voids(JUMBO, MachineSettings.Void.CHEMICALS), "The Jumbo Dynamo should void fluids only");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void fuelBurnsOncePerRecipe(GameTestHelper helper) {
        // MBD2 takes one more tick off afterwards.
        helper.assertTrue(RepeatedColumns.fuelTimeLeft(800, 4) == 797, "4 recipes should burn 3 ticks more");
        helper.assertTrue(RepeatedColumns.fuelTimeLeft(800, 1) == 800, "1 recipe should burn nothing more");
        helper.assertTrue(RepeatedColumns.fuelTimeLeft(2, 4) == 1, "MBD2 should end the fuel itself");
        helper.assertTrue(RepeatedColumns.fuelTimeLeft(0, 4) == 0, "No fuel should stay no fuel");
        helper.succeed();
    }

    private static void set(GameTestHelper helper, BlockPos pos, Block block) {
        helper.getLevel().setBlockAndUpdate(pos, block.defaultBlockState());
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(FabCore.id(id));
    }

    private static MBDMultiblockMachine machine(GameTestHelper helper, BlockPos pos) {
        return (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
    }

    private static <T> Stream<T> traits(MBDMultiblockMachine machine, Class<T> type) {
        return machine.getAdditionalTraits().stream().filter(type::isInstance).map(type::cast);
    }

    private static ChemicalStorage gas(MBDMultiblockMachine machine) {
        return traits(machine, ChemicalTankCapabilityTrait.class).findFirst().orElseThrow().storages[0];
    }

    /** Builds a Boiler with the given number of middle layers, its controller at pos facing north. */
    private static void buildBoiler(GameTestHelper helper, BlockPos pos, int middle) {
        int height = middle + 4;
        for (int y = 0; y < height; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = 0; z < 5; z++) {
                    boolean inside = Math.abs(x) < 2 && z > 0 && z < 4 && y > 0 && y < height - 1;
                    boolean corner = Math.abs(x) == 2 && z % 4 == 0;
                    boolean door = y == 1 && z == 0 && Math.abs(x) == 1;
                    set(helper, pos.offset(x, y, z), inside ? Blocks.AIR : y < 2 && !door ? block("refractory_bricks")
                            : !corner ? block("riveted_iron_casing") : y < height - 1 ? Blocks.IRON_BARS : Blocks.AIR);
                }
            }
        }
        set(helper, pos.offset(0, height - 1, 2), block("exhaust_port"));
        set(helper, pos, block("boiler"));
    }

    private static void boiler(GameTestHelper helper, int middle) {
        if (!BuiltInRegistries.BLOCK.containsKey(BOILER)) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 0));
        buildBoiler(helper, pos, middle);
        helper.runAfterDelay(40, () -> {
            MBDMultiblockMachine machine = machine(helper, pos);
            helper.assertTrue(machine.isFormed(), "The Boiler does not form with " + middle + " middle layers");
            helper.assertTrue(RepeatedColumns.columns(machine) == middle, "Counted " + RepeatedColumns.columns(machine) + " layers");
            traits(machine, ItemSlotCapabilityTrait.class).findFirst().orElseThrow().storage
                    .insertItem(0, new ItemStack(Items.COAL), false);
            var water = traits(machine, FluidTankCapabilityTrait.class).findFirst().orElseThrow().storages[0];
            // Little water at first, a bit more than one layer takes: it must go up to all layers once there is more.
            for (int t = 0; t < 20; t++) {
                helper.runAfterDelay(t, () -> water.fill(new FluidStack(Fluids.WATER, 21), FluidAction.EXECUTE));
            }
            helper.runAfterDelay(20, () -> {
                water.fill(new FluidStack(Fluids.WATER, 8000), FluidAction.EXECUTE);
                helper.runAfterDelay(20, () -> {
                    long steam = gas(machine).getStored();
                    int fuel = machine.getRecipeLogic().getFuelTime();
                    helper.runAfterDelay(20, () -> {
                        long made = gas(machine).getStored() - steam;
                        int burnt = fuel - machine.getRecipeLogic().getFuelTime();
                        helper.assertTrue(made == 400L * middle, middle + " layers made " + made + " mB in 20 ticks");
                        helper.assertTrue(burnt == 20 * middle, middle + " layers burnt " + burnt + " ticks of fuel in 20 ticks");
                        helper.succeed();
                    });
                });
            });
        });
    }

    @GameTest(template = "gametest_empty", batch = "boiler_1", timeoutTicks = 200)
    public static void boilerWithOneMiddleLayer(GameTestHelper helper) {
        boiler(helper, 1);
    }

    @GameTest(template = "gametest_empty", batch = "boiler_2", timeoutTicks = 200)
    public static void boilerWithTwoMiddleLayers(GameTestHelper helper) {
        boiler(helper, 2);
    }

    @GameTest(template = "gametest_empty", batch = "boiler_4", timeoutTicks = 200)
    public static void boilerWithFourMiddleLayers(GameTestHelper helper) {
        boiler(helper, 4);
    }

    @GameTest(template = "gametest_empty", batch = "boiler_5", timeoutTicks = 200)
    public static void boilerWithFiveMiddleLayersDoesNotForm(GameTestHelper helper) {
        if (!BuiltInRegistries.BLOCK.containsKey(BOILER)) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 0));
        buildBoiler(helper, pos, 5);
        helper.runAfterDelay(40, () -> {
            helper.assertFalse(machine(helper, pos).isFormed(), "The Boiler forms with 5 middle layers");
            helper.succeed();
        });
    }

    /** Full load, part load, and full load again with the water tank full and nothing that takes the water. */
    @GameTest(template = "gametest_empty", batch = "jumbo_dynamo", timeoutTicks = 300)
    public static void jumboDynamoTurnsSteamIntoPower(GameTestHelper helper) {
        if (!BuiltInRegistries.BLOCK.containsKey(JUMBO)) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 0));
        MachineBatch.build(helper, new MachineBatch.Machine("jumbo_dynamo"), pos);
        // coils that weathered count too
        BlockPos.betweenClosed(pos.offset(-3, 1, 0), pos.offset(3, 2, 0)).forEach(cell -> {
            if (helper.getLevel().getBlockState(cell).is(Blocks.COPPER_BLOCK)) {
                set(helper, cell, Blocks.WEATHERED_COPPER);
            }
        });
        helper.runAfterDelay(40, () -> {
            MBDMultiblockMachine machine = machine(helper, pos);
            helper.assertTrue(machine.isFormed(), "The Jumbo Dynamo does not form");
            var energy = traits(machine, ForgeEnergyCapabilityTrait.class).findFirst().orElseThrow().storage;
            var water = traits(machine, FluidTankCapabilityTrait.class).findFirst().orElseThrow().storages[0];
            run(helper, machine, 400, () -> {
                helper.assertTrue(energy.getEnergyStored() == 10240, "400 mB of steam made " + energy.getEnergyStored() + " FE");
                helper.assertTrue(water.getFluidAmount() == 400, "400 mB of steam gave back " + water.getFluidAmount() + " mB of water");
                energy.extractEnergy(Integer.MAX_VALUE, false);
                run(helper, machine, 15, () -> {
                    helper.assertTrue(energy.getEnergyStored() == 384, "15 mB of steam made " + energy.getEnergyStored() + " FE");
                    energy.extractEnergy(Integer.MAX_VALUE, false);
                    water.setFluid(new FluidStack(Fluids.WATER, water.getCapacity()));
                    run(helper, machine, 400, () -> {
                        helper.assertTrue(energy.getEnergyStored() == 10240,
                                "With a full water tank 400 mB of steam made " + energy.getEnergyStored() + " FE in the same time");
                        helper.succeed();
                    });
                });
            });
        });
    }

    /** Gives the machine steam and checks after 10 ticks of full load and the up to 5 ticks until it starts. */
    private static void run(GameTestHelper helper, MBDMultiblockMachine machine, int steam, Runnable then) {
        gas(machine).setStack(new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(
                MekanismAPI.CHEMICAL_REGISTRY.get(ResourceLocation.parse("mekanism:steam"))), steam));
        helper.runAfterDelay(17, then);
    }
}
