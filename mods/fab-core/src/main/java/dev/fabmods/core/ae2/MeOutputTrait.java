package dev.fabmods.core.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.storage.StorageCells;
import appeng.api.storage.StorageHelper;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.StorageCell;
import com.lowdragmc.lowdraglib2.misc.ItemStackTransfer;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandlerTrait;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.common.capability.recipe.FluidRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.RecipeHandlerTrait;
import dev.fabmods.core.multiblock.Hatches;
import com.lowdragmc.mbd2.integration.mekanism.MekanismChemicalRecipeCapability;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * The ME Output Hatch's trait. The machine puts its products (items and fluids, as far as the cell takes them) into
 * the AE2 storage cell in the slot (and chemicals, into a chemical cell of Applied Mekanistics); every {@code me_output_interval} ticks the hatch moves what the cell holds into
 * the ME network over its own grid node, which needs a channel. While the network is off or full, the cell keeps the
 * products; once it is full, or without a cell, the products do not fit and the machine waits.
 */
public class MeOutputTrait extends MeHatchTrait {
    @Persisted
    public final ItemStackTransfer cell;
    private final Items items = new Items();
    private final Fluids fluids = new Fluids();
    private final Chemicals chemicals = new Chemicals();
    @Nullable
    private StorageCell inventory;
    private ItemStack inventoryStack = ItemStack.EMPTY;
    private boolean cellChanged;

