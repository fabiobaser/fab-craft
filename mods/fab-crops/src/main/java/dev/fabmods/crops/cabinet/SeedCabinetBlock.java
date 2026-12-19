package dev.fabmods.crops.cabinet;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * The Seed Cabinet: 3 blocks wide, 2 high and 1 deep. It is placed as a whole, like a bed, and breaking one part breaks
 * all of it. The middle bottom part is the controller: it holds the seeds and draws the model of the whole cabinet. The
 * other parts are invisible.
 */
public class SeedCabinetBlock extends BaseEntityBlock {
    public static final MapCodec<SeedCabinetBlock> CODEC = simpleCodec(SeedCabinetBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    /** A place in the cabinet, as seen from the front. */
    public enum Part implements StringRepresentable {
        LEFT_BOTTOM("left_bottom", 1, 0),
        CENTER_BOTTOM("center_bottom", 0, 0),
        RIGHT_BOTTOM("right_bottom", -1, 0),
        LEFT_TOP("left_top", 1, 1),
        CENTER_TOP("center_top", 0, 1),
        RIGHT_TOP("right_top", -1, 1);

        public static final Part CONTROLLER = CENTER_BOTTOM;

        private final String name;
        /** Blocks from the controller towards the left of the front, which is clockwise from the facing. */
        private final int left;
        private final int up;

        Part(String name, int left, int up) {
            this.name = name;
            this.left = left;
            this.up = up;
        }

        /** Where this part is, for a cabinet with the controller at {@code controller}. */
        public BlockPos at(BlockPos controller, Direction facing) {
            return controller.relative(facing.getClockWise(), left).above(up);
        }

        /** Where the controller is, if this part is at {@code pos}. */
        public BlockPos controllerFrom(BlockPos pos, Direction facing) {
            return pos.relative(facing.getClockWise(), -left).below(up);
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public SeedCabinetBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, Part.CONTROLLER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    public static BlockPos controllerPos(BlockState state, BlockPos pos) {
        return state.getValue(PART).controllerFrom(pos, state.getValue(FACING));
    }

    /** The controller of the cabinet that this part belongs to. */
    public static Optional<SeedCabinetBlockEntity> controller(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(controllerPos(state, pos)) instanceof SeedCabinetBlockEntity cabinet
                ? Optional.of(cabinet)
                : Optional.empty();
    }

    /** The places of all parts, if the controller is at {@code controller}. */
    public static List<BlockPos> partPositions(BlockPos controller, Direction facing) {
        return List.of(Part.values()).stream().map(part -> part.at(controller, facing)).toList();
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        for (BlockPos pos : partPositions(context.getClickedPos(), facing)) {
            if (level.isOutsideBuildHeight(pos)
                    || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.getBlockState(pos).canBeReplaced(context)) {
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            placeOtherParts(level, pos, state.getValue(FACING));
        }
    }

    /** Places the parts around a controller that is already there. */
    public void placeOtherParts(Level level, BlockPos controller, Direction facing) {
        for (Part part : Part.values()) {
            if (part != Part.CONTROLLER) {
                BlockState partState = defaultBlockState().setValue(FACING, facing).setValue(PART, part);
                level.setBlock(part.at(controller, facing), partState, Block.UPDATE_ALL);
            }
        }
    }

    /** A part whose neighbour in the cabinet is gone disappears too, so that the cabinet is always whole. */
    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        Direction facing = state.getValue(FACING);
        BlockPos controller = controllerPos(state, pos);
        for (Part part : Part.values()) {
            if (part.at(controller, facing).equals(neighborPos)) {
                boolean fits = neighborState.is(this)
                        && neighborState.getValue(FACING) == facing
                        && neighborState.getValue(PART) == part;
                return fits ? state : Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            controller(level, pos, state).ifPresent(cabinet -> {
                // Like a shulker box: in creative mode only a cabinet with seeds drops.
                if (player.isCreative() && cabinet.storage().isEmpty()) {
                    cabinet.setDropsItem(false);
                }
                BlockPos controllerPos = cabinet.getBlockPos();
                if (!controllerPos.equals(pos)) {
                    level.destroyBlock(controllerPos, false, player);
                }
            });
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** The controller drops the cabinet with its seeds, however it is removed. The parts have no loot. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())
                && state.getValue(PART) == Part.CONTROLLER
                && level.getBlockEntity(pos) instanceof SeedCabinetBlockEntity cabinet
                && cabinet.dropsItem()) {
            popResource(level, pos, cabinet.toItem());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        Optional<SeedCabinetBlockEntity> cabinet = controller(level, pos, state);
        if (cabinet.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(cabinet.get(), buffer -> buffer.writeBlockPos(cabinet.get().getBlockPos()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == Part.CONTROLLER ? new SeedCabinetBlockEntity(pos, state) : null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART) == Part.CONTROLLER ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
