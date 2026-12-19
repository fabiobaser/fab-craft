package dev.fabmods.core.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageHelper;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.capability.recipe.IRecipeHandlerTrait;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.common.capability.recipe.FluidRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.RecipeHandlerTrait;
import com.lowdragmc.mbd2.integration.mekanism.MekanismChemicalRecipeCapability;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import dev.fabmods.core.multiblock.Hatches;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * The ME Stocking Input Hatch's trait: {@value #SLOTS} config slots, each an item, fluid or chemical (Applied
 * Mekanistics) and an amount to keep. Every
 * {@code me_stocking_interval} ticks the hatch fills its own stock from the ME network up to that amount and gives back
 * what is over or no longer set; the machine takes its inputs from the stock. Only the network fills it. While the
 * network is offline the stock stays and the machine uses it up.
 */
public class MeStockingTrait extends MeHatchTrait {
    public static final int SLOTS = 9;
    @Persisted
    public final Slots slots = new Slots();
    private final Items items = new Items();
    private final Fluids fluids = new Fluids();
    private final Chemicals chemicals = new Chemicals();

    public MeStockingTrait(MBDMachine machine, MeStockingTraitDefinition definition) {
        super(machine, definition);
    }

    /** The ME Stocking trait of a machine, if it has one. */
    @Nullable
    public static MeStockingTrait of(MBDMachine machine) {
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait instanceof MeStockingTrait stocking) {
                return stocking;
            }
        }
        return null;
    }

    @Nullable
    private Hatches.Settings settings() {
        Hatches.Entry entry = Hatches.get(getMachine().getDefinition().id());
        return entry == null ? null : entry.settings();
    }

    /**
     * The most a slot may keep of this key: {@code me_stocking_max_items} for items, {@code me_stocking_max_fluid} for
     * fluids and chemicals.
     */
    public long max(AEKey key) {
        Hatches.Settings settings = settings();
        if (!(key instanceof AEItemKey)) {
            return settings == null ? 64000 : settings.meStockingMaxFluid();
        }
        return settings == null ? 4096 : settings.meStockingMaxItems();
    }

    /**
     * Sets a slot to keep {@code amount} of {@code key}, or clears it with null. Refused (returns false) if another
     * slot already keeps that key. The amount is clamped to 1 .. {@link #max}.
     */
    public boolean configure(int slot, @Nullable AEKey key, long amount) {
        if (slot < 0 || slot >= SLOTS) {
            return false;
        }
        if (key != null) {
            for (int i = 0; i < SLOTS; i++) {
                if (i != slot && slots.config[i] != null && slots.config[i].what().equals(key)) {
                    return false;
                }
            }
            slots.config[slot] = new GenericStack(key, Math.max(1, Math.min(amount, max(key))));
        } else {
            slots.config[slot] = null;
        }
        changed();
        return true;
    }

    /** Sets a slot from a stack (see {@link #keyOf}); an empty stack clears it. */
    public boolean configure(int slot, ItemStack stack) {
        AEKey key = keyOf(stack);
        return key == null ? configure(slot, null, 0) : configure(slot, key);
    }

    /** The key a stack stands for: an AE2 wrapped stack's key, a bucket's or tank's fluid, else the item itself. */
    @Nullable
    public static AEKey keyOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        GenericStack wrapped = GenericStack.unwrapItemStack(stack);
        if (wrapped != null) {
            return wrapped.what();
        }
        // A bucket or tank stands for what it holds (AE2's container strategies; Applied Mekanistics adds chemical tanks)
        GenericStack contained = appeng.api.behaviors.ContainerItemStrategies.getContainedStack(stack);
        return contained != null ? contained.what() : AEItemKey.of(stack);
    }

    /** Sets a slot to a key: a new key starts at 64 items or 1,000 mB, the same key keeps its amount. */
    public boolean configure(int slot, AEKey key) {
        GenericStack current = slot >= 0 && slot < SLOTS ? slots.config[slot] : null;
        long amount = current != null && current.what().equals(key) ? current.amount() : key instanceof AEItemKey ? 64 : 1000;
        return configure(slot, key, amount);
    }

    /**
     * A change from the screen: {@code set} (with {@code key}), {@code add} (with {@code delta}), {@code amount}
     * (with {@code amount}) or {@code clear} for slot {@code slot}.
     */
    public void command(CompoundTag tag, HolderLookup.Provider provider) {
        int slot = tag.getInt("slot");
        if (slot < 0 || slot >= SLOTS) {
            return;
        }
        GenericStack current = slots.config[slot];
        switch (tag.getString("op")) {
            case "set" -> {
                AEKey key = AEKey.fromTagGeneric(provider, tag.getCompound("key"));
                if (key != null) {
                    configure(slot, key);
                }
            }
            case "add" -> {
                if (current != null) {
                    configure(slot, current.what(), current.amount() + tag.getLong("delta"));
                }
            }
            case "amount" -> {
                if (current != null) {
                    configure(slot, current.what(), tag.getLong("amount"));
                }
            }
            case "clear" -> configure(slot, null, 0);
            default -> {
            }
        }
    }

    /** What a slot shows: the key with its amount, fluids as AE2's wrapped stack. */
    public static ItemStack display(@Nullable AEKey key, long amount) {
        if (key == null || amount <= 0) {
            return ItemStack.EMPTY;
        }
        if (key instanceof AEItemKey item) {
            return item.toStack((int) Math.min(Integer.MAX_VALUE, amount));
        }
        return GenericStack.wrapInItemStack(key, amount);
    }

    /** How many slots are set, and how many of them hold their full amount. */
    public int[] stocked() {
        int set = 0;
        int full = 0;
        for (int i = 0; i < SLOTS; i++) {
            GenericStack config = slots.config[i];
            if (config != null) {
                set++;
                if (config.what().equals(slots.heldKey[i]) && slots.held[i] >= config.amount()) {
                    full++;
                }
            }
        }
        return new int[] {set, full};
    }

    @Override
    public List<IRecipeHandlerTrait<?>> getRecipeHandlerTraits() {
        return List.of(items, fluids, chemicals);
    }

    @Override
    public void serverTick() {
        Hatches.Settings settings = settings();
        int interval = settings == null ? 1 : settings.meStockingInterval();
        if (getMachine().getLevel() != null && getMachine().getLevel().getGameTime() % interval == 0) {
            restock();
        }
    }

    /** Gives back what is over or no longer set, and fills every set slot from the network. */
    public void restock() {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return;
        }
        var network = grid.getStorageService().getInventory();
        var energy = grid.getEnergyService();
        boolean changed = false;
        for (int i = 0; i < SLOTS; i++) {
            GenericStack config = slots.config[i];
            AEKey held = slots.heldKey[i];
            if (held != null && slots.held[i] > 0 && (config == null || !config.what().equals(held) || slots.held[i] > config.amount())) {
                long over = config != null && config.what().equals(held) ? slots.held[i] - config.amount() : slots.held[i];
                long back = StorageHelper.poweredInsert(energy, network, held, over, source, Actionable.MODULATE);
                slots.held[i] -= back;
                changed |= back > 0;
            }
            if (slots.held[i] <= 0) {
                slots.held[i] = 0;
                slots.heldKey[i] = null;
            }
            if (config != null && (slots.heldKey[i] == null || slots.heldKey[i].equals(config.what())) && slots.held[i] < config.amount()) {
                long got = StorageHelper.poweredExtraction(energy, network, config.what(), config.amount() - slots.held[i], source, Actionable.MODULATE);
                if (got > 0) {
                    slots.heldKey[i] = config.what();
                    slots.held[i] += got;
                    changed = true;
                }
            }
        }
        if (changed) {
            changed();
        }
    }

    /**
     * The block goes (in survival or creative): online, everything goes back to the network; what is left (offline, or
     * the network is full) drops as items, and fluids are lost. MBD2 calls this before the block's loot is made.
     */
    @Override
    public void onMachineRemoved() {
        if (!(getMachine().getLevel() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        List<ItemStack> drops = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) {
            slots.config[i] = null;
        }
        restock();
        for (int i = 0; i < SLOTS; i++) {
            if (slots.heldKey[i] instanceof AEItemKey item) {
                long left = slots.held[i];
                int max = item.getMaxStackSize();
                while (left > 0) {
                    int n = (int) Math.min(left, max);
                    drops.add(item.toStack(n));
                    left -= n;
                }
            }
            slots.heldKey[i] = null;
            slots.held[i] = 0;
        }
        drops.forEach(stack -> net.minecraft.world.level.block.Block.popResource(level, getMachine().getPos(), stack));
    }

    private void changed() {
        getMachine().markDirty();
        notifyListeners();
    }

    /** Takes up to {@code amount} of what {@code matches} from the stock; returns how much it took. */
    private long take(Predicate<AEKey> matches, long amount, boolean simulate) {
        long taken = 0;
        for (int i = 0; i < SLOTS && taken < amount; i++) {
            AEKey key = slots.heldKey[i];
            if (key != null && slots.held[i] > 0 && matches.test(key)) {
                long n = Math.min(slots.held[i], amount - taken);
                if (!simulate) {
                    slots.held[i] -= n;
                }
                taken += n;
            }
        }
        if (!simulate && taken > 0) {
            changed();
        }
        return taken;
    }

    private final class Items extends RecipeHandlerTrait<SizedIngredient> {
        Items() {
            super(MeStockingTrait.this, ItemRecipeCapability.CAP);
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(IO io, MBDRecipe recipe, List<SizedIngredient> left, @Nullable String slotName, boolean simulate) {
            if (io != IO.IN || !compatibleWith(io)) {
                return left;
            }
            List<SizedIngredient> rest = new ArrayList<>();
            for (SizedIngredient ingredient : left) {
                long got = take(k -> k instanceof AEItemKey item && ingredient.ingredient().test(item.toStack()), ingredient.count(), simulate);
                if (got < ingredient.count()) {
                    rest.add(new SizedIngredient(ingredient.ingredient(), (int) (ingredient.count() - got)));
                }
            }
            return rest.isEmpty() ? null : rest;
        }
    }

    private final class Fluids extends RecipeHandlerTrait<SizedFluidIngredient> {
        Fluids() {
            super(MeStockingTrait.this, FluidRecipeCapability.CAP);
        }

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(IO io, MBDRecipe recipe, List<SizedFluidIngredient> left, @Nullable String slotName, boolean simulate) {
            if (io != IO.IN || !compatibleWith(io)) {
                return left;
            }
            List<SizedFluidIngredient> rest = new ArrayList<>();
            for (SizedFluidIngredient ingredient : left) {
                long got = take(k -> k instanceof AEFluidKey fluid && ingredient.ingredient().test(fluid.toStack(1)), ingredient.amount(), simulate);
                if (got < ingredient.amount()) {
                    rest.add(new SizedFluidIngredient(ingredient.ingredient(), (int) (ingredient.amount() - got)));
                }
            }
            return rest.isEmpty() ? null : rest;
        }
    }

    private final class Chemicals extends RecipeHandlerTrait<ChemicalStackIngredient> {
        Chemicals() {
            super(MeStockingTrait.this, MekanismChemicalRecipeCapability.CAP);
        }

        @Override
        public List<ChemicalStackIngredient> handleRecipeInner(IO io, MBDRecipe recipe, List<ChemicalStackIngredient> left, @Nullable String slotName, boolean simulate) {
            if (io != IO.IN || !compatibleWith(io)) {
                return left;
            }
            List<ChemicalStackIngredient> rest = new ArrayList<>();
            for (ChemicalStackIngredient ingredient : left) {
                long got = take(k -> k instanceof MekanismKey chemical && ingredient.testType(chemical.getStack()), ingredient.amount(), simulate);
                if (got < ingredient.amount()) {
                    rest.add(new ChemicalStackIngredient(ingredient.ingredient(), ingredient.amount() - got));
                }
            }
            return rest.isEmpty() ? null : rest;
        }
    }

    /** The config (key and amount to keep) and the stock (key and amount held) of the slots. */
    public static final class Slots implements INBTSerializable<CompoundTag> {
        public final GenericStack[] config = new GenericStack[SLOTS];
        public final AEKey[] heldKey = new AEKey[SLOTS];
        public final long[] held = new long[SLOTS];

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            ListTag list = new ListTag();
            for (int i = 0; i < SLOTS; i++) {
                CompoundTag slot = new CompoundTag();
                if (config[i] != null) {
                    slot.put("config", GenericStack.writeTag(provider, config[i]));
                }
                if (heldKey[i] != null && held[i] > 0) {
                    slot.put("held_key", heldKey[i].toTagGeneric(provider));
                    slot.putLong("held", held[i]);
                }
                list.add(slot);
            }
            CompoundTag tag = new CompoundTag();
            tag.put("slots", list);
            return tag;
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
            ListTag list = tag.getList("slots", Tag.TAG_COMPOUND);
            for (int i = 0; i < SLOTS; i++) {
                CompoundTag slot = i < list.size() ? list.getCompound(i) : new CompoundTag();
                config[i] = slot.contains("config") ? GenericStack.readTag(provider, slot.getCompound("config")) : null;
                heldKey[i] = slot.contains("held_key") ? AEKey.fromTagGeneric(provider, slot.getCompound("held_key")) : null;
                held[i] = heldKey[i] == null ? 0 : slot.getLong("held");
            }
        }
    }
}
