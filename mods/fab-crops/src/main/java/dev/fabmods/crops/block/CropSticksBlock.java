package dev.fabmods.crops.block;

import com.mojang.serialization.MapCodec;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.soil.SoilAdditive;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;

/**
 * Four sticks that hold one planted crop. Using a second item on empty sticks turns them into crossed sticks, which
 * are for crossbreeding and cannot be planted by hand.
 */
public class CropSticksBlock extends BaseEntityBlock {
    public static final MapCodec<CropSticksBlock> CODEC = simpleCodec(CropSticksBlock::new);
    public static final BooleanProperty CROSSED = BooleanProperty.create("crossed");
    /** Mulch lies at the bottom of the sticks. The block entity decides this, the state only shows it. */
    public static final BooleanProperty MULCHED = BooleanProperty.create("mulched");
    /** The blocks that crop sticks can stand on. Each crop also has its own list of soils. */
    public static final TagKey<Block> PLACEABLE_ON =
            TagKey.create(Registries.BLOCK, FabCrops.id("crop_sticks_placeable_on"));

    /** The tools that take a plant out of the sticks. */
    public static final TagKey<Item> SPADES = TagKey.create(Registries.ITEM, FabCrops.id("spades"));

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 13, 15);

    public CropSticksBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CROSSED, false).setValue(MULCHED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CROSSED, MULCHED);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(SPADES) && (sticks.hasPlant() || state.getValue(CROSSED))) {
            if (!level.isClientSide) {
                clear(state, level, pos, sticks);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ItemTags.HOES) && (sticks.hasWeeds() || sticks.isInfested())) {
            if (!level.isClientSide) {
                dropWeeds(level, pos, sticks, player, stack);
                sticks.removeWeeds();
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                level.playSound(null, pos, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ModContent.MULCH)) {
            if (sticks.hasWeeds()) {
                return refuse(level, player, Component.translatable("message.fabcrops.weeds"));
            }
            if (!level.isClientSide && sticks.mulch()) {
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.ROOTED_DIRT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        Optional<SoilAdditive> additive = SoilAdditive.of(stack);
        if (additive.isPresent()) {
            // Also if the sticks are full, because otherwise a bucket would pour its water next to them.
            if (!level.isClientSide && sticks.improveSoil(additive.get())) {
                SoundEvent sound = additive.get().nutrients() > 0 ? SoundEvents.BONE_MEAL_USE : SoundEvents.BUCKET_EMPTY;
                level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.setItemInHand(hand, useOne(stack, player));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (sticks.hasPlant()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(asItem()) && !state.getValue(CROSSED)) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, state.setValue(CROSSED, true));
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        Optional<Holder.Reference<Crop>> crop = Crop.bySeed(level.registryAccess(), stack);
        if (crop.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (state.getValue(CROSSED)) {
            return refuse(level, player, Component.translatable("message.fabcrops.crossed_sticks"));
        }
        if (sticks.hasWeeds()) {
            return refuse(level, player, Component.translatable("message.fabcrops.weeds"));
        }
        BlockState soil = level.getBlockState(pos.below());
        if (!crop.get().value().growsOn(soil)) {
            return refuse(level, player, Component.translatable(
                    "message.fabcrops.wrong_soil", stack.getHoverName(), soil.getBlock().getName()));
        }
        if (!level.isClientSide) {
            sticks.plant(crop.get(), stack.getOrDefault(ModContent.GENOME, crop.get().value().genome()));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Takes out the plant, or the crossbars of empty sticks. The sticks keep their soil values. */
    private void clear(BlockState state, Level level, BlockPos pos, CropSticksBlockEntity sticks) {
        if (sticks.hasPlant()) {
            drop(level, pos, sticks.uproot());
            level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            level.setBlockAndUpdate(pos, state.setValue(CROSSED, false));
            popResource(level, pos, new ItemStack(this));
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    /** What the weeds or the infestation give: the loot table of the weeds block in the stage that they have. */
    private static void dropWeeds(
            Level level, BlockPos pos, CropSticksBlockEntity sticks, @Nullable Entity breaker, ItemStack tool) {
        if (level instanceof ServerLevel serverLevel && (sticks.hasWeeds() || sticks.isInfested())) {
            drop(level, pos, weedDrops(serverLevel, pos, sticks, breaker, tool));
        }
    }

    /** The items of {@link #dropWeeds}, without dropping them; empty without weeds or infestation. */
    public static List<ItemStack> weedDrops(
            ServerLevel level, BlockPos pos, CropSticksBlockEntity sticks, @Nullable Entity breaker, ItemStack tool) {
        if (!sticks.hasWeeds() && !sticks.isInfested()) {
            return List.of();
        }
        int age = sticks.hasWeeds() ? sticks.weedStage() : WeedsBlock.MAX_AGE;
        BlockState weeds = ModContent.WEEDS.get().withAge(age);
        return Block.getDrops(weeds, level, pos, null, breaker, tool);
    }

    /** Takes one item and gives back what is left of it, for example the empty bucket. */
    private static ItemStack useOne(ItemStack stack, Player player) {
        ItemStack remainder = SoilAdditive.remainder(stack);
        if (remainder.isEmpty()) {
            stack.consume(1, player);
            return stack;
        }
        return ItemUtils.createFilledResult(stack, player, remainder);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks) || !sticks.isRipe()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            drop(level, pos, sticks.harvest());
            level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void drop(Level level, BlockPos pos, List<ItemStack> stacks) {
        stacks.forEach(stack -> popResource(level, pos, stack));
    }

    /** Tells the player why, and keeps the seed from being placed as a block next to the sticks. */
    private static ItemInteractionResult refuse(Level level, Player player, Component reason) {
        if (!level.isClientSide) {
            player.displayClientMessage(reason, true);
        }
        return ItemInteractionResult.CONSUME;
    }

    /** A plant whose soil turned into something it cannot grow on falls out of the sticks. */
    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks) {
            BlockState soil = level.getBlockState(pos.below());
            if (sticks.crop().filter(crop -> !crop.growsOn(soil)).isPresent()) {
                drop(level, pos, sticks.uproot());
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks) {
            if (sticks.hasWeeds()) {
                dropWeeds(level, pos, sticks, null, ItemStack.EMPTY);
            }
            drop(level, pos, sticks.uproot());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(PLACEABLE_ON);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        return canSurvive(state, level, pos)
                ? super.updateShape(state, direction, neighborState, level, pos, neighborPos)
                : Blocks.AIR.defaultBlockState();
    }

    /** Not instantly, so that nobody breaks the sticks by accident. All axes are equally fast. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        Settings.CropSticks settings =
                Settings.get(player.level().registryAccess()).cropSticks();
        float seconds = player.getMainHandItem().canPerformAction(ItemAbilities.AXE_DIG)
                ? settings.axeBreakSeconds()
                : settings.otherBreakSeconds();
        return 1 / Math.max(1, seconds * SharedConstants.TICKS_PER_SECOND);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CropSticksBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide
                ? null
                : createTickerHelper(
                        type, ModContent.CROP_STICKS_BLOCK_ENTITY.get(), CropSticksBlockEntity::serverTick);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
