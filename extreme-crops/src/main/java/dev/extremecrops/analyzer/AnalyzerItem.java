package dev.extremecrops.analyzer;

import dev.extremecrops.ModContent;
import dev.extremecrops.crop.Crop;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Calculates what two parents give when they are crossed. Used on plants it selects them as parents, and used in the air
 * it opens the screen.
 */
public class AnalyzerItem extends Item {
    private static final int UPDATE_INTERVAL = 20;

    public AnalyzerItem(Properties properties) {
        super(properties);
    }

    /** Comes before the crop sticks, which would harvest a ripe plant. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        Optional<SelectedPlant> clicked = SelectedPlant.at(level, context.getClickedPos());
        if (player == null || clicked.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            select(stack, player, clicked.get());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A selected plant is deselected. After two plants, the next one starts a new selection. */
    private static void select(ItemStack stack, Player player, SelectedPlant clicked) {
        updateSelection(stack, player.level());
        List<SelectedPlant> selection = new ArrayList<>(SelectedPlant.of(stack));
        Component name = Crop.displayName(clicked.crop());
        if (selection.removeIf(selected -> selected.pos().equals(clicked.pos()))) {
            stack.set(ModContent.SELECTED_PLANTS, List.copyOf(selection));
            player.displayClientMessage(Component.translatable("message.extremecrops.deselected", name), true);
            return;
        }
        if (selection.size() == SelectedPlant.MAX) {
            selection.clear();
        }
        selection.add(clicked);
        stack.set(ModContent.SELECTED_PLANTS, List.copyOf(selection));
        player.displayClientMessage(
                Component.translatable(
                        "message.extremecrops.selected", name, selection.size(), SelectedPlant.MAX),
                true);
        if (selection.size() == SelectedPlant.MAX) {
            open(stack, player);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.isSecondaryUseActive()) {
                stack.remove(ModContent.SELECTED_PLANTS);
                player.displayClientMessage(Component.translatable("message.extremecrops.selection_cleared"), true);
            } else {
                updateSelection(stack, level);
                open(stack, player);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void open(ItemStack stack, Player player) {
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, opener) -> new AnalyzerMenu(id, inventory), stack.getHoverName()));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        if (!level.isClientSide && level.getGameTime() % UPDATE_INTERVAL == 0) {
            updateSelection(stack, level);
        }
    }

    /** Forgets plants that are gone, and takes over changes of the others. */
    private static void updateSelection(ItemStack stack, Level level) {
        List<SelectedPlant> before = SelectedPlant.of(stack);
        List<SelectedPlant> after = before.stream()
                .flatMap(selected -> selected.updated(level).stream())
                .toList();
        if (!after.equals(before)) {
            stack.set(ModContent.SELECTED_PLANTS, after);
        }
    }
}
