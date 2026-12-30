package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.Hatches;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Builds a machine for a game test, puts one batch into it and checks everything that is in it after the recipe. The
 * definitions are in {@code modpack/overrides/ldlib2}, which the task {@code runGameTestServer} copies into its game folder.
 * A test passes unchecked if its machine is not there.
 */
final class MachineBatch {
    private MachineBatch() {
    }

    /**
     * A box three blocks deep, with the controller in the middle of the front bottom row. The refractory layers are at the
     * bottom, and the Exhaust Port is in the middle of the roof.
     */
    record Machine(String name, String casing, int width, int height, int refractoryLayers, boolean exhaust) {
        Machine(String name, String casing, int width, int height, int refractoryLayers) {
            this(name, casing, width, height, refractoryLayers, false);
        }
    }

    static void run(GameTestHelper helper, Machine spec, int ticks, Map<String, Integer> in, Map<String, Integer> out,
            String... byChance) {
        ResourceLocation id = FabCore.id(spec.name);
        if (!BuiltInRegistries.BLOCK.containsKey(id)) {
            helper.succeed();
            return;
        }
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 0));
        for (int x = -(spec.width / 2); x <= spec.width / 2; x++) {
            for (int y = 0; y < spec.height; y++) {
                for (int z = 0; z < 3; z++) {
                    String block = y < spec.refractoryLayers ? "fabcore:refractory_bricks" : spec.casing;
                    helper.getLevel().setBlockAndUpdate(pos.offset(x, y, z),
                            BuiltInRegistries.BLOCK.get(ResourceLocation.parse(block)).defaultBlockState());
                }
            }
        }
        if (spec.exhaust) {
            helper.getLevel().setBlockAndUpdate(pos.offset(0, spec.height - 1, 1),
                    BuiltInRegistries.BLOCK.get(FabCore.id("exhaust_port")).defaultBlockState());
        }
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(id).defaultBlockState());
        whenFormed(helper, pos, spec.name + " does not form", machine -> {
            // the long recipes need more than the storage holds, so the power keeps coming like from a cable
            for (int delay = 0; delay <= ticks; delay += 20) {
                helper.runAfterDelay(delay, () -> charge(machine));
            }
            charge(machine);
            traits(machine, ItemSlotCapabilityTrait.class).filter(trait -> trait.getDefinition().getName().equals("fuel"))
                    .forEach(trait -> trait.storage.setStackInSlot(0, new ItemStack(Items.CHARCOAL)));
            int[] next = new int[3];
            in.forEach((name, amount) -> insert(helper, machine, ResourceLocation.parse(name), amount, next));
            helper.runAfterDelay(ticks + 30, () -> {
                Map<String, Integer> found = contents(machine);
                List.of(byChance).forEach(found::remove);
                helper.assertTrue(found.equals(new TreeMap<>(out)), spec.name + " holds " + found + " instead of " + out);
                helper.succeed();
            });
        });
    }

    /** Runs the step once the machine has formed: MBD2 checks structures on another thread, which can take its time. */
    static void whenFormed(GameTestHelper helper, BlockPos pos, String otherwise, Consumer<MBDMultiblockMachine> then) {
        whenFormed(helper, pos, otherwise, then, 10);
    }

    private static void whenFormed(GameTestHelper helper, BlockPos pos, String otherwise, Consumer<MBDMultiblockMachine> then, int tries) {
        helper.runAfterDelay(20, () -> {
            MBDMultiblockMachine machine = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
            if (machine.isFormed()) {
                then.accept(machine);
            } else {
                helper.assertTrue(tries > 1, otherwise);
                whenFormed(helper, pos, otherwise, then, tries - 1);
            }
        });
    }

    /** Chemicals first if the machine takes any: Mekanism has fluids of the same names, but most recipes take the chemicals. */
    private static void insert(GameTestHelper helper, MBDMultiblockMachine machine, ResourceLocation id, int amount, int[] next) {
        var gasInput = traits(machine, ChemicalTankCapabilityTrait.class).filter(trait -> !Hatches.isOutput(trait)).findFirst();
        if (gasInput.isPresent() && MekanismAPI.CHEMICAL_REGISTRY.containsKey(id)) {
            gasInput.get().storages[next[0]++]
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

    /**
     * Gives the storage power every {@code interval} ticks from now on. Each step plans the next one: planning them all
     * at once from inside a planned step can crash the game test, whose list of steps then grows while it is read.
     */
    static void feed(GameTestHelper helper, IEnergyStorage storage, int amount, int interval, int times) {
        storage.receiveEnergy(amount, false);
        if (times > 1) {
            helper.runAfterDelay(interval, () -> feed(helper, storage, amount, interval, times - 1));
        }
    }

    static void charge(MBDMultiblockMachine machine) {
        traits(machine, ForgeEnergyCapabilityTrait.class).forEach(trait -> {
            while (trait.storage.receiveEnergy(Integer.MAX_VALUE, false) > 0) {
                // the storage takes a limited amount at a time
            }
        });
    }

    static Map<String, Integer> contents(MBDMultiblockMachine machine) {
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

    static <T> Stream<T> traits(MBDMultiblockMachine machine, Class<T> type) {
        return machine.getAdditionalTraits().stream().filter(type::isInstance).map(type::cast);
    }
}
