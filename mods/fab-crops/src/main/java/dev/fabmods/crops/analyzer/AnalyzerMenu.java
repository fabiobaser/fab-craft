package dev.fabmods.crops.analyzer;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.crop.Crop;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Two slots for the seeds of the parents. The seeds are not used up, and go back to the player at the end. Plants that are
 * selected in the world take the place of missing seeds.
 */
public class AnalyzerMenu extends AbstractContainerMenu {
    public static final int WIDTH = 250;
    public static final int HEIGHT = 231;
    public static final int PARENTS_TOP = 29;
    public static final int FIRST_PARENT_LEFT = 11;
    public static final int SECOND_PARENT_LEFT = 42;
    public static final int INVENTORY_LEFT = 45;
    public static final int INVENTORY_TOP = 149;

    public static final int PARENTS = 2;

    private final Container parents = new SimpleContainer(PARENTS);
    private final Player player;
    private final HolderLookup.Provider registries;

    public AnalyzerMenu(int id, Inventory inventory) {
        super(ModContent.ANALYZER_MENU.get(), id);
        player = inventory.player;
        registries = player.registryAccess();
        addSlot(new ParentSlot(0, FIRST_PARENT_LEFT));
        addSlot(new ParentSlot(1, SECOND_PARENT_LEFT));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        inventory, 9 + row * 9 + column, INVENTORY_LEFT + column * 18, INVENTORY_TOP + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, INVENTORY_LEFT + column * 18, INVENTORY_TOP + 58));
        }
    }

    /** The parents from the seeds in the slots and the selected plants: none, one or two. */
    public List<Breeding.Plant> parents() {
        return IntStream.range(0, PARENTS)
                .mapToObj(i -> Breeding.Plant.ofSeed(registries, parents.getItem(i))
                        .or(() -> selectedPlant(i)))
                .flatMap(Optional::stream)
                .toList();
    }

    /** The plants that are selected in the world fill the slots without a seed, in their order. */
    public Optional<Breeding.Plant> selectedPlant(int slot) {
        if (!parents.getItem(slot).isEmpty()) {
            return Optional.empty();
        }
        return selectedOne(slot).flatMap(selected -> selected.asPlant(registries));
    }

    /** Whether both parents are selected plants with enough nutrients. Nobody knows this about seeds. */
    public boolean fertilized() {
        List<SelectedPlant> selection = SelectedPlant.heldBy(player);
        return parents.isEmpty()
                && selection.size() == PARENTS
                && selection.stream().allMatch(SelectedPlant::fertilized);
    }

    /** Whether at least one parent is a selected plant that is infested. Seeds are never infested. */
    public boolean infested() {
        return IntStream.range(0, PARENTS)
                .filter(i -> parents.getItem(i).isEmpty())
                .mapToObj(this::selectedOne)
                .flatMap(Optional::stream)
                .anyMatch(SelectedPlant::infested);
    }

    /**
     * The soil the child would grow on: that below the selected crossed sticks. Only known if both parents are selected
     * plants, since a seed has no place in the world.
     */
    public Optional<BlockState> soil() {
        if (!parents.isEmpty() || SelectedPlant.heldBy(player).size() != PARENTS) {
            return Optional.empty();
        }
        return BreedingSticks.heldBy(player).flatMap(sticks -> BreedingSticks.soil(player.level(), sticks));
    }

    /** The selected plant that fills the slot, if it has no seed. */
    private Optional<SelectedPlant> selectedOne(int slot) {
        long emptySlotsBefore =
                IntStream.range(0, slot).filter(i -> parents.getItem(i).isEmpty()).count();
        return SelectedPlant.heldBy(player).stream().skip(emptySlotsBefore).findFirst();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (index < PARENTS) {
            moveItemStackTo(stack, PARENTS, slots.size(), true);
        } else {
            moveItemStackTo(stack, 0, PARENTS, false);
        }
        slot.setChanged();
        // Vanilla repeats the move as long as the moved item is returned. A stack of seeds would then fill both slots.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        clearContainer(player, parents);
    }

    private class ParentSlot extends Slot {
        ParentSlot(int index, int left) {
            super(parents, index, left, PARENTS_TOP);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return Crop.bySeed(registries, stack).isPresent();
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
