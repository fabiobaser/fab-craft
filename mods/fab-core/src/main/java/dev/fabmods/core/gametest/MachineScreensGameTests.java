package dev.fabmods.core.gametest;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.HatchAutoIO;
import dev.fabmods.core.multiblock.HatchScreens;
import dev.fabmods.core.multiblock.Hatches;
import dev.fabmods.core.multiblock.MachineEnergy;
import dev.fabmods.core.multiblock.MachineRotation;
import dev.fabmods.core.multiblock.MachineScreens;
import dev.fabmods.core.multiblock.MachineSettings;
import dev.fabmods.core.multiblock.MachineTabs;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MachineScreensGameTests {
    private static MBDMachine place(GameTestHelper helper, String id) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(FabCore.id(id)).defaultBlockState());
        return (MBDMachine) IMachine.ofMachine(helper.getLevel(), pos).orElseThrow();
    }

    private static UI template(MBDMachine machine) {
        return machine.getDefinition().machineSettings().uiTemplate().createUI();
    }

    /** Whether the element with the ID lies inside an element with the class. */
    private static boolean inside(UI ui, String id, String clazz) {
        UIElement element = ui.selectId(id).findFirst().orElse(null);
        for (UIElement e = element; e != null; e = e.getParent()) {
            if (e.hasClass(clazz)) {
                return true;
            }
        }
        return false;
    }

    /** The Jaw Crusher's screen has the zones of the layout, with its slots and steam tank in the right ones. */
    @GameTest(template = "gametest_empty")
    public static void jawCrusherUsesTheLayout(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        helper.assertTrue(MachineScreens.applies(machine, template(machine)), "The layout does not apply to the Jaw Crusher");
        UI ui = MachineScreens.create(machine, List.of());
        helper.assertTrue(ui.getRootElement().hasClass("fab-machine"), "The root is not a fab-machine");
        helper.assertTrue(inside(ui, "ui:in_0", "fab-inputs"), "The input slot is not in the inputs zone");
        helper.assertTrue(inside(ui, "ui:out_0", "fab-outputs"), "The output slot is not in the outputs zone");
        helper.assertTrue(inside(ui, "fabcore:progress", "fab-progress"), "The progress text is not in the progress zone");
        helper.assertTrue(ui.selectId("ui:progress_bar").findAny().isEmpty(), "The screen still has a progress arrow");
        helper.assertTrue(ui.getRootElement().select(".fab-inputs .fab-tank").findAny().isPresent(), "The steam tank is not in the inputs zone");
        helper.assertTrue(ui.getRootElement().select(".fab-energy").findAny().isEmpty(), "A machine without FE has an energy bar");
        helper.assertTrue(ui.getRootElement().select(".fab-body .fab-process").findAny().isPresent(), "The ring and the pipes are missing");
        helper.assertTrue(inside(ui, "fabcore:status", "fab-header"), "The status lamp is not in the header");
        helper.assertTrue(ui.getRootElement().select(".fab-inventory").findAny().isPresent(), "The inventory is missing");
        helper.succeed();
    }

    /** A multiblock's screen has the Hatches tab; an unformed machine lists no hatches. */
    @GameTest(template = "gametest_empty")
    public static void jawCrusherHasTheHatchesTab(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        UI ui = MachineScreens.create(machine, List.of());
        helper.assertTrue(inside(ui, "fabcore:hatches_tab", "fab-nav"), "The Hatches tab is missing");
        helper.assertTrue(MachineTabs.hatches((MBDMultiblockMachine) machine).isEmpty(), "An unformed machine lists hatches");
        helper.succeed();
    }

    /** A machine whose structure takes no hatch has no Hatches tab. */
    @GameTest(template = "gametest_empty")
    public static void machinesWithoutHatchesHaveNoHatchesTab(GameTestHelper helper) {
        for (String id : List.of("clay_kiln", "bloomery", "stamp_mill", "washing_trommel")) {
            UI ui = MachineScreens.create(place(helper, id), List.of());
            helper.assertTrue(ui.selectId("fabcore:hatches_tab").findAny().isEmpty(), id + " has a Hatches tab");
            helper.assertTrue(inside(ui, "fabcore:redstone_tab", "fab-nav"), id + " has no Redstone tab");
        }
        helper.succeed();
    }

    /** The Void view has a row for each kind of output the machine has. */
    @GameTest(template = "gametest_empty")
    public static void voidRowsFitTheOutputs(GameTestHelper helper) {
        Map<String, Set<MachineSettings.Void>> expected = Map.of(
                "electrolyzer", Set.of(MachineSettings.Void.CHEMICALS),
                "leaching_plant", Set.of(MachineSettings.Void.ITEMS, MachineSettings.Void.FLUIDS),
                "smelting_pit", Set.of(MachineSettings.Void.FLUIDS));
        expected.forEach((id, kinds) -> {
            MBDMachine machine = place(helper, id);
            helper.assertTrue(MachineSettings.outputKinds(machine).equals(kinds), id + " makes " + MachineSettings.outputKinds(machine));
            UI ui = MachineScreens.create(machine, List.of());
            helper.assertTrue(ui.getRootElement().select(".fab-void-row").count() == kinds.size(), id + " has the wrong void rows");
        });
        helper.succeed();
    }

    /** The Hatches tab reads what an item hatch holds: its items and the capacity of its slots. */
    @GameTest(template = "gametest_empty")
    public static void hatchContentsAreRead(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(FabCore.id("item_input_hatch")).defaultBlockState());
        var items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        helper.assertTrue(items != null, "The hatch has no item handler");
        items.insertItem(0, new ItemStack(Items.RAW_IRON, 12), false);
        MachineTabs.Amount amount = MachineTabs.contents(helper.getLevel(), pos);
        helper.assertTrue(amount != null && amount.amount() == 12 && amount.capacity() == 64L, // one slot
                "Contents read as " + amount);
        var shown = amount.contents().getList("items", net.minecraft.nbt.Tag.TAG_COMPOUND);
        helper.assertTrue(shown.size() == 1 && shown.getCompound(0).getInt("count") == 12, "The view shows " + shown);
        helper.succeed();
    }

    /** A machine that takes FE has the energy bar and the energy tab, and an idle one uses nothing; one on steam has no such tab. */
    @GameTest(template = "gametest_empty")
    public static void onlyElectricMachinesHaveTheEnergyTab(GameTestHelper helper) {
        UI steam = MachineScreens.create(place(helper, "jaw_crusher"), List.of());
        helper.assertTrue(steam.selectId("fabcore:energy_tab").findAny().isEmpty(), "The Jaw Crusher runs on steam but has the energy tab");
        MBDMachine machine = place(helper, "rolling_mill");
        UI ui = MachineScreens.create(machine, List.of());
        helper.assertTrue(ui.getRootElement().select(".fab-energy").findAny().isPresent(), "The energy bar is missing");
        helper.assertTrue(inside(ui, "fabcore:energy_tab", "fab-nav"), "The energy tab is missing");
        helper.assertTrue(MachineEnergy.use(machine) == 0, "An idle machine uses energy");
        helper.succeed();
    }

    /** The history keeps one average per second and groups it into the bars of each range, newest at the right. */
    @GameTest(template = "gametest_empty")
    public static void energyHistoryMakesBars(GameTestHelper helper) {
        MachineEnergy.History history = new MachineEnergy.History();
        for (int t = 0; t < 20 * 4; t++) {
            history.tick(t < 20 * 2 ? 0 : 100); // 2 s idle, then 2 s at 100 FE/t
        }
        int[] bars = history.bars(MachineEnergy.Range.S30);
        helper.assertTrue(bars.length == MachineEnergy.BARS, "bars " + bars.length);
        helper.assertTrue(bars[29] == 100 && bars[28] == 100 && bars[27] == 0, "30 s bars " + java.util.Arrays.toString(bars));
        int[] wide = history.bars(MachineEnergy.Range.M2); // 4 s a bar: two of them at 100
        helper.assertTrue(wide[29] == 50, "2 min bars " + java.util.Arrays.toString(wide));
        helper.succeed();
    }

    /** A machine without recipes keeps the UI of its definition. */
    @GameTest(template = "gametest_empty")
    public static void vendingMachineKeepsItsUI(GameTestHelper helper) {
        MBDMachine machine = place(helper, "vending_machine");
        helper.assertFalse(MachineScreens.applies(machine, template(machine)), "The layout replaced the Vending Machine's UI");
        helper.succeed();
    }

    /** A multiblock's screen has the power switch, the lock button and the Void and Redstone tabs. */
    @GameTest(template = "gametest_empty")
    public static void jawCrusherHasTheControls(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        UI ui = MachineScreens.create(machine, List.of());
        helper.assertTrue(ui.getRootElement().select(".fab-header .fab-power").findAny().isPresent(), "The power switch is missing");
        helper.assertTrue(ui.getRootElement().select(".fab-footer .fab-lock").findAny().isPresent(), "The lock button is missing");
        helper.assertTrue(inside(ui, "fabcore:void_tab", "fab-nav"), "The Void tab is missing");
        helper.assertTrue(inside(ui, "fabcore:redstone_tab", "fab-nav"), "The Redstone tab is missing");
        helper.assertTrue(ui.getRootElement().select(".fab-redstone-row").count() == 4, "The Redstone view has not four modes");
        helper.assertTrue(ui.getRootElement().select(".fab-void-row").count() == 1, "It makes only items, but the Void view has not one row");
        helper.succeed();
    }

    /** A machine that takes no Create rotation has no rotation tab (the Stamp Mill, which does, is not in the jar). */
    @GameTest(template = "gametest_empty")
    public static void jawCrusherHasNoRotationTab(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        helper.assertFalse(MachineRotation.takesRotation(machine), "The Jaw Crusher takes rotation");
        UI ui = MachineScreens.create(machine, List.of());
        helper.assertTrue(ui.selectId("fabcore:rotation_tab").findAny().isEmpty(), "The rotation tab is there");
        helper.succeed();
    }

    /** The settings are kept in the machine's custom data and read back. */
    @GameTest(template = "gametest_empty")
    public static void settingsAreKept(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        helper.assertFalse(MachineSettings.isOff(machine), "A new machine is off");
        MachineSettings.togglePower(machine);
        helper.assertTrue(MachineSettings.isOff(machine), "The power switch did not turn the machine off");
        MachineSettings.setRedstone(machine, MachineSettings.Redstone.PULSE);
        helper.assertTrue(MachineSettings.redstone(machine) == MachineSettings.Redstone.PULSE, "The redstone mode was not kept");
        MachineSettings.toggleVoid(machine, MachineSettings.Void.FLUIDS);
        helper.assertTrue(MachineSettings.voids(machine, MachineSettings.Void.FLUIDS)
                && !MachineSettings.voids(machine, MachineSettings.Void.ITEMS), "The void mode was not kept");
        MachineSettings.toggleLock(machine);
        helper.assertTrue(MachineSettings.locked(machine) == null, "A machine that runs nothing was locked");
        helper.succeed();
    }

    /** With the item void on, the item outputs of a recipe that do not fit are taken out of it; without, they stay. */
    @GameTest(template = "gametest_empty")
    public static void itemVoidDropsOutputsThatDoNotFit(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        com.lowdragmc.mbd2.api.recipe.MBDRecipe recipe = machine.getRecipeType()
                .recipeBuilder(FabCore.id("void_test")).outputItems(new ItemStack(Items.COBBLESTONE, 1)).duration(10).buildRawRecipe();
        // Fill every item output slot with something no recipe output stacks with.
        for (var trait : machine.getAdditionalTraits()) {
            if (trait instanceof com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait slots) {
                for (int i = 0; i < slots.storage.getSlots(); i++) {
                    slots.storage.setStackInSlot(i, new ItemStack(Items.BEDROCK, 64));
                }
            }
        }
        var kept = machine.doModifyRecipe(recipe);
        helper.assertTrue(kept.outputs.keySet().stream().anyMatch(c -> c.getClass().getSimpleName().contains("Item")),
                "Item outputs were taken out without the void mode");
        MachineSettings.toggleVoid(machine, MachineSettings.Void.ITEMS);
        var voided = machine.doModifyRecipe(recipe);
        helper.assertTrue(voided.outputs.keySet().stream().noneMatch(c -> c.getClass().getSimpleName().contains("Item")),
                "Item outputs stayed with the void mode, although the slots are full");
        helper.succeed();
    }

    /**
     * MBD2's search checks a recipe with all its outputs, so with full slots it finds none; with the item void on, Fab
     * Core's search takes it as a candidate. Switching a void mode makes the machine search its recipe again.
     */
    @GameTest(template = "gametest_empty")
    public static void itemVoidFindsRecipesWithFullOutputs(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        com.lowdragmc.mbd2.api.recipe.MBDRecipe recipe = machine.getRecipeType()
                .recipeBuilder(FabCore.id("void_search_test")).outputItems(new ItemStack(Items.COBBLESTONE, 1)).duration(10).buildRawRecipe();
        for (var trait : machine.getAdditionalTraits()) {
            if (trait instanceof com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait slots) {
                for (int i = 0; i < slots.storage.getSlots(); i++) {
                    slots.storage.setStackInSlot(i, new ItemStack(Items.BEDROCK, 64));
                }
            }
        }
        helper.assertFalse(recipe.matchRecipe(machine).isSuccess(), "The recipe matches although its outputs do not fit");
        helper.assertFalse(MachineSettings.withoutVoided(machine, recipe).matchRecipe(machine).isSuccess(),
                "Without the void mode, the recipe is a candidate");
        MachineSettings.toggleVoid(machine, MachineSettings.Void.ITEMS);
        helper.assertTrue(machine.getRecipeLogic().isRecipeDirty(), "Switching the void mode does not search again");
        helper.assertTrue(MachineSettings.withoutVoided(machine, recipe).matchRecipe(machine).isSuccess(),
                "With the item void on, the recipe is no candidate");
        helper.assertTrue(machine.doModifyRecipe(recipe).matchRecipe(machine).isSuccess(),
                "The voided recipe does not match");
        helper.succeed();
    }

    /**
     * A recipe whose outputs stopped fitting while it ran waits at its end (MBD2 checks the room only then). With the
     * void mode on, its outputs that do not fit are taken out, so it ends: the Boiler's steam with a full tank.
     */
    @GameTest(template = "gametest_empty")
    public static void voidEndsARecipeThatWaitsForRoom(GameTestHelper helper) {
        MBDMachine machine = place(helper, "jaw_crusher");
        com.lowdragmc.mbd2.api.recipe.MBDRecipe recipe = machine.getRecipeType()
                .recipeBuilder(FabCore.id("void_waiting_test")).outputItems(new ItemStack(Items.COBBLESTONE, 1)).duration(10).buildRawRecipe();
        for (var trait : machine.getAdditionalTraits()) {
            if (trait instanceof com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait slots) {
                for (int i = 0; i < slots.storage.getSlots(); i++) {
                    slots.storage.setStackInSlot(i, new ItemStack(Items.BEDROCK, 64));
                }
            }
        }
        var logic = machine.getRecipeLogic();
        logic.setLastRecipe(recipe);
        logic.setDuration(10);
        logic.setProgress(10);
        logic.setWaiting(null);
        MachineSettings.voidWaitingOutputs(machine);
        helper.assertTrue(logic.getLastRecipe() == recipe, "Without the void mode the waiting recipe should keep its outputs");
        MachineSettings.toggleVoid(machine, MachineSettings.Void.ITEMS);
        logic.setLastRecipe(recipe);
        logic.setDuration(10);
        logic.setProgress(10);
        logic.setWaiting(null);
        MachineSettings.voidWaitingOutputs(machine);
        helper.assertTrue(logic.getLastRecipe().outputs.keySet().stream().noneMatch(c -> c.getClass().getSimpleName().contains("Item")),
                "With the item void on, the waiting recipe should lose the outputs that do not fit");
        helper.succeed();
    }

    /** Every hatch gets the new screen: with a direction also the buttons for it and the Auto IO view. */
    @GameTest(template = "gametest_empty")
    public static void hatchesUseTheLayout(GameTestHelper helper) {
        for (String id : List.of("item_input_hatch", "advanced_item_output_hatch", "fluid_input_hatch", "chemical_output_hatch",
                "energy_input_hatch", "heat_output_hatch", "overclocking_hatch", "me_output_hatch", "me_stocking_input_hatch",
                "me_interface_hatch", "me_pattern_provider_hatch")) {
            MBDMachine hatch = place(helper, id);
            UI ui = HatchScreens.create(hatch, null, List.of());
            boolean direction = Hatches.get(FabCore.id(id)).variant().direction().isPresent();
            helper.assertTrue(ui.getRootElement().hasClass("fab-hatch-screen"), id + " has no hatch screen");
            helper.assertTrue(ui.selectId(Hatches.CONFIG_ID).findAny().isPresent() == direction, id + ": wrong direction buttons");
            helper.assertTrue(ui.selectId(HatchAutoIO.TAB_ID).findAny().isPresent() == direction, id + ": wrong Auto IO tab");
        }
        MBDMachine advanced = place(helper, "advanced_item_output_hatch");
        helper.assertTrue(HatchScreens.create(advanced, null, List.of()).getRootElement().select(".fab-hatch-holds item-slot").count() == 9,
                "The Advanced Item Hatch does not show its nine slots");
        helper.succeed();
    }
}
