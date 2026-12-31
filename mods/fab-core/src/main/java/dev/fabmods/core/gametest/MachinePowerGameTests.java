package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.MachineSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The machines' use of power, which grows with the stages. The definitions are in the playground instance, so the tests
 * pass unchecked where the development run has no copy in {@code ldlib2/assets/mbd2}.
 */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MachinePowerGameTests {
    /** Every machine stores at least a second of its hungriest recipe, and a lack of power costs it no progress. */
    @GameTest(template = "gametest_empty")
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void storagesCarryTheRecipes(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        List<String> wrong = new ArrayList<>();
        for (var definition : MBDRegistries.MACHINE_DEFINITIONS) {
            if (!(definition instanceof MultiblockMachineDefinition) || !definition.id().getNamespace().equals(FabCore.MOD_ID)) {
                continue;
            }
            helper.setBlock(rel, BuiltInRegistries.BLOCK.get(definition.id()));
            if (!(IMachine.ofMachine(helper.getLevel(), helper.absolutePos(rel)).orElse(null) instanceof MBDMultiblockMachine machine)) {
                continue;
            }
            int peak = 0;
            for (Object o : helper.getLevel().getRecipeManager().getAllRecipesFor((RecipeType) machine.getRecipeType())) {
                if (((RecipeHolder<?>) o).value() instanceof MBDRecipe recipe) {
                    for (var content : recipe.inputs.getOrDefault(ForgeEnergyRecipeCapability.CAP, List.of())) {
                        peak = Math.max(peak, ForgeEnergyRecipeCapability.CAP.of(content.content));
                    }
                }
            }
            if (peak == 0) {
                continue;
            }
            var storage = machine.getAdditionalTraits().stream().filter(ForgeEnergyCapabilityTrait.class::isInstance)
                    .map(ForgeEnergyCapabilityTrait.class::cast)
                    .filter(t -> t.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.IN)).findFirst();
            int capacity = storage.map(t -> t.storage.getMaxEnergyStored()).orElse(0);
            if (capacity < peak * 20) {
                wrong.add(definition.id().getPath() + " stores " + capacity + " FE for " + peak + " FE/t");
            }
            if (definition.recipeLogicSettings().recipeDampingValue() != 0) {
                wrong.add(definition.id().getPath() + " loses progress without power");
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join(", ", wrong));
        helper.succeed();
    }

    /** With a third of its power a machine takes about three times as long, but it finishes. */
    @GameTest(template = "gametest_empty", batch = "machine_power_low", timeoutTicks = 500)
    public static void tooLittlePowerOnlySlowsAMachine(GameTestHelper helper) {
        ResourceLocation mill = FabCore.id("rolling_mill");
        if (!BuiltInRegistries.BLOCK.containsKey(mill)) {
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
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(mill).defaultBlockState());
        helper.runAfterDelay(40, () -> {
            MBDMultiblockMachine machine = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
            helper.assertTrue(machine.isFormed(), "The Rolling Mill does not form");
            var energy = machine.getAdditionalTraits().stream().filter(ForgeEnergyCapabilityTrait.class::isInstance)
                    .map(ForgeEnergyCapabilityTrait.class::cast).findFirst().orElseThrow().storage;
            var items = machine.getAdditionalTraits().stream().filter(ItemSlotCapabilityTrait.class::isInstance)
                    .map(ItemSlotCapabilityTrait.class::cast).toList();
            items.getFirst().storage.setStackInSlot(0,
                    new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("ftbmaterials:steel_ingot"))));
            var plate = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ftbmaterials:steel_plate"));
            // 80 ticks at 1,024 FE/t with full power
            MachineBatch.feed(helper, energy, 1024, 3, 100);
            java.util.function.BooleanSupplier done = () -> items.stream().anyMatch(trait -> {
                for (int slot = 0; slot < trait.storage.getSlots(); slot++) {
                    if (trait.storage.getStackInSlot(slot).is(plate)) {
                        return true;
                    }
                }
                return false;
            });
            helper.runAfterDelay(150, () -> helper.assertFalse(done.getAsBoolean(), "The plate was done with too little power"));
            helper.runAfterDelay(300, () -> {
                helper.assertTrue(done.getAsBoolean(), "The Rolling Mill does not finish with too little power");
                helper.succeed();
            });
        });
    }

    /** MBD2 resets a machine whose structure breaks and forms again; one that is switched off must stay off. */
    @GameTest(template = "gametest_empty", batch = "machine_power_off", timeoutTicks = 200)
    public static void switchedOffStaysOffWhenFormedAgain(GameTestHelper helper) {
        ResourceLocation mill = FabCore.id("rolling_mill");
        if (!BuiltInRegistries.BLOCK.containsKey(mill)) {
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
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(mill).defaultBlockState());
        helper.runAfterDelay(40, () -> {
            MBDMultiblockMachine machine = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
            helper.assertTrue(machine.isFormed(), "The Rolling Mill does not form");
            MachineSettings.setOff(machine, true);
            helper.assertTrue(machine.getRecipeLogic().isSuspend(), "The Rolling Mill is not stopped");
            helper.getLevel().setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            helper.runAfterDelay(40, () -> {
                helper.assertFalse(machine.isFormed(), "The Rolling Mill is formed with a hole");
                helper.getLevel().setBlockAndUpdate(pos.above(), casing);
            });
            helper.runAfterDelay(90, () -> {
                helper.assertTrue(machine.isFormed(), "The Rolling Mill does not form again");
                helper.assertTrue(machine.getRecipeLogic().isSuspend(), "The Rolling Mill runs, though it is switched off");
                helper.succeed();
            });
        });
    }
}
