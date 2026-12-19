package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;

import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import dev.fabmods.core.projector.MachineBuilder;
import dev.fabmods.core.projector.ProjectorShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ProjectorGameTests {
    @GameTest(template = "gametest_empty")
    public static void projectorItemIsRegistered(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(FabCore.id("machine_projector")),
                "The item fabcore:machine_projector is missing");
        helper.succeed();
    }

    /** Every shipped multiblock that has a shape gets a controller, a size and layers counted from 0. */
    @GameTest(template = "gametest_empty")
    public static void shapesHaveControllerAndLayers(GameTestHelper helper) {
        List<ProjectorShape> shapes = ProjectorShape.all();
        helper.assertTrue(!shapes.isEmpty(), "The projector found no Fab Core multiblock");
        for (ProjectorShape shape : shapes) {
            helper.assertTrue(shape.height() > 0 && shape.width() > 0 && shape.depth() > 0, shape.id() + " has no size");
            helper.assertTrue(shape.controller().state().getBlock() == shape.definition().block(),
                    shape.id() + ": the controller cell is not the machine's block");
            helper.assertTrue(shape.layers(0, shape.height() - 1).size() == shape.cells().size(),
                    shape.id() + ": the layers do not hold every block");
            helper.assertTrue(shape.cells().stream().allMatch(cell -> cell.y() >= 0 && cell.y() < shape.height()),
                    shape.id() + ": a block is outside the layers");
            int total = shape.materials(0, shape.height() - 1).values().stream().mapToInt(Integer::intValue).sum();
            helper.assertTrue(total == shape.cells().size(), shape.id() + ": the material list does not add up");
        }
        helper.succeed();
    }

    /** Creative Build puts every block of a machine into the world, with the controller facing the wanted way, and the machine forms. */
    @GameTest(template = "gametest_empty", timeoutTicks = 100)
    public static void creativeBuildPlacesAndFormsTheMachine(GameTestHelper helper) {
        ProjectorShape shape = ProjectorShape.all().stream().filter(s -> s.id().getPath().equals("jaw_crusher")).findFirst().orElse(null);
        if (shape == null) {
            helper.succeed();
            return;
        }
        Direction[] facings = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        BlockPos[] controllers = new BlockPos[facings.length];
        for (int i = 0; i < facings.length; i++) {
            // One machine per direction, side by side, so that no machine disturbs another.
            controllers[i] = helper.absolutePos(new BlockPos(4 + i * 10, 2, 4));
            MachineBuilder.build(helper.getLevel(), shape, controllers[i], facings[i], null);
            var state = helper.getLevel().getBlockState(controllers[i]);
            helper.assertTrue(state.getBlock() == shape.definition().block(), "The controller was not placed");
            var property = shape.definition().blockProperties().rotationState().property.orElseThrow();
            helper.assertTrue(state.getValue(property) == facings[i],
                    "The controller does not face " + facings[i] + " but " + state.getValue(property));
        }
        helper.runAfterDelay(60, () -> {
            for (int i = 0; i < facings.length; i++) {
                var be = helper.getLevel().getBlockEntity(controllers[i]);
                if (be instanceof com.lowdragmc.mbd2.api.blockentity.IMachineBlockEntity holder
                        && holder.getMetaMachine() instanceof MBDMultiblockMachine machine) {
                    var state = machine.getMultiblockState();
                    helper.assertTrue(machine.isFormed(), "The machine facing " + facings[i]
                            + " did not form after Creative Build: " + (state.error == null ? null : state.error.getErrorInfo()));
                } else {
                    helper.fail("No machine at the controller: " + be);
                }
            }
            helper.succeed();
        });
    }

    /** What lies in a formed controller's output slots moves into its output hatch (end to end, with a real machine). */
    @GameTest(template = "gametest_empty", timeoutTicks = 200)
    public static void controllerOutputsMoveIntoHatchLater(GameTestHelper helper) {
        ProjectorShape shape = ProjectorShape.all().stream().filter(s -> s.id().getPath().equals("jaw_crusher")).findFirst().orElse(null);
        if (shape == null) {
            helper.succeed();
            return;
        }
        BlockPos controller = helper.absolutePos(new BlockPos(4, 2, 4));
        MachineBuilder.build(helper.getLevel(), shape, controller, Direction.NORTH, null);
        var hatchBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(dev.fabmods.core.FabCore.id("item_output_hatch"));
        BlockPos hatchPos = controller.offset(1, 0, 1);
        helper.getLevel().setBlockAndUpdate(hatchPos, hatchBlock.defaultBlockState());
        helper.runAfterDelay(40, () -> {
            var holder = (com.lowdragmc.mbd2.api.blockentity.IMachineBlockEntity) helper.getLevel().getBlockEntity(controller);
            var machine = (MBDMultiblockMachine) holder.getMetaMachine();
            helper.assertTrue(machine.isFormed(), "Not formed with the hatch: "
                    + (machine.getMultiblockState().error == null ? null : machine.getMultiblockState().error.getErrorInfo()));
            helper.assertTrue(machine.getParts().stream().anyMatch(p -> p.getPos().equals(hatchPos)), "The hatch is no part");
            var slots = machine.getAdditionalTraits().stream()
                    .filter(t -> t instanceof com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait it && dev.fabmods.core.multiblock.Hatches.isOutput(it))
                    .map(t -> (com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait) t).toList();
            helper.assertTrue(!slots.isEmpty(), "The controller has no output slots");
            slots.get(0).storage.insertItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 5), false);
            helper.runAfterDelay(50, () -> {
                int inHatch = 0;
                for (var part : machine.getParts()) {
                    if (part.getPos().equals(hatchPos)) {
                        for (var t : ((com.lowdragmc.mbd2.common.machine.MBDMachine) part).getAdditionalTraits()) {
                            if (t instanceof com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait it) {
                                for (int i = 0; i < it.storage.getSlots(); i++) inHatch += it.storage.getStackInSlot(i).getCount();
                            }
                        }
                    }
                }
                helper.assertTrue(inHatch == 5, "Expected 5 iron ingots in the hatch, found " + inHatch);
                helper.succeed();
            });
        });
    }
}
