package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.FabCore;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The steps of the platinum line in the machines that other lines use too, run for real. Each test puts one batch into
 * the machine and checks everything that is in it after the recipe. Like {@link CoalTarGameTests} they pass unchecked
 * where the development run has no copy of the definitions.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class PlatinumLineGameTests {
    private static final String FTB = "ftbmaterials:";
    private static final String MEK = "mekanism:";
    private static final String FAB = "fabcore:";

    @GameTest(template = "gametest_empty", batch = "platinum_1", timeoutTicks = 500)
    public static void jawCrusherBreaksRawPlatinum(GameTestHelper helper) {
        run(helper, new Machine("jaw_crusher", "riveted_iron_casing", 3, 3, 0), 100,
                Map.of(FTB + "platinum_raw_ore", 1, MEK + "steam", 50), Map.of(FTB + "platinum_chunk", 1));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_2", timeoutTicks = 500)
    public static void ballMillGrindsPlatinumChunk(GameTestHelper helper) {
        run(helper, new Machine("ball_mill", "steel_casing", 5, 3, 0), 160,
                Map.of(FTB + "platinum_chunk", 1, "minecraft:water", 250), Map.of(FTB + "platinum_dirty_dust", 2));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_7", timeoutTicks = 500)
    public static void chlorinatorDissolvesResidue(GameTestHelper helper) {
        run(helper, new Machine("chlorinator", "aluminium_casing", 3, 4, 0), 300,
                Map.of(FAB + "pgm_residue", 1, MEK + "hydrogen_chloride", 200, MEK + "chlorine", 200),
                Map.of(FAB + "chloroplatinic_acid", 250));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_8", timeoutTicks = 500)
    public static void leachingPlantPrecipitatesSalt(GameTestHelper helper) {
        run(helper, new Machine("leaching_plant", "steel_casing", 3, 4, 0), 200,
                Map.of(FAB + "chloroplatinic_acid", 250, FAB + "ammonium_chloride", 1), Map.of(FAB + "platinum_salt", 1));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_9", timeoutTicks = 500)
    public static void calcinerBurnsSalt(GameTestHelper helper) {
        run(helper, new Machine("calciner", "steel_casing", 3, 5, 2), 200,
                Map.of(FAB + "platinum_salt", 1), Map.of(FAB + "platinum_sponge", 1, MEK + "chlorine", 100));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_10", timeoutTicks = 500)
    public static void vacuumRemelterMeltsSponge(GameTestHelper helper) {
        run(helper, new Machine("vacuum_remelter", "aluminium_casing", 3, 5, 0), 300,
                Map.of(FAB + "platinum_sponge", 2), Map.of(FTB + "platinum_ingot", 1));
    }

    @GameTest(template = "gametest_empty", batch = "platinum_copper", timeoutTicks = 500)
    public static void electrolyticCellReturnsCopper(GameTestHelper helper) {
        run(helper, new Machine("electrolytic_cell", "steel_casing", 5, 3, 0), 200,
                Map.of(FAB + "copper_sulfate", 1000), Map.of("minecraft:copper_ingot", 1, MEK + "sulfuric_acid", 250));
    }

    /** A box three blocks deep, with the controller in the middle of the front bottom row. */
    private record Machine(String name, String casing, int width, int height, int refractoryLayers) {
    }

    private static void run(GameTestHelper helper, Machine spec, int ticks, Map<String, Integer> in, Map<String, Integer> out) {
        ResourceLocation id = FabCore.id(spec.name);
        if (!BuiltInRegistries.BLOCK.containsKey(id)) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 0));
        for (int x = -(spec.width / 2); x <= spec.width / 2; x++) {
            for (int y = 0; y < spec.height; y++) {
                for (int z = 0; z < 3; z++) {
                    String block = y < spec.refractoryLayers ? "refractory_bricks" : spec.casing;
                    helper.getLevel().setBlockAndUpdate(pos.offset(x, y, z),
                            BuiltInRegistries.BLOCK.get(FabCore.id(block)).defaultBlockState());
                }
            }
        }
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(id).defaultBlockState());
        helper.runAfterDelay(40, () -> {
            MBDMultiblockMachine machine = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
            helper.assertTrue(machine.isFormed(), spec.name + " does not form");
            // the long recipes need more than the storage holds, so the power keeps coming like from a cable
            for (int delay = 0; delay <= ticks; delay += 20) {
                helper.runAfterDelay(delay, () -> charge(machine));
            }
            charge(machine);
            int[] next = new int[3];
            in.forEach((name, amount) -> insert(helper, machine, ResourceLocation.parse(name), amount, next));
            helper.runAfterDelay(ticks + 30, () -> {
                Map<String, Integer> found = contents(machine);
                found.remove(FTB + "osmium_chunk"); // by chance
                helper.assertTrue(found.equals(new TreeMap<>(out)), spec.name + " holds " + found + " instead of " + out);
                helper.succeed();
            });
        });
    }

    /** Chemicals first: Mekanism has fluids of the same names, but the recipes here take the chemicals. */
    private static void insert(GameTestHelper helper, MBDMultiblockMachine machine, ResourceLocation id, int amount, int[] next) {
        if (MekanismAPI.CHEMICAL_REGISTRY.containsKey(id)) {
            traits(machine, ChemicalTankCapabilityTrait.class).findFirst().orElseThrow().storages[next[0]++]
                    .setStack(new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(MekanismAPI.CHEMICAL_REGISTRY.get(id)), amount));
        } else if (BuiltInRegistries.FLUID.containsKey(id)) {
            traits(machine, FluidTankCapabilityTrait.class).findFirst().orElseThrow().storages[next[1]++]
                    .setFluid(new FluidStack(BuiltInRegistries.FLUID.get(id), amount));
        } else {
            helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id), "No item " + id);
            traits(machine, ItemSlotCapabilityTrait.class).findFirst().orElseThrow().storage
                    .setStackInSlot(next[2]++, new ItemStack(BuiltInRegistries.ITEM.get(id), amount));
        }
    }

    private static void charge(MBDMultiblockMachine machine) {
        traits(machine, ForgeEnergyCapabilityTrait.class).forEach(trait -> {
            while (trait.storage.receiveEnergy(Integer.MAX_VALUE, false) > 0) {
                // the storage takes a limited amount at a time
            }
        });
    }

    private static Map<String, Integer> contents(MBDMultiblockMachine machine) {
        Map<String, Integer> found = new TreeMap<>();
        traits(machine, ItemSlotCapabilityTrait.class).forEach(trait -> {
            for (int slot = 0; slot < trait.storage.getSlots(); slot++) {
                ItemStack stack = trait.storage.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    found.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount(), Integer::sum);
                }
            }
        });
        traits(machine, FluidTankCapabilityTrait.class).flatMap(trait -> Stream.of(trait.storages)).forEach(tank -> {
            if (!tank.getFluid().isEmpty()) {
                found.merge(BuiltInRegistries.FLUID.getKey(tank.getFluid().getFluid()).toString(), tank.getFluidAmount(), Integer::sum);
            }
        });
        traits(machine, ChemicalTankCapabilityTrait.class).flatMap(trait -> Stream.of(trait.storages)).forEach(tank -> {
            if (!tank.isEmpty()) {
                found.merge(tank.getStack().getTypeRegistryName().toString(), (int) tank.getStored(), Integer::sum);
            }
        });
        return found;
    }

    private static <T> Stream<T> traits(MBDMultiblockMachine machine, Class<T> type) {
        return machine.getAdditionalTraits().stream().filter(type::isInstance).map(type::cast);
    }
}