    public MeOutputTrait(MBDMachine machine, MeOutputTraitDefinition definition) {
        super(machine, definition);
        cell = new ItemStackTransfer(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
        cell.setFilter(StorageCells::isCellHandled);
        cell.setOnContentsChanged(() -> {
            inventory = null;
            getMachine().markDirty();
            notifyListeners();
        });
    }

    /** The ME Output trait of a machine, if it has one. */
    @Nullable
    public static MeOutputTrait of(MBDMachine machine) {
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait instanceof MeOutputTrait output) {
                return output;
            }
        }
        return null;
    }

    /** The cell in the slot as AE2 storage, or null without a cell. */
    @Nullable
    public StorageCell storage() {
        ItemStack stack = cell.getStackInSlot(0);
        if (stack.isEmpty()) {
            inventory = null;
            return null;
        }
        if (inventory == null || inventoryStack != stack) {
            inventory = StorageCells.getCellInventory(stack, () -> cellChanged = true);
            inventoryStack = stack;
        }
        return inventory;
    }

    /** Whether products can go in: there is a cell and it is not full. */
    public boolean takesProducts() {
        StorageCell storage = storage();
        return storage != null && storage.getStatus() != CellState.FULL;
    }

    @Override
    public List<IRecipeHandlerTrait<?>> getRecipeHandlerTraits() {
        return List.of(items, fluids, chemicals);
    }

    @Override
    public void serverTick() {
        Hatches.Entry entry = Hatches.get(getMachine().getDefinition().id());
        int interval = entry == null ? 1 : entry.settings().meOutputInterval();
        long max = entry == null ? Long.MAX_VALUE : entry.settings().meOutputMaxPerMove();
        if (getMachine().getLevel() != null && getMachine().getLevel().getGameTime() % interval == 0) {
            moveIntoNetwork(max);
        }
        persist();
    }

    /** Moves up to {@code max} units (items or mB) from the cell into the network; returns how many moved. */
    public long moveIntoNetwork(long max) {
        StorageCell storage = storage();
        IGrid grid = mainNode.getGrid();
        if (storage == null || grid == null || !mainNode.isActive()) {
            return 0;
        }
        var network = grid.getStorageService().getInventory();
        long moved = 0;
        for (Object2LongMap.Entry<AEKey> e : storage.getAvailableStacks()) {
            long amount = Math.min(e.getLongValue(), max - moved);
            if (amount <= 0) {
                break;
            }
            long fits = StorageHelper.poweredInsert(grid.getEnergyService(), network, e.getKey(), amount, source, Actionable.SIMULATE);
            if (fits <= 0) {
                continue;
            }
            long taken = storage.extract(e.getKey(), fits, Actionable.MODULATE, source);
            long inserted = StorageHelper.poweredInsert(grid.getEnergyService(), network, e.getKey(), taken, source, Actionable.MODULATE);
            if (inserted < taken) { // the network changed in between: back into the cell
                storage.insert(e.getKey(), taken - inserted, Actionable.MODULATE, source);
            }
            moved += inserted;
        }
        return moved;
    }

    /** Writes what changed in the cell into its item, as an AE2 drive does. */
    private void persist() {
        if (cellChanged && inventory != null) {
            cellChanged = false;
            inventory.persist();
            getMachine().markDirty();
            notifyListeners();
        }
    }

    /**
     * The cell drops with what it holds when the block goes, in survival and in creative, like a chest's contents.
     * MBD2 calls this before the block's loot is made, so the loot does not drop it a second time.
     */
    @Override
    public void onMachineRemoved() {
        if (getMachine().getLevel() instanceof ServerLevel level) {
            persist();
            ItemStack stack = cell.getStackInSlot(0);
            if (!stack.isEmpty()) {
                Block.popResource(level, getMachine().getPos(), stack.copy());
                cell.setStackInSlot(0, ItemStack.EMPTY);
            }
        }
    }

    private long insert(@Nullable AEKey key, long amount, boolean simulate) {
        StorageCell storage = storage();
        if (storage == null || key == null || amount <= 0) {
            return 0;
        }
        return storage.insert(key, amount, simulate ? Actionable.SIMULATE : Actionable.MODULATE, source);
    }

    private final class Items extends RecipeHandlerTrait<SizedIngredient> {
        Items() {
            super(MeOutputTrait.this, ItemRecipeCapability.CAP);
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(IO io, MBDRecipe recipe, List<SizedIngredient> left, @Nullable String slotName, boolean simulate) {
            if (io != IO.OUT || !compatibleWith(io)) {
                return left;
            }
            List<SizedIngredient> rest = new ArrayList<>();
            for (SizedIngredient ingredient : left) {
                ItemStack[] stacks = ingredient.getItems();
                long put = stacks.length == 0 ? 0 : insert(AEItemKey.of(stacks[0]), ingredient.count(), simulate);
                if (put < ingredient.count()) {
                    rest.add(new SizedIngredient(ingredient.ingredient(), (int) (ingredient.count() - put)));
                }
            }
            return rest.isEmpty() ? null : rest;
        }
    }

    private final class Fluids extends RecipeHandlerTrait<SizedFluidIngredient> {
        Fluids() {
            super(MeOutputTrait.this, FluidRecipeCapability.CAP);
        }

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(IO io, MBDRecipe recipe, List<SizedFluidIngredient> left, @Nullable String slotName, boolean simulate) {
            if (io != IO.OUT || !compatibleWith(io)) {
                return left;
            }
            List<SizedFluidIngredient> rest = new ArrayList<>();
            for (SizedFluidIngredient ingredient : left) {
                FluidStack[] stacks = ingredient.getFluids();
                long put = stacks.length == 0 ? 0 : insert(AEFluidKey.of(stacks[0]), ingredient.amount(), simulate);
                if (put < ingredient.amount()) {
                    rest.add(new SizedFluidIngredient(ingredient.ingredient(), (int) (ingredient.amount() - put)));
                }
            }
            return rest.isEmpty() ? null : rest;
        }
    }

    private final class Chemicals extends RecipeHandlerTrait<ChemicalStackIngredient> {
        Chemicals() {
            super(MeOutputTrait.this, MekanismChemicalRecipeCapability.CAP);
        }

        @Override
        public List<ChemicalStackIngredient> handleRecipeInner(IO io, MBDRecipe recipe, List<ChemicalStackIngredient> left, @Nullable String slotName, boolean simulate) {
            if (io != IO.OUT || !compatibleWith(io)) {
                return left;
            }
            List<ChemicalStackIngredient> rest = new ArrayList<>();
            for (ChemicalStackIngredient ingredient : left) {
                var holders = ingredient.ingredient().getChemicalHolders();
                long put = holders.isEmpty() ? 0 : insert(MekanismKey.of(new ChemicalStack(holders.getFirst(), 1)), ingredient.amount(), simulate);
                if (put < ingredient.amount()) {
                    rest.add(new ChemicalStackIngredient(ingredient.ingredient(), ingredient.amount() - put));
                }
            }
            return rest.isEmpty() ? null : rest;
        }
    }
}
