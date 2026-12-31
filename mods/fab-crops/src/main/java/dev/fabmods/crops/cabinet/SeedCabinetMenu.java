package dev.fabmods.crops.cabinet;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.Genome;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The screen of a Seed Cabinet: a Deposit slot and the player inventory. The seeds themselves are not slots; the server
 * sends the list of them whenever it changes, and the client asks to extract seeds with {@link SeedCabinetPayloads}.
 */
public class SeedCabinetMenu extends AbstractContainerMenu {
    public static final int WIDTH = 270;
    public static final int HEIGHT = 238;
    public static final int DEPOSIT_LEFT = 10;
    public static final int DEPOSIT_TOP = 165;
    public static final int INVENTORY_LEFT = 95;
    public static final int INVENTORY_TOP = 156;
    public static final int HOTBAR_TOP = 214;

    /** The most seeds one press of Cheat gives. */
    public static final int CHEAT_MAX = 64 * 36;

    /** The button of {@link #clickMenuButton} that puts all seeds of the inventory in. */
    public static final int DEPOSIT_ALL = 0;

    private final @Nullable SeedCabinetBlockEntity cabinet;
    private final ContainerLevelAccess access;
    private final Player player;
    private int sentVersion = -1;

    /** Only on the client: the seeds that the server sent, and a counter of the updates. */
    private List<SeedStorage.Entry> contents = List.of();
    private int contentsVersion;

    /** On the client. */
    public SeedCabinetMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, null, buffer.readBlockPos());
    }

    /** On the server. */
    public SeedCabinetMenu(int id, Inventory inventory, SeedCabinetBlockEntity cabinet) {
        this(id, inventory, cabinet, cabinet.getBlockPos());
    }

    private SeedCabinetMenu(int id, Inventory inventory, @Nullable SeedCabinetBlockEntity cabinet, BlockPos pos) {
        super(ModContent.SEED_CABINET_MENU.get(), id);
        this.cabinet = cabinet;
        this.player = inventory.player;
        this.access = cabinet == null ? ContainerLevelAccess.NULL : ContainerLevelAccess.create(player.level(), pos);
        addSlot(new DepositSlot());
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        inventory, 9 + row * 9 + column, INVENTORY_LEFT + column * 18, INVENTORY_TOP + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, INVENTORY_LEFT + column * 18, HOTBAR_TOP));
        }
    }

    /** The seeds in the cabinet: on the server the real ones, on the client the last ones the server sent. */
    public List<SeedStorage.Entry> contents() {
        return cabinet != null ? cabinet.storage().entries() : contents;
    }

    public int contentsVersion() {
        return cabinet != null ? cabinet.version() : contentsVersion;
    }

    void setContents(List<SeedStorage.Entry> contents) {
        this.contents = List.copyOf(contents);
        contentsVersion++;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (cabinet != null && player instanceof ServerPlayer serverPlayer && cabinet.version() != sentVersion) {
            sentVersion = cabinet.version();
            PacketDistributor.sendToPlayer(
                    serverPlayer, new SeedCabinetPayloads.Contents(containerId, cabinet.storage().entries()));
        }
    }

    /**
     * Moves up to {@code amount} seeds of this kind into the player inventory, as many as fit there.
     *
     * @return how many were moved
     */
    public long extract(ItemStack seed, long amount) {
        if (cabinet == null) {
            return 0;
        }
        long left = Math.min(amount, cabinet.storage().count(seed));
        long moved = 0;
        while (left > 0) {
            int chunk = (int) Math.min(left, seed.getMaxStackSize());
            ItemStack stack = seed.copyWithCount(chunk);
            player.getInventory().add(stack);
            int added = chunk - stack.getCount();
            moved += added;
            left -= added;
            if (!stack.isEmpty()) {
                break;
            }
        }
        cabinet.storage().remove(seed, moved);
        return moved;
    }

    /**
     * Gives a player in creative mode up to {@code amount} seeds of any crop with the given genome, as many as fit into
     * the inventory. They do not come from the cabinet.
     *
     * @return how many were given
     */
    public int cheat(ResourceKey<Crop> key, Genome genome, int amount) {
        if (!player.isCreative() || amount <= 0) {
            return 0;
        }
        var crop = player.level().registryAccess().lookupOrThrow(Crop.REGISTRY).get(key);
        if (crop.isEmpty()) {
            return 0;
        }
        ItemStack seed = crop.get().value().seedWith(key, genome);
        int left = Math.min(amount, CHEAT_MAX);
        int given = 0;
        while (left > 0) {
            int chunk = Math.min(left, seed.getMaxStackSize());
            ItemStack stack = seed.copyWithCount(chunk);
            player.getInventory().add(stack);
            int added = chunk - stack.getCount();
            given += added;
            left -= added;
            if (!stack.isEmpty()) {
                break;
            }
        }
        return given;
    }

    /** Puts all seeds of the player inventory into the cabinet. */
    public void depositAll() {
        if (cabinet == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (cabinet.storage().insert(stack)) {
                inventory.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == DEPOSIT_ALL) {
            depositAll();
            return true;
        }
        return false;
    }

    /** Shift-click puts seeds from the inventory into the cabinet. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (index > 0 && SeedStorage.accepts(stack)) {
            if (cabinet != null) {
                cabinet.storage().insert(stack);
            }
            slot.setByPlayer(ItemStack.EMPTY);
        }
        // Vanilla repeats the move as long as something is returned.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return cabinet == null || stillValid(access, player, ModContent.SEED_CABINET.get());
    }

    /** A slot that is always empty: what goes in is stored in the cabinet at once. */
    private class DepositSlot extends Slot {
        DepositSlot() {
            super(new SimpleContainer(1), 0, DEPOSIT_LEFT, DEPOSIT_TOP);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return SeedStorage.accepts(stack);
        }

        @Override
        public void set(ItemStack stack) {
            if (cabinet != null) {
                cabinet.storage().insert(stack);
            }
            setChanged();
        }

        @Override
        public ItemStack getItem() {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
}
