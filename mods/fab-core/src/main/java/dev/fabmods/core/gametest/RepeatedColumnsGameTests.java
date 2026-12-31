package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.RepeatedColumns;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class RepeatedColumnsGameTests {
    /** A Stamp Mill-like structure: width (columns + 2) across the front, 5 high, 1 deep. */
    private static List<BlockPos> structure(int width, Direction front) {
        Direction across = front.getClockWise();
        List<BlockPos> positions = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int y = 0; y < 5; y++) {
                positions.add(new BlockPos(100, 64 + y, -20).relative(across, i));
            }
        }
        return positions;
    }

    @GameTest(template = "gametest_empty")
    public static void countsColumnsAcrossTheFront(GameTestHelper helper) {
        for (Direction front : Direction.Plane.HORIZONTAL) {
            for (int columns = 1; columns <= 5; columns++) {
                int counted = RepeatedColumns.countColumns(structure(columns + 2, front), front, 2);
                helper.assertTrue(counted == columns,
                        "Facing " + front + ": expected " + columns + " columns, counted " + counted);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void countsLayersUpwards(GameTestHelper helper) {
        RepeatedColumns.Settings layers = new RepeatedColumns.Settings(FabCore.id("test"), 4, 0f, 1, 0f,
                RepeatedColumns.Axis.HEIGHT, true);
        RepeatedColumns.Settings none = new RepeatedColumns.Settings(FabCore.id("test"), 2, 0f, 8, 0f,
                RepeatedColumns.Axis.NONE, false);
        // 7 wide and 5 high
        helper.assertTrue(RepeatedColumns.count(layers, structure(7, Direction.EAST), Direction.EAST) == 1, "5 high less 4 is 1 layer");
        helper.assertTrue(RepeatedColumns.count(none, structure(7, Direction.EAST), Direction.EAST) == 1, "Nothing repeated counts as 1");
        helper.succeed();
    }

    /** The clients of a server get the settings by a packet, or their Stamp Mill has another screen than the server's. */
    @GameTest(template = "gametest_empty")
    public static void settingsReachTheClientUnchanged(GameTestHelper helper) {
        var sent = new RepeatedColumns.SettingsPayload(List.of(RepeatedColumns.get(FabCore.id("stamp_mill")),
                new RepeatedColumns.Settings(FabCore.id("test"), 4, 1.5f, 3, 0f, RepeatedColumns.Axis.HEIGHT, true)));
        var buffer = io.netty.buffer.Unpooled.buffer();
        RepeatedColumns.SettingsPayload.CODEC.encode(buffer, sent);
        var received = RepeatedColumns.SettingsPayload.CODEC.decode(buffer);
        helper.assertTrue(received.equals(sent) && !buffer.isReadable(), "Sent " + sent + ", received " + received);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void stampMillSettingsAreLoaded(GameTestHelper helper) {
        RepeatedColumns.Settings settings = RepeatedColumns.get(FabCore.id("stamp_mill"));
        helper.assertTrue(settings != null, "data/fabcore/repeated_columns/stamp_mill.json was not loaded");
        helper.assertTrue(settings.fixedColumns() == 2, "The Stamp Mill should have 2 fixed columns");
        helper.assertTrue(settings.stressPerRpmPerColumn() == 4f, "The Stamp Mill should put 4 su per RPM per stamp");
        helper.assertTrue(settings.parallelPerColumn() == 1, "Each stamp of the Stamp Mill should run one recipe");
        helper.assertTrue(settings.strokesPerTurn() == 1f, "Each stamp of the Stamp Mill should strike once per turn");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void parallelRecipesFollowTheColumns(GameTestHelper helper) {
        RepeatedColumns.Settings perColumn = new RepeatedColumns.Settings(FabCore.id("test"), 2, 0f, 1, 0f,
                RepeatedColumns.Axis.WIDTH, false);
        RepeatedColumns.Settings twoPerColumn = new RepeatedColumns.Settings(FabCore.id("test"), 2, 0f, 2, 0f,
                RepeatedColumns.Axis.WIDTH, false);
        RepeatedColumns.Settings off = new RepeatedColumns.Settings(FabCore.id("test"), 2, 0f, 0, 0f,
                RepeatedColumns.Axis.WIDTH, false);
        helper.assertTrue(RepeatedColumns.maxParallel(perColumn, 5) == 5, "5 stamps should run 5 recipes");
        helper.assertTrue(RepeatedColumns.maxParallel(perColumn, 1) == 1, "1 stamp should run 1 recipe");
        helper.assertTrue(RepeatedColumns.maxParallel(twoPerColumn, 3) == 6, "3 columns with 2 each should run 6");
        helper.assertTrue(RepeatedColumns.maxParallel(off, 5) == 0, "parallel_per_column 0 should leave it to MBD2");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void recipesCountStrokes(GameTestHelper helper) {
        RepeatedColumns.Settings once = new RepeatedColumns.Settings(FabCore.id("test"), 2, 0f, 1, 1f,
                RepeatedColumns.Axis.WIDTH, false);
        RepeatedColumns.Settings twice = new RepeatedColumns.Settings(FabCore.id("test"), 2, 0f, 1, 2f,
                RepeatedColumns.Axis.WIDTH, false);
        int eightStrokes = RepeatedColumns.strokeDuration(once, 8);
        // 60 RPM is one turn per second: 8 strokes take 8 s = 160 ticks.
        helper.assertTrue(eightStrokes / RepeatedColumns.progressPerTick(60f) == 160, "8 strokes at 60 RPM should take 160 ticks");
        helper.assertTrue(eightStrokes / RepeatedColumns.progressPerTick(30f) == 320, "8 strokes at 30 RPM should take 320 ticks");
        helper.assertTrue(RepeatedColumns.strokeDuration(twice, 8) * 2 == eightStrokes, "Two strokes per turn should halve the time");
        helper.assertTrue(RepeatedColumns.progressPerTick(0f) == 0, "Without rotation the recipe should not progress");
        helper.succeed();
    }
}
