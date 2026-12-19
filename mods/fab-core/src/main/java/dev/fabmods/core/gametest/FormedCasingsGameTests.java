package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.multiblock.ConnectedCasingBlock;
import dev.fabmods.core.multiblock.FormedCasings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class FormedCasingsGameTests {
    /** A wall of steel casing from x0 to x1 (inclusive), 2 high, in relative coordinates; returns absolute positions. */
    private static List<BlockPos> wall(GameTestHelper helper, int x0, int x1) {
        List<BlockPos> positions = new ArrayList<>();
        for (int x = x0; x <= x1; x++) {
            for (int y = 1; y <= 2; y++) {
                BlockPos rel = new BlockPos(x, y, 1);
                helper.setBlock(rel, ModContent.STEEL_CASING.get());
                positions.add(helper.absolutePos(rel));
            }
        }
        return positions;
    }

    private static boolean formed(GameTestHelper helper, int x, int y) {
        return helper.getBlockState(new BlockPos(x, y, 1)).getValue(ConnectedCasingBlock.FORMED);
    }

    @GameTest(template = "gametest_empty")
    public static void casingsAreFormedWhileTheStructureIs(GameTestHelper helper) {
        List<BlockPos> structure = wall(helper, 0, 2);
        helper.setBlock(new BlockPos(3, 1, 1), Blocks.IRON_BLOCK);
        structure.add(helper.absolutePos(new BlockPos(3, 1, 1)));
        BlockPos controller = helper.absolutePos(new BlockPos(1, 0, 1));
        helper.assertFalse(formed(helper, 1, 1), "A placed casing should not be formed");

        FormedCasings.formed(helper.getLevel(), controller, structure);
        helper.assertTrue(formed(helper, 0, 1) && formed(helper, 2, 2), "The casings of a formed structure should be formed");
        helper.assertBlockPresent(Blocks.IRON_BLOCK, new BlockPos(3, 1, 1));

        FormedCasings.invalid(helper.getLevel(), controller, List.of());
        helper.assertFalse(formed(helper, 0, 1) || formed(helper, 2, 2), "The casings should be unformed when the structure breaks");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void sharedCasingsStayFormedUntilBothStructuresBreak(GameTestHelper helper) {
        List<BlockPos> left = wall(helper, 0, 2);
        List<BlockPos> right = wall(helper, 2, 4);  // shares the column x = 2
        BlockPos leftController = helper.absolutePos(new BlockPos(1, 0, 1));
        BlockPos rightController = helper.absolutePos(new BlockPos(3, 0, 1));
        FormedCasings.formed(helper.getLevel(), leftController, left);
        FormedCasings.formed(helper.getLevel(), rightController, right);

        FormedCasings.invalid(helper.getLevel(), leftController, List.of());
        helper.assertFalse(formed(helper, 0, 1), "The left structure's own casings should be unformed");
        helper.assertTrue(formed(helper, 2, 1), "The shared casings should stay formed for the right structure");
        helper.assertTrue(formed(helper, 4, 2), "The right structure's casings should stay formed");

        FormedCasings.invalid(helper.getLevel(), rightController, List.of());
        helper.assertFalse(formed(helper, 2, 1) || formed(helper, 4, 2), "All casings should be unformed");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void aStructureThatShrinksUnformsTheRest(GameTestHelper helper) {
        List<BlockPos> wide = wall(helper, 0, 4);
        BlockPos controller = helper.absolutePos(new BlockPos(1, 0, 1));
        FormedCasings.formed(helper.getLevel(), controller, wide);
        FormedCasings.formed(helper.getLevel(), controller, wide.subList(0, 6));  // x 0..2
        helper.assertTrue(formed(helper, 2, 2), "The casings still in the structure should stay formed");
        helper.assertFalse(formed(helper, 3, 1) || formed(helper, 4, 2), "The casings no longer in it should be unformed");
        FormedCasings.invalid(helper.getLevel(), controller, List.of());
        helper.succeed();
    }

    /** A structure formed before the server started is not recorded: its connected formed casings are cleared. */
    @GameTest(template = "gametest_empty")
    public static void anUnrecordedStructureIsClearedFromWhatIsKnown(GameTestHelper helper) {
        List<BlockPos> structure = wall(helper, 0, 2);
        for (BlockPos p : structure) {
            helper.getLevel().setBlockAndUpdate(p, ModContent.STEEL_CASING.get().defaultBlockState()
                    .setValue(ConnectedCasingBlock.FORMED, true));
        }
        BlockPos controller = helper.absolutePos(new BlockPos(1, 0, 1));
        FormedCasings.invalid(helper.getLevel(), controller, List.of(structure.get(0)));
        helper.assertFalse(formed(helper, 0, 1) || formed(helper, 2, 2), "The connected formed casings should be cleared");
        helper.succeed();
    }
}
