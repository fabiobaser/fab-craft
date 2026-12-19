package dev.fabmods.core.gametest;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.HatchAutoIO;
import dev.fabmods.core.multiblock.HatchAutoIO.Side;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class HatchAutoIOGameTests {
    @GameTest(template = "gametest_empty")
    public static void sidesAreNamedAsSeenFromTheFront(GameTestHelper helper) {
        // A hatch whose front faces north is seen from the north: the player's left is east.
        helper.assertTrue(Side.FRONT.in(Direction.NORTH) == Direction.NORTH, "front");
        helper.assertTrue(Side.BACK.in(Direction.NORTH) == Direction.SOUTH, "back");
        helper.assertTrue(Side.LEFT.in(Direction.NORTH) == Direction.EAST, "left should be east");
        helper.assertTrue(Side.RIGHT.in(Direction.NORTH) == Direction.WEST, "right should be west");
        helper.assertTrue(Side.TOP.in(Direction.EAST) == Direction.UP && Side.BOTTOM.in(Direction.EAST) == Direction.DOWN, "top, bottom");
        helper.assertTrue(Side.LEFT.in(Direction.EAST) == Direction.SOUTH, "facing east, left should be south");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void outputHatchPushesOnlyOnSidesThatAreOn(GameTestHelper helper) {
        MBDMachine hatch = place(helper, new BlockPos(1, 1, 1), "item_output_hatch");
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.CHEST);
        helper.setBlock(new BlockPos(0, 1, 1), Blocks.CHEST);
        ItemSlotCapabilityTrait items = trait(hatch, ItemSlotCapabilityTrait.class);
        items.storage.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 10));
        HatchAutoIO.set(hatch, Direction.WEST, false);
        helper.assertFalse(HatchAutoIO.isOn(hatch, Direction.WEST), "west should be off");
        helper.assertTrue(HatchAutoIO.isOn(hatch, Direction.EAST), "east should be on by default");
        HatchAutoIO.move(hatch, IO.OUT);
        ChestBlockEntity east = (ChestBlockEntity) helper.getBlockEntity(new BlockPos(2, 1, 1));
        ChestBlockEntity west = (ChestBlockEntity) helper.getBlockEntity(new BlockPos(0, 1, 1));
        helper.assertTrue(east.getItem(0).is(Items.RAW_IRON) && east.getItem(0).getCount() == 10, "the east chest should get the iron");
        helper.assertTrue(west.isEmpty(), "the west side is off");
        helper.assertTrue(items.storage.getStackInSlot(0).isEmpty(), "the hatch should be empty");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void inputHatchNeverGivesToItsNeighbour(GameTestHelper helper) {
        MBDMachine hatch = place(helper, new BlockPos(1, 1, 1), "item_input_hatch");
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.CHEST);
        var slot = trait(hatch, ItemSlotCapabilityTrait.class).storage;
        ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(new BlockPos(2, 1, 1));
        // The hatch has one slot: holding iron, it gives none of it to the empty chest.
        slot.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 10));
        HatchAutoIO.move(hatch, IO.IN);
        helper.assertTrue(chest.isEmpty(), "the input hatch must not give its iron away");
        // Empty, it pulls from the chest.
        slot.setStackInSlot(0, ItemStack.EMPTY);
        chest.setItem(0, new ItemStack(Items.COAL, 5));
        HatchAutoIO.move(hatch, IO.IN);
        helper.assertTrue(chest.getItem(0).isEmpty() && slot.getStackInSlot(0).is(Items.COAL), "the input hatch should pull the coal");
        helper.succeed();
    }

    /** MBD2 looks up the neighbour of an energy trait at the wrong position; Fab Core passes the right one. */
    @GameTest(template = "gametest_empty")
    public static void energyMovesBetweenTouchingHatches(GameTestHelper helper) {
        MBDMachine out = place(helper, new BlockPos(1, 1, 1), "energy_output_hatch");
        MBDMachine in = place(helper, new BlockPos(2, 1, 1), "energy_input_hatch");
        trait(out, ForgeEnergyCapabilityTrait.class).storage.receiveEnergy(5000, false);
        HatchAutoIO.move(out, IO.OUT);
        int moved = trait(in, ForgeEnergyCapabilityTrait.class).storage.getEnergyStored();
        helper.assertTrue(moved > 0, "the input hatch should have received energy, has " + moved);
        helper.succeed();
    }

    /** Steam before steel: a Boiler's crude chemical output hatch next to a machine's crude chemical input hatch. */
    @GameTest(template = "gametest_empty")
    public static void steamMovesBetweenTouchingHatches(GameTestHelper helper) {
        if (net.neoforged.fml.ModList.get().isLoaded("mekanism")) {
            Steam.check(helper);
        }
        helper.succeed();
    }

    /** Mekanism's classes, out of the test class so it loads without Mekanism. */
    private static final class Steam {
        static void check(GameTestHelper helper) {
            MBDMachine out = place(helper, new BlockPos(1, 1, 1), "crude_chemical_output_hatch");
            MBDMachine in = place(helper, new BlockPos(2, 1, 1), "crude_chemical_input_hatch");
            var steam = mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(net.minecraft.resources.ResourceLocation.parse("mekanism:steam"));
            var outTrait = trait(out, com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait.class);
            var inTrait = trait(in, com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait.class);
            outTrait.storages[0].setStack(new mekanism.api.chemical.ChemicalStack(mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(steam), 800));
            HatchAutoIO.move(out, IO.OUT);
            helper.assertTrue(inTrait.storages[0].getStored() == 800, "pushed: the input hatch should hold 800 mB steam, has "
                    + inTrait.storages[0].getStored());
            inTrait.storages[0].setEmpty();
            outTrait.storages[0].setStack(new mekanism.api.chemical.ChemicalStack(mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(steam), 500));
            HatchAutoIO.move(in, IO.IN);
            helper.assertTrue(inTrait.storages[0].getStored() == 500, "pulled: the input hatch should hold 500 mB steam, has "
                    + inTrait.storages[0].getStored());
        }
    }

    static MBDMachine place(GameTestHelper helper, BlockPos rel, String hatch) {
        BlockPos pos = helper.absolutePos(rel);
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(FabCore.id(hatch)).defaultBlockState());
        return (MBDMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
    }

    static <T> T trait(MBDMachine machine, Class<T> type) {
        for (ITrait t : machine.getAdditionalTraits()) {
            if (type.isInstance(t)) {
                return type.cast(t);
            }
        }
        throw new IllegalStateException(machine.getDefinition().id() + " has no " + type.getSimpleName());
    }
}
