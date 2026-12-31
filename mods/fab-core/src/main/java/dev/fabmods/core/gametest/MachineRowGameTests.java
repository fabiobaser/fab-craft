package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.projector.MachineRow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** {@code /fabcore machines <stage>}. The rows stand high above the other tests, because they are much wider than a test. */
@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MachineRowGameTests {
    private static final int STAGES = 7;

    /** Every multiblock of Fab Core is in the tag of exactly one stage, so that a new machine is not forgotten. */
    @GameTest(template = "gametest_empty")
    public static void everyMachineHasOneStage(GameTestHelper helper) {
        List<Block> all = new ArrayList<>();
        for (int stage = 1; stage <= STAGES; stage++) {
            helper.assertTrue(!MachineRow.machines(stage).isEmpty(), "Stage " + stage + " has no machine");
            all.addAll(MachineRow.machines(stage));
        }
        for (var definition : MBDRegistries.MACHINE_DEFINITIONS) {
            if (definition instanceof MultiblockMachineDefinition multiblock && multiblock.id().getNamespace().equals(FabCore.MOD_ID)) {
                long count = all.stream().filter(block -> block == multiblock.block()).count();
                helper.assertTrue(count == 1, multiblock.id() + " is in " + count + " of the tags fabcore:machines/stage_<n>");
            }
        }
        helper.succeed();
    }

    /** The command builds every machine of every stage, apart from each other and on one level, and all of them form. */
    @GameTest(template = "gametest_empty", timeoutTicks = 1200, batch = "machineRow")
    public static void allMachinesOfAStageForm(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = helper.absolutePos(BlockPos.ZERO).atY(150);
        List<BlockPos> controllers = new ArrayList<>();
        List<BoundingBox> boxes = new ArrayList<>();
        Direction[] views = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
        for (int stage = 1; stage <= STAGES; stage++) {
            // each row on ground of its own, looking another way
            BlockPos viewer = start.offset(1000 * stage, 0, 0);
            Direction view = views[stage % views.length];
            MachineRow row = MachineRow.of(MachineRow.machines(stage), viewer, view);
            helper.assertTrue(row.skipped().isEmpty(), "Stage " + stage + " leaves out " + row.skipped());
            for (MachineRow.Entry entry : row.entries()) {
                BoundingBox box = entry.box();
                helper.assertTrue(box.minY() == viewer.getY(), entry.block() + " is not on the level of the viewer");
                for (MachineRow.Entry other : row.entries()) {
                    helper.assertTrue(other == entry || !box.inflatedBy(1).intersects(other.box()),
                            entry.block() + " touches " + other.block());
                }
                boxes.add(box);
                if (entry.shape() != null) {
                    controllers.add(entry.pos());
                }
            }
            for (MachineRow.Entry entry : row.entries()) {
                force(level, entry.box(), true);
            }
            int built = run(level, viewer, view, stage);
            helper.assertTrue(built == MachineRow.machines(stage).size(), "Stage " + stage + ": the command built " + built);
            helper.assertTrue(run(level, viewer, view, stage) == 0, "Stage " + stage + " was built over the machines that stand there");
        }
        helper.succeedWhen(() -> {
            List<String> missing = controllers.stream()
                    .filter(pos -> !(IMachine.ofMachine(level, pos).orElse(null) instanceof MBDMultiblockMachine machine && machine.isFormed()))
                    .map(pos -> BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath()).toList();
            helper.assertTrue(missing.isEmpty(), "Not formed: " + missing);
            for (BoundingBox box : boxes) {
                BlockPos.betweenClosedStream(box).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
                force(level, box, false);
            }
        });
    }

    /** A block in the way stops the command before it builds anything. */
    @GameTest(template = "gametest_empty", batch = "machineRow")
    public static void nothingIsBuiltWhereABlockStands(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos viewer = helper.absolutePos(BlockPos.ZERO).atY(150).offset(0, 0, 1000);
        MachineRow row = MachineRow.of(MachineRow.machines(1), viewer, Direction.SOUTH);
        BlockPos last = row.entries().getLast().pos();
        level.setBlockAndUpdate(last, Blocks.STONE.defaultBlockState());
        helper.assertTrue(run(level, viewer, Direction.SOUTH, 1) == 0, "The command built over a stone");
        helper.assertTrue(level.getBlockState(last).is(Blocks.STONE), "The stone is gone");
        helper.assertTrue(level.getBlockState(row.entries().getFirst().pos()).isAir(), "The first machine was built");
        level.setBlockAndUpdate(last, Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    /** Runs the command as the server and returns its result, 0 if it failed. */
    private static int run(ServerLevel level, BlockPos viewer, Direction view, int stage) {
        int[] result = new int[1];
        CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level)
                .withPosition(Vec3.atBottomCenterOf(viewer)).withRotation(new Vec2(0, view.toYRot()))
                .withCallback((success, value) -> result[0] = value);
        level.getServer().getCommands().performPrefixedCommand(source, "fabcore machines " + stage);
        return result[0];
    }

    private static void force(ServerLevel level, BoundingBox box, boolean on) {
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                level.setChunkForced(x, z, on);
            }
        }
    }
}
