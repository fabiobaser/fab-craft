package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.multiblock.MachinePower;
import dev.fabmods.core.multiblock.Overclocking;
import dev.fabmods.core.multiblock.RepeatedColumns;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Overclocking Hatch. The definitions are in the playground instance, so the tests of machines pass unchecked where
 * the development run has no copy in {@code ldlib2/assets/mbd2}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class OverclockingGameTests {
    private static final String HATCH = "overclocking_hatch";

    /** Four times as many circuits give twice the bonus. */
    @GameTest(template = "gametest_empty")
    public static void circuitsGiveTheirSpeeds(GameTestHelper helper) {
        Overclocking.Settings s = Overclocking.settings();
        check(helper, s, ModContent.ANALOG_CIRCUIT.get(), 1.125, 1.25, 1.5, 2);
        check(helper, s, ModContent.ELECTRONIC_CIRCUIT.get(), 1.375, 1.75, 2.5, 4);
        check(helper, s, ModContent.DIGITAL_CIRCUIT.get(), 1.875, 2.75, 4.5, 8);
        check(helper, s, ModContent.QUANTUM_CIRCUIT.get(), 2.875, 4.75, 8.5, 16);
        check(helper, s, Items.STONE, 1, 1, 1, 1);
        helper.assertTrue(Math.abs(s.power(2) - 3) < 0.01 && Math.abs(s.power(16) - 81) < 0.1,
                "Power at twice and 16 times the speed is " + s.power(2) + " and " + s.power(16));
        helper.succeed();
    }

    private static void check(GameTestHelper helper, Overclocking.Settings s, Item circuit, double... speeds) {
        int[] counts = {1, 4, 16, 64};
        for (int i = 0; i < counts.length; i++) {
            double speed = s.speed(new ItemStack(circuit, counts[i]));
            helper.assertTrue(Math.abs(speed - speeds[i]) < 1e-9, counts[i] + " " + circuit + " give " + speed);
        }
    }

    @GameTest(template = "gametest_empty")
    public static void hatchTakesOnlyTheCircuits(GameTestHelper helper) {
        if (!BuiltInRegistries.BLOCK.containsKey(FabCore.id(HATCH))) {
            helper.succeed();
            return;
        }
        var hatch = HatchAutoIOGameTests.place(helper, new BlockPos(1, 1, 1), HATCH);
        var storage = HatchAutoIOGameTests.trait(hatch, ItemSlotCapabilityTrait.class).storage;
        helper.assertTrue(storage.getSlots() == 1, "The hatch should have one slot, has " + storage.getSlots());
        for (Item wrong : new Item[] {Items.IRON_INGOT, ModContent.ADVANCED_DIGITAL_CIRCUIT.get()}) {
            helper.assertTrue(storage.insertItem(0, new ItemStack(wrong), true).getCount() == 1, "The hatch takes " + wrong);
        }
        helper.assertTrue(storage.insertItem(0, new ItemStack(ModContent.QUANTUM_CIRCUIT.get(), 64), false).isEmpty(),
                "The hatch should take 64 Quantum Circuits");
        helper.succeed();
    }

    /** A steel plate takes 80 ticks at 1,024 FE/t; at 8 times the speed 10, for 27 times the power. */
    @GameTest(template = "gametest_empty", batch = "overclock_1", timeoutTicks = 300)
    public static void digitalCircuitsMakeEightTimesAsFast(GameTestHelper helper) {
        rollingMill(helper, ModContent.DIGITAL_CIRCUIT.get(), 64, true, mill -> {
            energy(mill).receiveEnergy(Integer.MAX_VALUE, false);
            insert(mill, "ftbmaterials:steel_ingot", 64);
            powered(helper, mill, 60);
            // From one recipe to the next the machine may stand still for a tick, and then none runs.
            whenWorking(helper, mill, 12, 10, () -> {
                MBDRecipe running = mill.getRecipeLogic().getLastRecipe();
                helper.assertTrue(running != null && running.duration == 10, "The recipe takes "
                        + (running == null ? "nothing" : running.duration + " ticks"));
                int fe = ForgeEnergyRecipeCapability.CAP.of(running.inputs.get(ForgeEnergyRecipeCapability.CAP).getFirst().content);
                helper.assertTrue(Math.abs(fe / RepeatedColumns.running(mill) - 27 * 1024) < 100,
                        RepeatedColumns.running(mill) + " recipes take " + fe + " FE/t");
            });
            helper.runAfterDelay(50, () -> {
                helper.assertTrue(plates(mill) >= 21, "After 50 ticks there are " + plates(mill) + " plates");
                helper.assertTrue(circuits(mill) == 64, "The circuits are used up: " + circuits(mill));
                helper.succeed();
            });
        });
    }

    /** MBD2 repeats the last recipe: without the circuits the next one must be slow again. */
    @GameTest(template = "gametest_empty", batch = "overclock_2", timeoutTicks = 300)
    public static void withoutTheCircuitsTheMachineIsSlowAgain(GameTestHelper helper) {
        rollingMill(helper, ModContent.DIGITAL_CIRCUIT.get(), 64, true, mill -> {
            insert(mill, "ftbmaterials:steel_ingot", 64);
            powered(helper, mill, 80);
            helper.runAfterDelay(16, () -> hatchItems(mill).setStackInSlot(0, ItemStack.EMPTY));
            helper.runAfterDelay(60, () -> {
                MBDRecipe running = mill.getRecipeLogic().getLastRecipe();
                helper.assertTrue(running != null && running.duration == 80, "The recipe takes "
                        + (running == null ? "nothing" : running.duration + " ticks"));
                helper.succeed();
            });
        });
    }

    /** At 16 times the speed a tick takes 81 times the FE, which the machine's own storage can hold. */
    @GameTest(template = "gametest_empty", batch = "overclock_3", timeoutTicks = 300)
    public static void theFastestRecipeStarts(GameTestHelper helper) {
        rollingMill(helper, ModContent.QUANTUM_CIRCUIT.get(), 64, true, mill -> {
            insert(mill, "ftbmaterials:steel_ingot", 2);
            powered(helper, mill, 60);
            helper.runAfterDelay(50, () -> {
                helper.assertTrue(plates(mill) == 2, "After 50 ticks there are " + plates(mill) + " plates");
                helper.succeed();
            });
        });
    }

    /** Without power the overclocked machine waits for energy, like any other. */
    @GameTest(template = "gametest_empty", batch = "overclock_4", timeoutTicks = 300)
    public static void withoutPowerItSaysSo(GameTestHelper helper) {
        rollingMill(helper, ModContent.QUANTUM_CIRCUIT.get(), 64, false, mill -> {
            energy(mill).receiveEnergy(2048, false); // two ticks at the normal speed, none at this one
            insert(mill, "ftbmaterials:steel_ingot", 1);
            helper.runAfterDelay(50, () -> {
                var reason = mill.getRecipeLogic().getWaitingReason();
                helper.assertTrue(mill.getRecipeLogic().isWaiting() && reason != null
                        && reason.getContents() instanceof TranslatableContents t
                        && t.getKey().equals(MachinePower.NOT_ENOUGH_ENERGY), "The mill says " + reason);
                helper.succeed();
            });
        });
    }

    /** Checks after {@code delay} ticks, or in one of the next {@code tries} ticks if the machine is between two recipes. */
    static void whenWorking(GameTestHelper helper, MBDMultiblockMachine mill, int delay, int tries, Runnable check) {
        helper.runAfterDelay(delay, () -> {
            if (mill.getRecipeLogic().isWorking()) {
                check.run();
                return;
            }
            helper.assertTrue(tries > 0, "The mill does not work: " + mill.getRecipeLogic().getStatus() + ", "
                    + mill.getRecipeLogic().getWaitingReason());
            whenWorking(helper, mill, 1, tries - 1, check);
        });
    }

    static void rollingMill(GameTestHelper helper, Item circuit, int count, boolean charged, Consumer<MBDMultiblockMachine> then) {
        ResourceLocation id = FabCore.id("rolling_mill");
        if (!BuiltInRegistries.BLOCK.containsKey(id) || !BuiltInRegistries.BLOCK.containsKey(FabCore.id(HATCH))) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 0));
        BlockState casing = BuiltInRegistries.BLOCK.get(FabCore.id("aluminium_casing")).defaultBlockState();
        for (int x = -2; x <= 2; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 2; z++) {
                    helper.getLevel().setBlockAndUpdate(pos.offset(x, y, z), casing);
                }
            }
        }
        BlockPos hatch = pos.offset(1, 1, 0);
        helper.getLevel().setBlockAndUpdate(hatch, BuiltInRegistries.BLOCK.get(FabCore.id(HATCH)).defaultBlockState());
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(id).defaultBlockState());
        MachineBatch.whenFormed(helper, pos, "The Rolling Mill does not form with an Overclocking Hatch", mill -> {
            hatchItems(mill).setStackInSlot(0, new ItemStack(circuit, count));
            if (charged) {
                fill(mill);
            }
            then.accept(mill);
        });
    }

    static void powered(GameTestHelper helper, MBDMultiblockMachine mill, int ticks) {
        fill(mill);
        if (ticks > 0) {
            helper.runAfterDelay(1, () -> powered(helper, mill, ticks - 1));
        }
    }

    private static void fill(MBDMultiblockMachine mill) {
        while (energy(mill).receiveEnergy(Integer.MAX_VALUE, false) > 0) {
            // the storage takes a limited amount at a time
        }
    }

    private static com.lowdragmc.mbd2.common.trait.forgeenergy.CopiableEnergyStorage energy(MBDMultiblockMachine mill) {
        return HatchAutoIOGameTests.trait(mill, ForgeEnergyCapabilityTrait.class).storage;
    }

    private static com.lowdragmc.mbd2.common.trait.item.LargeItemStackTransfer hatchItems(MBDMultiblockMachine mill) {
        return HatchAutoIOGameTests.trait((com.lowdragmc.mbd2.common.machine.MBDMachine) mill.getParts().iterator().next(),
                ItemSlotCapabilityTrait.class).storage;
    }

    static void insert(MBDMultiblockMachine mill, String item, int count) {
        HatchAutoIOGameTests.trait(mill, ItemSlotCapabilityTrait.class).storage
                .setStackInSlot(0, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)), count));
    }

    private static int circuits(MBDMultiblockMachine mill) {
        return hatchItems(mill).getStackInSlot(0).getCount();
    }

    private static int plates(MBDMultiblockMachine mill) {
        return mill.getAdditionalTraits().stream().filter(ItemSlotCapabilityTrait.class::isInstance)
                .map(t -> ((ItemSlotCapabilityTrait) t).storage.getStackInSlot(0))
                .filter(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("steel_plate"))
                .mapToInt(ItemStack::getCount).sum();
    }
}
