package dev.fabmods.crops.cabinet;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The controller of a Seed Cabinet. It holds the seeds, and keeps them in its item when it is broken. */
public class SeedCabinetBlockEntity extends BlockEntity implements MenuProvider {
    private static final String SEEDS = "seeds";

    private final SeedStorage storage = new SeedStorage(this::changed);
    /** Goes up with every change, so that open screens know when to update. */
    private int version;
    private boolean dropsItem = true;

    public SeedCabinetBlockEntity(BlockPos pos, BlockState state) {
        super(ModContent.SEED_CABINET_BLOCK_ENTITY.get(), pos, state);
    }

    public SeedStorage storage() {
        return storage;
    }

    public int version() {
        return version;
    }

    private void changed() {
        version++;
        setChanged();
    }

    boolean dropsItem() {
        return dropsItem;
    }

    void setDropsItem(boolean dropsItem) {
        this.dropsItem = dropsItem;
    }

    /** The cabinet as an item, with its seeds. */
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(ModContent.SEED_CABINET_ITEM.get());
        stack.applyComponents(collectComponents());
        return stack;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        SeedStorage.LIST_CODEC
                .encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), storage.entries())
                .resultOrPartial(error -> FabCrops.LOGGER.error("Cannot save the Seed Cabinet: {}", error))
                .ifPresent(seeds -> tag.put(SEEDS, seeds));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(SEEDS, Tag.TAG_LIST)) {
            SeedStorage.LIST_CODEC
                    .parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(SEEDS))
                    .resultOrPartial(error -> FabCrops.LOGGER.error("Cannot load the Seed Cabinet: {}", error))
                    .ifPresent(storage::load);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!storage.isEmpty()) {
            components.set(ModContent.SEED_CABINET_CONTENTS, storage.entries());
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        storage.load(components.getOrDefault(ModContent.SEED_CABINET_CONTENTS, List.of()));
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove(SEEDS);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fabcrops.seed_cabinet");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SeedCabinetMenu(id, inventory, this);
    }
}
