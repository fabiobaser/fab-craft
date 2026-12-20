package dev.fabmods.crops.analyzer;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.crop.Crop;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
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
 * Calculates what two parents give when they are crossed. Used on plants it selects them as parents, then on crossed crop
 * sticks it selects the place of the child. Used in the air it opens the screen.
 */
public class AnalyzerItem extends Item {
    private static final int UPDATE_INTERVAL = 20;
    /** Two parents and the crossed sticks. */
    private static final int STEPS = SelectedPlant.MAX + 1;

    public AnalyzerItem(Properties properties) {
        super(properties);
    }

    /** The analyzer in one of the player's hands. */
    static Optional<ItemStack> heldBy(Player player) {
        return Stream.of(player.getMainHandItem(), player.getOffhandItem())
                .filter(stack -> stack.is(ModContent.CROP_ANALYZER))
                .findFirst();
    }

    /** Comes before the crop sticks, which would harvest a ripe plant or put a plant on crossed sticks. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        Optional<SelectedPlant> clicked = SelectedPlant.at(level, pos);
        boolean sticks = clicked.isEmpty() && BreedingSticks.isAt(level, pos);
        if (player == null || (clicked.isEmpty() && !sticks)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            updateSelection(stack, level);
            if (sticks) {
                selectSticks(stack, player, GlobalPos.of(level.dimension(), pos));
            } else {
                select(stack, player, clicked.get());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * A selected plant is deselected. After two plants, the next one starts a new selection. The crossed sticks are always
     * the last of the selection, so they are forgotten whenever the parents change.
     */
    private static void select(ItemStack stack, Player player, SelectedPlant clicked) {
        List<SelectedPlant> selection = new ArrayList<>(SelectedPlant.of(stack));
        Component name = Crop.displayName(clicked.crop());
        stack.remove(ModContent.BREEDING_STICKS);
        if (selection.removeIf(selected -> selected.pos().equals(clicked.pos()))) {
            stack.set(ModContent.SELECTED_PLANTS, List.copyOf(selection));
            player.displayClientMessage(Component.translatable("message.fabcrops.deselected", name), true);
            return;
        }
        if (selection.size() == SelectedPlant.MAX) {
            selection.clear();
        }
        selection.add(clicked);
        stack.set(ModContent.SELECTED_PLANTS, List.copyOf(selection));
        player.displayClientMessage(
                Component.translatable("message.fabcrops.selected", name, selection.size(), STEPS), true);
    }

    /** Crossed sticks come after the two parents. Selected sticks are deselected, and other sticks replace them. */
    private static void selectSticks(ItemStack stack, Player player, GlobalPos clicked) {
        Component name = Component.translatable("message.fabcrops.selected_sticks");
        if (BreedingSticks.of(stack).filter(clicked::equals).isPresent()) {
            stack.remove(ModContent.BREEDING_STICKS);
            player.displayClientMessage(Component.translatable("message.fabcrops.deselected", name), true);
            return;
        }
        if (SelectedPlant.of(stack).size() < SelectedPlant.MAX) {
            player.displayClientMessage(Component.translatable("message.fabcrops.parents_first"), true);
            return;
        }
        stack.set(ModContent.BREEDING_STICKS, clicked);
        player.displayClientMessage(Component.translatable("message.fabcrops.selected", name, STEPS, STEPS), true);
        open(stack, player);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.isSecondaryUseActive()) {
                stack.remove(ModContent.SELECTED_PLANTS);
                stack.remove(ModContent.BREEDING_STICKS);
                player.displayClientMessage(Component.translatable("message.fabcrops.selection_cleared"), true);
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

    /**
     * Forgets plants and crossed sticks that are gone, and takes over changes of the plants. Without two parents, the
     * crossed sticks are forgotten too.
     */
    private static void updateSelection(ItemStack stack, Level level) {
        List<SelectedPlant> before = SelectedPlant.of(stack);
        List<SelectedPlant> after = before.stream()
                .flatMap(selected -> selected.updated(level).stream())
                .toList();
        if (!after.equals(before)) {
            stack.set(ModContent.SELECTED_PLANTS, after);
        }
        if (BreedingSticks.of(stack)
                .filter(sticks -> after.size() < SelectedPlant.MAX || BreedingSticks.isGone(level, sticks))
                .isPresent()) {
            stack.remove(ModContent.BREEDING_STICKS);
        }
    }
}
