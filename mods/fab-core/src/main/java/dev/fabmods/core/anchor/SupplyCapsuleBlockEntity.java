package dev.fabmods.core.anchor;

import dev.fabmods.core.ModContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The contents of a {@link SupplyCapsuleBlock}: one row of nine slots. */
public class SupplyCapsuleBlockEntity extends BaseContainerBlockEntity {
    public static final int SLOTS = 9;
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public SupplyCapsuleBlockEntity(BlockPos pos, BlockState state) {
        super(ModContent.SUPPLY_CAPSULE_ENTITY.get(), pos, state);
    }

    /** The first stack (the component) goes into the middle, the others around it; more than nine are left out. */
    void fill(List<ItemStack> contents, RandomSource random) {
        List<Integer> free = new java.util.ArrayList<>(java.util.stream.IntStream.range(0, SLOTS).boxed().toList());
        free.remove(Integer.valueOf(SLOTS / 2));
        for (int i = 0; i < Math.min(contents.size(), SLOTS); i++) {
            items.set(i == 0 ? SLOTS / 2 : free.remove(random.nextInt(free.size())), contents.get(i));
        }
        setChanged();
    }

    /** Emptied by a hopper or a pipe counts as opened. */
    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel server && isEmpty() && getBlockState().getValue(SupplyCapsuleBlock.SMOKING)) {
            SupplyCapsuleBlock.opened(server, worldPosition, getBlockState());
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.fabcore.supply_capsule");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this, 1);
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }
}
