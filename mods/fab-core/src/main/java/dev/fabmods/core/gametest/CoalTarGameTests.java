package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.fluid.ModFluids;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The two coal tar recipes of the Leaching Plant, run for real: the gas decides which of them runs. Like the machines of
 * {@link SteamPowerGameTests} the definition is in the playground instance, so the tests pass unchecked where the
 * development run does not have a copy in {@code ldlib2/assets/mbd2}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class CoalTarGameTests {
    private static final ResourceLocation LEACHING_PLANT = FabCore.id("leaching_plant");

    @GameTest(template = "gametest_empty", batch = "coal_tar_frother", timeoutTicks = 300)
    public static void sodiumMakesFrother(GameTestHelper helper) {
        leach(helper, "mekanism:sodium", 100, machine -> {
            FluidStack made = tank(machine, 1);
            helper.assertTrue(made.is(ModFluids.FROTHER.source().get()) && made.getAmount() == 250, "Made " + made);
            helper.assertTrue(salt(machine) == 0, "Made Ammonium Chloride with sodium");
        });
    }

    @GameTest(template = "gametest_empty", batch = "coal_tar_ammonium_chloride", timeoutTicks = 300)
    public static void hydrogenChlorideMakesAmmoniumChloride(GameTestHelper helper) {
        leach(helper, "mekanism:hydrogen_chloride", 200, machine -> {
            helper.assertTrue(salt(machine) == 1, "Made " + salt(machine) + " Ammonium Chloride");
            helper.assertTrue(tank(machine, 1).isEmpty(), "Made " + tank(machine, 1) + " with hydrogen chloride");
        });
    }

    /** Builds the machine, gives it one batch of coal tar and the gas, and checks after the recipe that both are gone. */
    private static void leach(GameTestHelper helper, String gas, int amount, Consumer<MBDMultiblockMachine> check) {
        if (!BuiltInRegistries.BLOCK.containsKey(LEACHING_PLANT)) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 0));
        var casing = BuiltInRegistries.BLOCK.get(FabCore.id("steel_casing")).defaultBlockState();
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y < 4; y++) {
                for (int z = 0; z < 3; z++) {
                    boolean inside = x == 0 && z == 1 && y > 0 && y < 3;
                    helper.getLevel().setBlockAndUpdate(pos.offset(x, y, z), inside ? Blocks.AIR.defaultBlockState() : casing);
                }
            }
        }
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(LEACHING_PLANT).defaultBlockState());
        helper.runAfterDelay(40, () -> {
            MBDMultiblockMachine machine = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
            helper.assertTrue(machine.isFormed(), "The Leaching Plant does not form");
            var energy = traits(machine, ForgeEnergyCapabilityTrait.class).findFirst().orElseThrow().storage;
            // the recipe needs more than the storage holds, so the power keeps coming like from a cable
            MachineBatch.feed(helper, energy, Integer.MAX_VALUE, 20, 9);
            var gases = traits(machine, ChemicalTankCapabilityTrait.class).findFirst().orElseThrow().storages;
            gases[0].setStack(new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(
                    MekanismAPI.CHEMICAL_REGISTRY.get(ResourceLocation.parse(gas))), amount));
            traits(machine, FluidTankCapabilityTrait.class).findFirst().orElseThrow().storages[0]
                    .setFluid(new FluidStack(ModFluids.COAL_TAR.source().get(), 250));
            helper.runAfterDelay(190, () -> {
                helper.assertTrue(tank(machine, 0).isEmpty(), "Coal tar left: " + tank(machine, 0));
                helper.assertTrue(gases[0].isEmpty(), "Gas left: " + gases[0].getStored());
                check.accept(machine);
                helper.succeed();
            });
        });
    }

    private static <T> Stream<T> traits(MBDMultiblockMachine machine, Class<T> type) {
        return machine.getAdditionalTraits().stream().filter(type::isInstance).map(type::cast);
    }

    /** The fluid of the machine's tanks: 0 the input, 1 the output. */
    private static FluidStack tank(MBDMultiblockMachine machine, int index) {
        return traits(machine, FluidTankCapabilityTrait.class).flatMap(trait -> Stream.of(trait.storages)).toList().get(index).getFluid();
    }

    private static int salt(MBDMultiblockMachine machine) {
        int count = 0;
        for (var trait : traits(machine, ItemSlotCapabilityTrait.class).toList()) {
            for (int slot = 0; slot < trait.storage.getSlots(); slot++) {
                var stack = trait.storage.getStackInSlot(slot);
                count += stack.is(ModContent.AMMONIUM_CHLORIDE.get()) ? stack.getCount() : 0;
            }
        }
        return count;
    }
}
