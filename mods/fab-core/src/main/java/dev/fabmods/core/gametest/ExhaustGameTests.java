package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.multiblock.Exhaust;
import dev.fabmods.core.multiblock.ExhaustPortBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class ExhaustGameTests {
    @GameTest(template = "gametest_empty")
    public static void boilerFumesAreConfigured(GameTestHelper helper) {
        Exhaust.Settings s = Exhaust.get(FabCore.id("boiler"));
        helper.assertTrue(s != null, "data/fabcore/exhaust/boiler.json should be loaded");
        helper.assertTrue(s.radius() == 5.0 && s.interval() == 20 && s.smoke() == 1.0, "The Boiler's fumes should reach 5 blocks, checked every second");
        helper.assertTrue(s.effects().stream().map(Exhaust.Effect::effect).toList()
                        .equals(List.of(MobEffects.CONFUSION, MobEffects.WEAKNESS)),
                "The Boiler's fumes should give Nausea and Weakness");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void everyBurningMachineOfStageFourOnHasFumes(GameTestHelper helper) {
        for (String machine : List.of("boiler", "sinter_plant", "coking_oven", "blast_furnace", "bessemer_converter", "arc_furnace",
                "peirce_smith_converter")) {
            Exhaust.Settings s = Exhaust.get(FabCore.id(machine));
            helper.assertTrue(s != null && !s.effects().isEmpty() && s.smoke() > 0,
                    "data/fabcore/exhaust/" + machine + ".json should give smoke and effects");
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void theExhaustPortIsABlockOfItsOwn(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModContent.EXHAUST_PORT.get());
        helper.assertTrue(helper.getBlockState(pos).getBlock() instanceof ExhaustPortBlock, "The port should be placed");
        helper.assertTrue(new ItemStack(ModContent.EXHAUST_PORT_ITEM.get()).is(ModContent.EXHAUST_PORT_ITEM.get()),
                "The port should have an item");
        // With Mekanism Diesel Generators the port is its subclass that MDG's pipes join; without, the plain block.
        boolean mdg = ModList.get().isLoaded("mekanismdieselgenerators");
        helper.assertTrue(mdg == (ModContent.EXHAUST_PORT.get().getClass() != ExhaustPortBlock.class),
                "The port's class should match whether MDG is installed");
        helper.assertTrue(mdg == (Exhaust.tracer() != null), "Exhaust systems should be traced only with MDG");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void aMachineMakesFumesOnlyShortlyAfterItWorked(GameTestHelper helper) {
        int grace = Exhaust.GRACE_TICKS;
        helper.assertFalse(Exhaust.worked(null, 100, grace), "A machine that never worked should make no fumes");
        helper.assertTrue(Exhaust.worked(100L, 100, grace), "A machine working now should make fumes");
        helper.assertTrue(Exhaust.worked(100L - grace, 100, grace), "A machine between two recipes should still make fumes");
        helper.assertFalse(Exhaust.worked(99L - grace, 100, grace), "A machine idle for longer should make none");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void escapingFumesGiveTheirEffectsWithinTheRadius(GameTestHelper helper) {
        Exhaust.Settings s = new Exhaust.Settings(FabCore.id("test"), 3.0, 20, 1.0,
                List.of(new Exhaust.Effect(MobEffects.CONFUSION, 120, 0), new Exhaust.Effect(MobEffects.WEAKNESS, 120, 1)));
        Pig near = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 1));
        Pig far = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 1));
        far.teleportTo(far.getX() + 10, far.getY(), far.getZ());
        Exhaust.harm(helper.getLevel(), helper.absolutePos(new BlockPos(1, 3, 1)), s);
        helper.assertTrue(near.hasEffect(MobEffects.CONFUSION), "A pig next to the fumes should get Nausea");
        helper.assertTrue(near.getEffect(MobEffects.WEAKNESS) != null && near.getEffect(MobEffects.WEAKNESS).getAmplifier() == 1,
                "A pig next to the fumes should get Weakness II");
        helper.assertFalse(far.hasEffect(MobEffects.CONFUSION), "A pig 10 blocks away should get nothing");
        helper.succeed();
    }

    /**
     * The port with Mekanism Diesel Generators' exhaust system (only when MDG is installed; the development runs leave it
     * out, because it needs Create, Create Deco and Copycats+). Checks MDG's {@code ExhaustNetwork}, which is not API.
     */
    @GameTest(template = "gametest_empty")
    public static void mdgPipesAndStacksTakeTheFumes(GameTestHelper helper) {
        Exhaust.Tracer tracer = Exhaust.tracer();
        if (tracer == null) {
            helper.succeed(); // without MDG there is nothing to trace
            return;
        }
        ServerLevel level = helper.getLevel();
        BlockPos port = new BlockPos(1, 2, 1);
        helper.setBlock(port, ModContent.EXHAUST_PORT.get());
        BlockPos abs = helper.absolutePos(port);

        Exhaust.Result open = tracer.trace(level, abs);
        helper.assertTrue(open.polluting() && open.sources().equals(List.of(abs.above())),
                "Without a stack the fumes should escape above the port");

        place(helper, port.above(), "exhaust_pipe");
        place(helper, port.above(2), "exhaust_stack");
        Exhaust.Result piped = tracer.trace(level, abs);
        helper.assertFalse(piped.polluting(), "A pipe from the port to a stack in the open air should take the fumes: " + piped);
        helper.assertTrue(piped.stacks().equals(List.of(abs.above(2))), "The fumes should reach the stack");

        tracer.smoke(level, piped.stacks(), 1.0);
        BlockState stack = level.getBlockState(abs.above(2));
        helper.assertTrue(stack.getValues().entrySet().stream().anyMatch(e -> e.getKey().getName().equals("smoke")
                && !e.getValue().equals(0)), "The stack should smoke while the machine works");

        helper.setBlock(port.above(3), Blocks.STONE);
        Exhaust.Result roofed = tracer.trace(level, abs);
        helper.assertTrue(roofed.polluting() && roofed.sources().equals(List.of(abs.above(2))),
                "A stack under a roof should let the fumes escape at the stack");
        helper.succeed();
    }

    private static void place(GameTestHelper helper, BlockPos pos, String mdgBlock) {
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("mekanismdieselgenerators", mdgBlock));
        BlockPos abs = helper.absolutePos(pos);
        // as a player would place it, so that it joins its neighbours
        BlockState state = block.defaultBlockState();
        helper.getLevel().setBlockAndUpdate(abs, state);
        for (var d : net.minecraft.core.Direction.values()) {
            BlockPos n = abs.relative(d);
            state = state.updateShape(d, helper.getLevel().getBlockState(n), helper.getLevel(), abs, n);
        }
        helper.getLevel().setBlockAndUpdate(abs, state);
    }
}
