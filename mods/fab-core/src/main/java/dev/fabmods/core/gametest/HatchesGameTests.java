package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.multiblock.Hatches;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class HatchesGameTests {
    /** The hatches of the rework: one per type and direction and the two bigger ones, no neutral ones, none per stage. */
    @GameTest(template = "gametest_empty")
    public static void everyHatchIsLoadedOnce(GameTestHelper helper) {
        String[] types = {"item", "fluid", "chemical", "heat", "energy", "crude_fluid", "crude_chemical",
                "advanced_item", "high_current_energy"};
        for (String type : types) {
            for (String direction : new String[] {Hatches.INPUT, Hatches.OUTPUT}) {
                Hatches.Entry entry = Hatches.get(FabCore.id(type + "_" + direction + "_hatch"));
                helper.assertTrue(entry != null && entry.variant().type().equals(type)
                        && entry.variant().direction().orElseThrow().equals(direction), "No " + type + " " + direction + " hatch");
            }
        }
        for (String me : new String[] {"me_interface", "me_pattern_provider", "me_output", "me_stocking_input"}) {
            Hatches.Entry entry = Hatches.get(FabCore.id(me + "_hatch"));
            helper.assertTrue(entry != null && entry.variant().direction().isEmpty(), "The " + me + " hatch should have no direction");
        }
        helper.assertTrue(Hatches.get(FabCore.id("item_input_hatch")).settings().variants().size() == types.length * 2 + 5,
                "expected 9 types x 2 directions + 4 AE2 hatches + the Overclocking Hatch");
        for (String old : new String[] {"steel_hatch", "riveted_iron_item_input_hatch", "aluminium_me_interface_hatch"}) {
            helper.assertTrue(Hatches.get(FabCore.id(old)) == null, old + " should be gone");
        }
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void variantsAreFoundByTypeAndDirection(GameTestHelper helper) {
        Hatches.Settings hatches = Hatches.get(FabCore.id("item_input_hatch")).settings();
        helper.assertTrue(hatches.find("fluid", Hatches.OUTPUT).block().equals(FabCore.id("fluid_output_hatch")),
                "fluid + output should be the fluid output hatch");
        helper.assertTrue(hatches.find("crude_fluid", Hatches.INPUT).block().equals(FabCore.id("crude_fluid_input_hatch")),
                "crude_fluid + input should be the crude fluid input hatch");
        helper.assertTrue(hatches.find("me_pattern_provider", Hatches.OUTPUT).block().equals(FabCore.id("me_pattern_provider_hatch")),
                "An AE2 hatch has no direction, so any direction finds it");
        helper.assertTrue(hatches.find("nothing", Hatches.INPUT) == null, "An unknown type has no hatch");
        helper.succeed();
    }

    /** The capacities decided for the rework: 1 slot, 4,000 mB, 1,000 mB for the crude hatches, 100,000 FE; and the two bigger hatches. */
    @GameTest(template = "gametest_empty")
    public static void hatchesHaveTheirCapacities(GameTestHelper helper) {
        var item = HatchAutoIOGameTests.place(helper, new BlockPos(0, 1, 0), "item_input_hatch");
        int slots = HatchAutoIOGameTests.trait(item, com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait.class).storage.getSlots();
        helper.assertTrue(slots == 1, "The item hatch should have 1 slot, has " + slots);
        for (String direction : new String[] {Hatches.INPUT, Hatches.OUTPUT}) {
            var advanced = HatchAutoIOGameTests.place(helper, new BlockPos(0, 1, 2), "advanced_item_" + direction + "_hatch");
            slots = HatchAutoIOGameTests.trait(advanced, com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait.class).storage.getSlots();
            helper.assertTrue(slots == 9, "The advanced item " + direction + " hatch should have 9 slots, has " + slots);
        }
        for (String[] fluid : new String[][] {{"fluid_output_hatch", "4000"}, {"crude_fluid_input_hatch", "1000"}}) {
            var hatch = HatchAutoIOGameTests.place(helper, new BlockPos(2, 1, 0), fluid[0]);
            int capacity = HatchAutoIOGameTests.trait(hatch, com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait.class).storages[0].getCapacity();
            helper.assertTrue(capacity == Integer.parseInt(fluid[1]), fluid[0] + " should hold " + fluid[1] + " mB, holds " + capacity);
        }
        var energy = HatchAutoIOGameTests.place(helper, new BlockPos(2, 1, 2), "energy_input_hatch");
        int fe = HatchAutoIOGameTests.trait(energy, com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait.class).storage.getMaxEnergyStored();
        helper.assertTrue(fe == 100000, "The energy hatch should hold 100000 FE, holds " + fe);
        helper.succeed();
    }

    /** What a cable gets into and out of the high-current hatches in one tick, through the block's energy capability. */
    @GameTest(template = "gametest_empty")
    public static void highCurrentHatchesCarryFiveMillion(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        var capability = net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK;
        HatchAutoIOGameTests.place(helper, rel, "high_current_energy_input_hatch");
        var in = helper.getLevel().getCapability(capability, helper.absolutePos(rel), Direction.NORTH);
        helper.assertTrue(in != null && in.getMaxEnergyStored() == 50_000_000, "The hatch should hold 50,000,000 FE");
        int taken = in.receiveEnergy(Integer.MAX_VALUE, false);
        helper.assertTrue(taken == 5_000_000, "The input hatch should take 5,000,000 FE at once, took " + taken);
        var hatch = HatchAutoIOGameTests.place(helper, rel, "high_current_energy_output_hatch");
        HatchAutoIOGameTests.trait(hatch, com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait.class)
                .storage.receiveEnergy(6_000_000, false);
        var out = helper.getLevel().getCapability(capability, helper.absolutePos(rel), Direction.NORTH);
        int given = out == null ? 0 : out.extractEnergy(5_000_000, false);
        helper.assertTrue(given == 5_000_000, "The output hatch should give 5,000,000 FE at once, gave " + given);
        helper.succeed();
    }

    /** The wrench and the button turn a hatch into the other direction's block and keep what it holds. */
    @GameTest(template = "gametest_empty")
    public static void turningAHatchKeepsItsContents(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        var hatch = HatchAutoIOGameTests.place(helper, rel, "item_input_hatch");
        HatchAutoIOGameTests.trait(hatch, com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait.class)
                .storage.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 7));
        helper.assertTrue(Hatches.chooseDirection(helper.getLevel(), helper.absolutePos(rel), Hatches.OUTPUT), "The hatch should turn");
        var turned = (com.lowdragmc.mbd2.common.machine.MBDMachine) com.lowdragmc.mbd2.api.machine.IMachine
                .ofMachine(helper.getLevel(), helper.absolutePos(rel)).orElseThrow();
        helper.assertTrue(turned.getDefinition().id().equals(FabCore.id("item_output_hatch")), "Should be the output hatch now");
        ItemStack kept = HatchAutoIOGameTests.trait(turned, com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait.class).storage.getStackInSlot(0);
        helper.assertTrue(kept.is(Items.RAW_IRON) && kept.getCount() == 7, "The iron should stay, found " + kept);
        helper.assertEntityNotPresent(EntityType.ITEM);
        helper.succeed();
    }

    /** Each hatch is crafted from its material's casing; the plain ones only with Mekanism (AE2 is required). */
    @GameTest(template = "gametest_empty")
    public static void hatchesHaveTheirRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        boolean mekanism = net.neoforged.fml.ModList.get().isLoaded("mekanism");
        String[][] expected = {
                {"crude_fluid_input_hatch", "riveted_iron_casing", "true"},
                {"crude_chemical_input_hatch", "riveted_iron_casing", String.valueOf(mekanism)},
                {"item_input_hatch", "steel_casing", String.valueOf(mekanism)},
                {"energy_input_hatch", "steel_casing", String.valueOf(mekanism)},
                {"advanced_item_input_hatch", "aluminium_casing", String.valueOf(mekanism)},
                {"high_current_energy_input_hatch", "titanium_casing", String.valueOf(mekanism)},
                {"me_interface_hatch", "aluminium_casing", "true"},
                {"me_pattern_provider_hatch", "aluminium_casing", "true"},
                {"me_output_hatch", "aluminium_casing", "true"},
                {"me_stocking_input_hatch", "aluminium_casing", "true"},
        };
        for (String[] e : expected) {
            var recipe = recipes.byKey(FabCore.id(e[0]));
            helper.assertTrue(recipe.isPresent() == Boolean.parseBoolean(e[2]), e[0] + ": recipe present should be " + e[2]);
            recipe.ifPresent(r -> helper.assertTrue(r.value().getIngredients().stream().anyMatch(i ->
                    i.test(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(FabCore.id(e[1]))))),
                    e[0] + " should need " + e[1]));
        }
        helper.assertTrue(recipes.byKey(FabCore.id("item_output_hatch")).isEmpty(), "Only the input hatch is crafted");
        helper.assertTrue(recipes.byKey(FabCore.id("steel_hatch")).isEmpty(), "The neutral hatches are gone");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void swappingKeepsTheContentsAndDropsNothing(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        helper.setBlock(rel, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        BlockPos pos = helper.absolutePos(rel);
        var level = helper.getLevel();
        helper.assertFalse(Hatches.hasContents(level, pos), "A new chest should be empty");
        ((ChestBlockEntity) level.getBlockEntity(pos)).setItem(3, new ItemStack(Items.IRON_INGOT, 5));
        helper.assertTrue(Hatches.hasContents(level, pos), "A chest with iron should not be empty");
        helper.assertTrue(Hatches.swap(level, pos, Blocks.TRAPPED_CHEST, true), "The swap should happen");
        helper.assertBlockPresent(Blocks.TRAPPED_CHEST, rel);
        helper.assertBlockProperty(rel, ChestBlock.FACING, Direction.EAST);
        ItemStack kept = ((ChestBlockEntity) level.getBlockEntity(pos)).getItem(3);
        helper.assertTrue(kept.is(Items.IRON_INGOT) && kept.getCount() == 5, "The iron should stay, found " + kept);
        helper.assertEntityNotPresent(EntityType.ITEM);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void casingsJoinTheHatchesOfTheirMaterial(GameTestHelper helper) {
        var tag = ModContent.STEEL_CASING.get().connectsTo();
        helper.assertTrue(tag.location().equals(FabCore.id("casing_connects/steel_casing")), "Wrong tag: " + tag.location());
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void outputsGoToHatchesFirst(GameTestHelper helper) {
        java.util.List<String> handlers = new java.util.ArrayList<>(java.util.List.of("controller_out", "hatch_a", "controller_extra", "hatch_b"));
        Hatches.putFirst(handlers, java.util.Set.of("hatch_a", "hatch_b"));
        helper.assertTrue(handlers.equals(java.util.List.of("hatch_a", "hatch_b", "controller_out", "controller_extra")), "order " + handlers);
        helper.succeed();
    }

    /**
     * Steam left in a controller's chemical tank (the Boiler's) goes into its chemical output hatches, the first first,
     * as far as they have room; what does not fit stays.
     */
    @GameTest(template = "gametest_empty")
    public static void chemicalsMoveFromTheControllerIntoHatches(GameTestHelper helper) {
        if (net.neoforged.fml.ModList.get().isLoaded("mekanism")) {
            ChemicalMove.check(helper);
        }
        helper.succeed();
    }

    /** Mekanism's classes, out of the test class so it loads without Mekanism. */
    private static final class ChemicalMove {
        static void check(GameTestHelper helper) {
            var steam = mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(net.minecraft.resources.ResourceLocation.parse("mekanism:steam"));
            var controller = new com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalStorage(16000);
            controller.setStack(new mekanism.api.chemical.ChemicalStack(mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(steam), 10000));
            var first = new com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalStorage(4000);
            var second = new com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalStorage(4000);
            dev.fabmods.core.compat.mekanism.ChemicalOutputs.move(controller, java.util.List.of(first, second));
            helper.assertTrue(first.getStored() == 4000 && second.getStored() == 4000,
                    "Both hatches should be full, found " + first.getStored() + " and " + second.getStored());
            helper.assertTrue(controller.getStored() == 2000 && controller.getStack().is(steam),
                    "2000 mB steam should stay in the controller, found " + controller.getStack());
        }
    }

    /**
     * The Coking Oven is built of Refractory Bricks and an Exhaust Port in its roof, so its bricks take the hatches, here a
     * steel one in this stage 4 machine. Its own batch, since it builds beyond the test area.
     */
    @GameTest(template = "gametest_empty", batch = "coking_oven")
    public static void cokingOvenTakesHatchesInItsBricks(GameTestHelper helper) {
        BlockPos controller = helper.absolutePos(new BlockPos(1, 1, 0));
        var level = helper.getLevel();
        var bricks = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(FabCore.id("refractory_bricks")).defaultBlockState();
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y < 4; y++) {
                for (int z = 0; z < 3; z++) {
                    boolean inside = x == 0 && z == 1 && y > 0 && y < 3;
                    level.setBlockAndUpdate(controller.offset(x, y, z), inside ? Blocks.AIR.defaultBlockState() : bricks);
                }
            }
        }
        level.setBlockAndUpdate(controller.offset(0, 3, 1), net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .get(FabCore.id("exhaust_port")).defaultBlockState());
        level.setBlockAndUpdate(controller.offset(-1, 1, 0), net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .get(FabCore.id("item_input_hatch")).defaultBlockState());
        level.setBlockAndUpdate(controller, net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(FabCore.id("coking_oven")).defaultBlockState());
        var machine = (com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine) com.lowdragmc.mbd2.api.machine.IMachine
                .ofMachine(level, controller).orElseThrow();
        helper.assertTrue(machine.getPattern().checkPatternAt(machine.getMultiblockState(), false),
                "The Coking Oven does not form with a hatch in its bricks");
        // Auto IO: the hatch's sides that face the oven are locked, the two that face out are not.
        machine.onStructureFormed();
        var hatch = (com.lowdragmc.mbd2.common.machine.MBDMachine) com.lowdragmc.mbd2.api.machine.IMachine
                .ofMachine(level, controller.offset(-1, 1, 0)).orElseThrow();
        var locked = dev.fabmods.core.multiblock.HatchAutoIO.locked(hatch);
        helper.assertTrue(locked.equals(java.util.EnumSet.of(Direction.EAST, Direction.UP, Direction.DOWN, Direction.SOUTH)),
                "The sides facing the oven should be locked, found " + locked);
        helper.succeed();
    }
}
