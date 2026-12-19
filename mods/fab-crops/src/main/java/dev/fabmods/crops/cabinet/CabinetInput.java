package dev.fabmods.crops.cabinet;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Lets hoppers and pipes put seeds into a Seed Cabinet, at every part of it. Nothing comes out this way: only players take
 * seeds out, through the screen.
 */
public record CabinetInput(SeedCabinetBlockEntity cabinet) implements IItemHandler {
    public static void register(RegisterCapabilitiesEvent event, SeedCabinetBlock block) {
        event.registerBlock(
                Capabilities.ItemHandler.BLOCK,
                (level, pos, state, blockEntity, side) ->
                        SeedCabinetBlock.controller(level, pos, state).map(CabinetInput::new).orElse(null),
                block);
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!SeedStorage.accepts(stack)) {
            return stack;
        }
        if (!simulate) {
            cabinet.storage().insert(stack);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return SeedStorage.accepts(stack);
    }
}
