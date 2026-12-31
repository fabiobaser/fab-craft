package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.elements.FluidSlot;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.fluid.FluidLadleItem;
import dev.fabmods.core.fluid.ModFluids;
import dev.fabmods.core.multiblock.LadleTanks;
import dev.fabmods.core.multiblock.MachineScreens;
import java.util.Arrays;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class FluidLadleGameTests {
    private static ItemStack ladle(Fluid fluid, int amount) {
        ItemStack ladle = new ItemStack(ModContent.FLUID_LADLE.get());
        if (amount > 0) {
            FluidTank tank = new FluidTank(amount);
            tank.setFluid(new FluidStack(fluid, amount));
            FluidLadleItem.take(ladle, tank);
        }
        return ladle;
    }

    private static void holds(GameTestHelper helper, ItemStack ladle, Fluid fluid, int amount) {
        FluidStack held = FluidLadleItem.fluid(ladle);
        helper.assertTrue(held.getAmount() == amount && (amount == 0 || held.is(fluid)), "Holds " + held + ", not " + amount + " of " + fluid);
    }

    @GameTest(template = "gametest_empty")
    public static void carriesAnyAmountOfOneLiquid(GameTestHelper helper) {
        helper.assertTrue(FluidLadleItem.capacity(ladle(Fluids.WATER, 0)) == 4000, "The data map is not read");
        ItemStack ladle = ladle(Fluids.WATER, 144);
        holds(helper, ladle, Fluids.WATER, 144);
        FluidTank copper = new FluidTank(8000);
        copper.setFluid(new FluidStack(ModFluids.MOLTEN_COPPER.source().get(), 8000));
        helper.assertTrue(FluidLadleItem.take(ladle, copper).isEmpty(), "Mixed copper into water");
        ItemStack full = new ItemStack(ModContent.FLUID_LADLE.get());
        FluidLadleItem.take(full, copper);
        holds(helper, full, ModFluids.MOLTEN_COPPER.source().get(), 4000);
        holds(helper, ladle(ModFluids.COMPRESSED_AIR.source().get(), 500), Fluids.EMPTY, 0);
        helper.succeed();
    }

    /** Four fire bricks, two plates and a rod make it; alone in the grid it comes out empty. */
    @GameTest(template = "gametest_empty")
    public static void isCraftedAndEmptied(GameTestHelper helper) {
        Item brick = ModContent.FIRE_BRICK.get();
        Item plate = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("ftbmaterials:copper_plate"));
        Item rod = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("ftbmaterials:copper_rod"));
        ItemStack made = craft(helper, CraftingInput.of(3, 3, java.util.stream.Stream.of(brick, plate, brick, brick, plate, brick, null, rod, null)
                .map(i -> i == null ? ItemStack.EMPTY : new ItemStack(i)).toList()));
        helper.assertTrue(made.is(ModContent.FLUID_LADLE.get()), "Made " + made);
        ItemStack emptied = craft(helper, CraftingInput.of(1, 1, List.of(ladle(Fluids.WATER, 40))));
        helper.assertTrue(emptied.is(ModContent.FLUID_LADLE.get()), "Emptied into " + emptied);
        holds(helper, emptied, Fluids.EMPTY, 0);
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, CraftingInput input) {
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(r -> r.value().assemble(input, helper.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** In the screen a half full ladle pours with the right button; the left one takes up. */
    @GameTest(template = "gametest_empty")
    public static void theMouseButtonChoosesTheDirection(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(FabCore.id("washing_trommel")).defaultBlockState());
        MBDMultiblockMachine machine = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
        UI ui = MachineScreens.create(machine, List.of());
        FluidTankCapabilityTrait tanks = MachineBatch.traits(machine, FluidTankCapabilityTrait.class).findFirst().orElseThrow();
        FluidSlot slot = (FluidSlot) ui.selectId(tanks.getDefinition().uiId() + "_0").findFirst().orElseThrow();
        tanks.storages[0].setFluid(new FluidStack(Fluids.WATER, 1000));
        ItemStack ladle = ladle(Fluids.WATER, 500);
        LadleTanks.click(ladle, slot, tanks, 0, true);
        holds(helper, ladle, Fluids.WATER, 0);
        helper.assertTrue(tanks.storages[0].getFluidAmount() == 1500, "The tank has " + tanks.storages[0].getFluidAmount());
        LadleTanks.click(ladle, slot, tanks, 0, false);
        holds(helper, ladle, Fluids.WATER, 1500);
        helper.assertTrue(LadleTanks.click(new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET), slot, tanks, 0, true).isEmpty(),
                "The click is only for the ladle");
        helper.succeed();
    }

    /** Sneak + right-click on any block: takes copper out of a formed Smelting Pit, and pours both metals into a Crucible Furnace. */
    @GameTest(template = "gametest_empty", timeoutTicks = 200)
    public static void carriesMetalBetweenMachines(GameTestHelper helper) {
        Fluid copper = ModFluids.MOLTEN_COPPER.source().get();
        Fluid tin = ModFluids.MOLTEN_TIN.source().get();
        BlockPos pit = helper.absolutePos(new BlockPos(2, 1, 0));
        for (BlockPos p : BlockPos.betweenClosed(pit.offset(-1, 0, 0), pit.offset(1, 1, 2))) {
            helper.getLevel().setBlockAndUpdate(p, ModContent.FIRE_BRICKS.get().defaultBlockState());
        }
        helper.getLevel().setBlockAndUpdate(pit, BuiltInRegistries.BLOCK.get(FabCore.id("smelting_pit")).defaultBlockState());
        BlockPos furnace = helper.absolutePos(new BlockPos(2, 4, 0));
        helper.getLevel().setBlockAndUpdate(furnace, BuiltInRegistries.BLOCK.get(FabCore.id("crucible_furnace")).defaultBlockState());
        helper.runAfterDelay(60, () -> {
            MBDMultiblockMachine from = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), pit).orElseThrow();
            helper.assertTrue(from.isFormed(), "The Smelting Pit does not form");
            var output = MachineBatch.traits(from, FluidTankCapabilityTrait.class)
                    .filter(t -> t.getDefinition().getRecipeHandlerIO() == com.lowdragmc.mbd2.api.capability.recipe.IO.OUT).findFirst().orElseThrow().storages[0];
            output.setFluid(new FluidStack(copper, 1008));
            ServerPlayer player = TestPlayers.create(helper.getLevel(), pit);
            player.setShiftKeyDown(true);
            ItemStack ladle = ladle(copper, 0);
            use(player, ladle, pit.offset(1, 1, 2)); // a plain Fire Bricks block of the formed pit
            holds(helper, ladle, copper, 1008);
            helper.assertTrue(output.isEmpty(), "The pit still has " + output.getFluid());

            MBDMultiblockMachine to = (MBDMultiblockMachine) IMachine.ofMachine(helper.getLevel(), furnace).orElseThrow();
            use(player, ladle, furnace);
            holds(helper, ladle, copper, 0);
            use(player, ladle(copper, 100), furnace);
            use(player, ladle(tin, 336), furnace);
            var held = MachineBatch.traits(to, FluidTankCapabilityTrait.class).flatMap(t -> Arrays.stream(t.storages))
                    .map(s -> s.getFluid()).filter(f -> !f.isEmpty()).toList();
            helper.assertTrue(held.size() == 2 && held.stream().anyMatch(f -> f.is(copper) && f.getAmount() == 1108)
                    && held.stream().anyMatch(f -> f.is(tin) && f.getAmount() == 336), "The furnace holds " + held);
            helper.succeed();
        });
    }

    private static void use(ServerPlayer player, ItemStack ladle, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ladle);
        ladle.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.NORTH, pos, false)));
    }

    @GameTest(template = "gametest_empty")
    public static void takesUpASource(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            helper.getLevel().setBlockAndUpdate(pos.relative(side), Blocks.STONE.defaultBlockState());
        }
        helper.getLevel().setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        ServerPlayer player = TestPlayers.create(helper.getLevel(), pos);
        // the eyes right above the water: one block higher is the barrier that closes the test's room
        player.setPos(pos.getX() + 0.5, pos.getY() + 0.95 - player.getEyeHeight(), pos.getZ() + 0.5);
        player.setXRot(90);
        player.setItemInHand(InteractionHand.MAIN_HAND, ladle(Fluids.WATER, 300));
        ItemStack ladle = player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getObject();
        holds(helper, ladle, Fluids.WATER, 1300);
        helper.assertTrue(helper.getLevel().getFluidState(pos).isEmpty(), "The source is still there");
        helper.succeed();
    }

    /** The quests of stage 2: a ladle counts like a bucket, and only with the right metal. */
    @GameTest(template = "gametest_empty")
    public static void moltenMetalInALadleCounts(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), ladle(ModFluids.MOLTEN_COPPER.source().get(), 144));
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), new ItemStack(ModFluids.MOLTEN_TIN.bucket().get()));
        for (String metal : List.of("copper", "tin", "bronze")) {
            var advancement = player.server.getAdvancements().get(FabCore.id("fluid/molten_" + metal));
            helper.assertTrue(advancement != null, "No advancement for " + metal);
            helper.assertTrue(player.getAdvancements().getOrStartProgress(advancement).isDone() != metal.equals("bronze"), "Wrong for " + metal);
        }
        helper.succeed();
    }
}
