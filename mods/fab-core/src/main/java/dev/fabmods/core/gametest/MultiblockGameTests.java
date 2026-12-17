package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.mbd2.api.pattern.MultiblockShapeInfo;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import dev.fabmods.core.FabCore;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MultiblockGameTests {
    @GameTest(template = "gametest_empty")
    public static void vendingMachineIsRegistered(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(FabCore.id("vending_machine")),
                "The block fabcore:vending_machine from the shipped definition is missing");
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(FabCore.id("vending_machine")),
                "The item fabcore:vending_machine from the shipped definition is missing");
        helper.succeed();
    }

    /** The block predicate is a resource in Fab Core's jar; if it does not load, the shape has no iron blocks. */
    @GameTest(template = "gametest_empty")
    public static void vendingMachineShapeUsesShippedPredicate(GameTestHelper helper) {
        var definition = (MultiblockMachineDefinition) MBDRegistries.MACHINE_DEFINITIONS.get(FabCore.id("vending_machine"));
        helper.assertTrue(definition != null, "The definition fabcore:vending_machine is missing");
        MultiblockShapeInfo[] shapes = definition.shapeInfoFactory().apply(definition);
        boolean hasIron = Arrays.stream(shapes)
                .flatMap(shape -> Arrays.stream(shape.getBlocks()))
                .flatMap(Arrays::stream)
                .flatMap(Arrays::stream)
                .filter(Objects::nonNull)
                .map(BlockInfo::getBlockState)
                .anyMatch(state -> state.is(Blocks.IRON_BLOCK));
        helper.assertTrue(hasIron, "The shape of fabcore:vending_machine has no iron block");
        helper.succeed();
    }
}
