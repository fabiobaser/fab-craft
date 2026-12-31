package dev.fabmods.core.metalworking;

import com.mojang.datafixers.util.Pair;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

/**
 * The screen of the Metalworking Bench, like the vanilla Stonecutter: a material slot, a tool slot, the list of what the
 * material can become, and the result. The bench keeps nothing: material and tool go back to the player when the
 * screen closes. Shift-click on the result makes as many parts as material, tool and inventory allow (the vanilla
 * click handling repeats the quick move while the result stays the same).
 */
public class MetalworkingMenu extends AbstractContainerMenu {
    /** The size of the screen in GUI pixels, which the slots are placed in. */
    public static final int WIDTH = 206;
    public static final int HEIGHT = 198;
    public static final int MATERIAL_SLOT = 0;
    public static final int TOOL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INVENTORY_START = 3;
    private static final int INVENTORY_END = 39;

    private static final ResourceLocation EMPTY_TOOL_SLOT = FabCore.id("item/empty_slot_metalworking_tool");

    private final ContainerLevelAccess access;
    private final Level level;
    private final DataSlot selected = DataSlot.standalone();
    private List<RecipeHolder<MetalworkingRecipe>> recipes = List.of();
    private ItemStack lastMaterial = ItemStack.EMPTY;
    private Runnable listener = () -> {
    };

    final Container input = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
            listener.run();
        }
    };
    final ResultContainer result = new ResultContainer();
    public final Slot materialSlot;
    public final Slot toolSlot;
    public final Slot resultSlot;

    /** On the client. */
    public MetalworkingMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public MetalworkingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModContent.METALWORKING_MENU.get(), id);
        this.access = access;
        this.level = inventory.player.level();
        materialSlot = addSlot(new Slot(input, 0, 14, 36));
        toolSlot = addSlot(new Slot(input, 1, 14, 64) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModContent.METALWORKING_TOOLS);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_TOOL_SLOT);
            }
        });
        resultSlot = addSlot(new Slot(result, 0, 174, 50) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                stack.onCraftedBy(player.level(), player, stack.getCount());
                craft(player);
                super.onTake(player, stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 23 + column * 18, 116 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 23 + column * 18, 174));
        }
        addDataSlot(selected);
        selected.set(-1);
    }

    /** The recipes the material can take, sorted by their ID, so client and server agree on the order. */
    public List<RecipeHolder<MetalworkingRecipe>> recipes() {
        return recipes;
    }

    public int selectedIndex() {
        return selected.get();
    }

    public RecipeHolder<MetalworkingRecipe> selectedRecipe() {
        int index = selected.get();
        return index >= 0 && index < recipes.size() ? recipes.get(index) : null;
    }

    public MetalworkingInput currentInput() {
        return new MetalworkingInput(materialSlot.getItem(), toolSlot.getItem());
    }

    public void setListener(Runnable listener) {
        this.listener = listener;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < recipes.size()) {
            selected.set(id);
            setupResult();
        }
        return true;
    }

    @Override
    public void slotsChanged(Container container) {
        ItemStack material = materialSlot.getItem();
        if (!material.is(lastMaterial.getItem())) {
            lastMaterial = material.copy();
            recipes = level.getRecipeManager().getAllRecipesFor(ModContent.METALWORKING.get()).stream()
                    .filter(holder -> holder.value().accepts(material))
                    .sorted(Comparator.comparing(holder -> holder.id().toString()))
                    .toList();
            selected.set(-1);
        }
        setupResult();
    }

    private void setupResult() {
        RecipeHolder<MetalworkingRecipe> recipe = selectedRecipe();
        if (recipe != null && recipe.value().matches(currentInput(), level)) {
            result.setRecipeUsed(recipe);
            resultSlot.set(recipe.value().assemble(currentInput(), level.registryAccess()));
        } else {
            resultSlot.set(ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    /** Takes the material and wears the tool, once the player has taken the part. */
    private void craft(Player player) {
        RecipeHolder<MetalworkingRecipe> recipe = selectedRecipe();
        if (recipe == null) {
            return;
        }
        materialSlot.remove(recipe.value().count());
        ItemStack tool = toolSlot.getItem();
        if (recipe.value().toolDamage() > 0 && level instanceof ServerLevel serverLevel) {
            tool.hurtAndBreak(recipe.value().toolDamage(), serverLevel, player instanceof ServerPlayer sp ? sp : null, item -> {
            });
            toolSlot.setChanged();
        }
        access.execute((l, pos) -> l.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.3F,
                1.4F + l.random.nextFloat() * 0.2F));
        slotsChanged(input);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == RESULT_SLOT) {
            stack.getItem().onCraftedBy(stack, player.level(), player);
            if (!moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, copy);
        } else if (index == MATERIAL_SLOT || index == TOOL_SLOT) {
            if (!moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModContent.METALWORKING_TOOLS)) {
            if (!moveItemStackTo(stack, TOOL_SLOT, TOOL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, MATERIAL_SLOT, MATERIAL_SLOT + 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        }
        slot.setChanged();
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        if (index == RESULT_SLOT) {
            broadcastChanges();
        }
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        result.removeItemNoUpdate(0);
        access.execute((l, pos) -> clearContainer(player, input));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModContent.METALWORKING_BENCH.get());
    }
}
