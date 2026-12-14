package dev.extremecrops.block;

import com.mojang.serialization.MapCodec;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.crop.Crop;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Four sticks that hold one planted crop. Using a second item on empty sticks turns them into crossed sticks, which
 * are for crossbreeding and cannot be planted by hand.
 */
public class CropSticksBlock extends BaseEntityBlock {
    public static final MapCodec<CropSticksBlock> CODEC = simpleCodec(CropSticksBlock::new);
    public static final BooleanProperty CROSSED = BooleanProperty.create("crossed");
    /** The blocks that crop sticks can stand on. Each crop also has its own list of soils. */
    public static final TagKey<Block> PLACEABLE_ON =
            TagKey.create(Registries.BLOCK, ExtremeCrops.id("crop_sticks_placeable_on"));

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 13, 15);

    public CropSticksBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CROSSED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CROSSED);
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
        if (!(level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks) || sticks.hasPlant()) {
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
            return refuse(level, player, Component.translatable("message.extremecrops.crossed_sticks"));
        }
        BlockState soil = level.getBlockState(pos.below());
        if (!crop.get().value().growsOn(soil)) {
            return refuse(level, player, Component.translatable(
                    "message.extremecrops.wrong_soil", stack.getHoverName(), soil.getBlock().getName()));
        }
        if (!level.isClientSide) {
            sticks.plant(crop.get());
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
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
            sticks.crop().filter(crop -> !crop.growsOn(level.getBlockState(pos.below()))).ifPresent(crop -> {
                sticks.clear();
                popResource(level, pos, new ItemStack(crop.seed()));
            });
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks) {
            sticks.crop().ifPresent(crop -> popResource(level, pos, new ItemStack(crop.seed())));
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
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
