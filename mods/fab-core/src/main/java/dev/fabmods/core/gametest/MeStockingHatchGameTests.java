package dev.fabmods.core.gametest;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandler;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ae2.MeStockingTrait;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class MeStockingHatchGameTests {
    private static MeStockingTrait hatch(GameTestHelper helper, BlockPos rel) {
        return HatchAutoIOGameTests.trait(HatchAutoIOGameTests.place(helper, rel, "me_stocking_input_hatch"), MeStockingTrait.class);
    }

    private static long amount(MeStockingTrait trait, int slot) {
        return trait.slots.config[slot] == null ? 0 : trait.slots.config[slot].amount();
    }

    /** A new key starts at 64 items or 1,000 mB, amounts stay within 1 .. 4,096, no key in two slots. */
    @GameTest(template = "gametest_empty")
    public static void slotsAreSetAsDecided(GameTestHelper helper) {
        MeStockingTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        helper.assertTrue(trait.configure(0, new ItemStack(Items.IRON_INGOT, 5)), "Iron should be set");
        helper.assertTrue(amount(trait, 0) == 64, "A new item should start at 64, is " + amount(trait, 0));
        helper.assertTrue(trait.configure(1, new ItemStack(Items.WATER_BUCKET)), "A water bucket should set water");
        helper.assertTrue(trait.slots.config[1].what().equals(AEFluidKey.of(Fluids.WATER)) && amount(trait, 1) == 1000,
                "A water bucket should keep 1000 mB water, keeps " + trait.slots.config[1]);
        helper.assertFalse(trait.configure(2, new ItemStack(Items.IRON_INGOT)), "Iron is already in slot 0");
        CompoundTag add = new CompoundTag();
        add.putInt("slot", 0);
        add.putString("op", "add");
        add.putLong("delta", 64);
        trait.command(add, helper.getLevel().registryAccess());
        helper.assertTrue(amount(trait, 0) == 128, "The wheel with Shift should add 64, is " + amount(trait, 0));
        CompoundTag set = new CompoundTag();
        set.putInt("slot", 0);
        set.putString("op", "amount");
        set.putLong("amount", 1_000_000);
        trait.command(set, helper.getLevel().registryAccess());
        helper.assertTrue(amount(trait, 0) == 4096, "Items should stop at 4096, are " + amount(trait, 0));
        CompoundTag clear = new CompoundTag();
        clear.putInt("slot", 1);
        clear.putString("op", "clear");
        trait.command(clear, helper.getLevel().registryAccess());
        helper.assertTrue(trait.slots.config[1] == null, "Slot 1 should be clear");
        helper.succeed();
    }

    /** The machine takes from the stock; simulating takes nothing. */
    @GameTest(template = "gametest_empty")
    @SuppressWarnings("unchecked")
    public static void theMachineTakesFromTheStock(GameTestHelper helper) {
        MeStockingTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        trait.slots.heldKey[0] = AEItemKey.of(Items.IRON_INGOT);
        trait.slots.held[0] = 64;
        trait.slots.heldKey[1] = AEFluidKey.of(Fluids.WATER);
        trait.slots.held[1] = 1000;
        var items = (IRecipeHandler<SizedIngredient>) trait.getRecipeHandlerTraits().get(0);
        var fluids = (IRecipeHandler<SizedFluidIngredient>) trait.getRecipeHandlerTraits().get(1);
        var iron = new ArrayList<>(List.of(SizedIngredient.of(Items.IRON_INGOT, 10)));
        helper.assertTrue(items.handleRecipeInner(IO.IN, null, iron, null, true) == null, "10 iron should be there");
        helper.assertTrue(trait.slots.held[0] == 64, "Simulating should take nothing");
        helper.assertTrue(items.handleRecipeInner(IO.IN, null, new ArrayList<>(iron), null, false) == null, "10 iron should be taken");
        helper.assertTrue(trait.slots.held[0] == 54, "54 iron should be left, are " + trait.slots.held[0]);
        var gold = new ArrayList<>(List.of(SizedIngredient.of(Items.GOLD_INGOT, 1)));
        helper.assertTrue(items.handleRecipeInner(IO.IN, null, gold, null, true) != null, "There is no gold");
        var water = new ArrayList<>(List.of(SizedFluidIngredient.of(new FluidStack(Fluids.WATER, 250))));
        helper.assertTrue(fluids.handleRecipeInner(IO.IN, null, water, null, false) == null, "250 mB water should be taken");
        helper.assertTrue(trait.slots.held[1] == 750, "750 mB should be left, are " + trait.slots.held[1]);
        helper.succeed();
    }

    /** Broken without a network: the items drop, the fluids are lost. */
    @GameTest(template = "gametest_empty")
    public static void brokenOfflineItDropsItsItems(GameTestHelper helper) {
        BlockPos rel = new BlockPos(1, 1, 1);
        MeStockingTrait trait = hatch(helper, rel);
        trait.configure(0, new ItemStack(Items.IRON_INGOT));
        trait.slots.heldKey[0] = AEItemKey.of(Items.IRON_INGOT);
        trait.slots.held[0] = 100;
        trait.slots.heldKey[1] = AEFluidKey.of(Fluids.WATER);
        trait.slots.held[1] = 1000;
        helper.getLevel().removeBlock(helper.absolutePos(rel), false); // no loot, as in creative
        List<ItemStack> drops = MeOutputHatchGameTests.dropped(helper);
        int iron = drops.stream().filter(s -> s.is(Items.IRON_INGOT)).mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(iron == 100 && drops.size() == 2, "100 iron should drop as 64 + 36, dropped " + drops);
        helper.succeed();
    }

    /** With a network next to it, the hatch fills a slot up to its amount and gives back what is over. */
    @GameTest(template = "gametest_empty", timeoutTicks = 200)
    public static void itKeepsTheAmountFromTheNetwork(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 1), AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(new BlockPos(2, 1, 1), AEBlocks.DRIVE.block());
        var drive = (DriveBlockEntity) helper.getBlockEntity(new BlockPos(2, 1, 1));
        drive.getInternalInventory().insertItem(0, AEItems.ITEM_CELL_1K.stack(), false);
        MeStockingTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        AEItemKey iron = AEItemKey.of(Items.IRON_INGOT);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(drive.getCellInventory(0) != null, "The drive should have its cell"))
                .thenExecute(() -> {
                    drive.getCellInventory(0).insert(iron, 200, Actionable.MODULATE, IActionSource.empty());
                    trait.configure(0, iron, 64);
                })
                .thenWaitUntil(() -> {
                    helper.assertTrue(trait.slots.held[0] == 64, "The hatch should hold 64 iron, holds " + trait.slots.held[0]
                            + " (online: " + trait.isOnline() + ")");
                    long left = drive.getCellInventory(0).getAvailableStacks().get(iron);
                    helper.assertTrue(left == 136, "136 iron should be left in the drive, are " + left);
                })
                .thenExecute(() -> trait.configure(0, iron, 10))
                .thenWaitUntil(() -> {
                    helper.assertTrue(trait.slots.held[0] == 10, "The hatch should give back 54 iron, holds " + trait.slots.held[0]);
                    long left = drive.getCellInventory(0).getAvailableStacks().get(iron);
                    helper.assertTrue(left == 190, "190 iron should be in the drive, are " + left);
                })
                .thenExecute(() -> trait.configure(0, null, 0))
                .thenWaitUntil(() -> helper.assertTrue(trait.slots.held[0] == 0 && trait.slots.heldKey[0] == null,
                        "A cleared slot should give everything back"))
                .thenSucceed();
    }

    /** A chemical can be kept too, and the machine takes it from the stock. */
    @GameTest(template = "gametest_empty")
    @SuppressWarnings("unchecked")
    public static void chemicalsAreKeptToo(GameTestHelper helper) {
        MeStockingTrait trait = hatch(helper, new BlockPos(1, 1, 1));
        var steam = mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(net.minecraft.resources.ResourceLocation.parse("mekanism:steam"));
        var key = me.ramidzkh.mekae2.ae2.MekanismKey.of(new mekanism.api.chemical.ChemicalStack(mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(steam), 1));
        helper.assertTrue(trait.configure(0, key), "Steam should be set");
        helper.assertTrue(amount(trait, 0) == 1000, "A new chemical should start at 1000 mB, is " + amount(trait, 0));
        trait.configure(0, key, 1_000_000);
        helper.assertTrue(amount(trait, 0) == 64000, "Chemicals should stop at 64000 mB, are " + amount(trait, 0));
        trait.slots.heldKey[0] = key;
        trait.slots.held[0] = 1000;
        var handler = (IRecipeHandler<mekanism.api.recipes.ingredients.ChemicalStackIngredient>) trait.getRecipeHandlerTraits().get(2);
        var need = new ArrayList<>(List.of(mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess.chemicalStack().from(steam, 300)));
        helper.assertTrue(handler.handleRecipeInner(IO.IN, null, need, null, false) == null, "300 mB steam should be taken");
        helper.assertTrue(trait.slots.held[0] == 700, "700 mB should be left, are " + trait.slots.held[0]);
        helper.succeed();
    }
}
