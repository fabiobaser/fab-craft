package dev.fabmods.core.anchor;

import com.mojang.serialization.MapCodec;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.advancement.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A capsule the ship dropped. A column of smoke that is seen from afar stands over it until someone opens it. It holds
 * nine stacks, no explosion breaks it, and broken it leaves only its contents.
 */
public class SupplyCapsuleBlock extends BaseEntityBlock {
    public static final BooleanProperty SMOKING = BlockStateProperties.LIT;
    private static final MapCodec<SupplyCapsuleBlock> CODEC = simpleCodec(SupplyCapsuleBlock::new);
    /** Height of the smoke column in blocks. */
    private static final int COLUMN = 48;

    public SupplyCapsuleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SMOKING, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SMOKING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SupplyCapsuleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() && state.getValue(SMOKING)
                ? createTickerHelper(type, ModContent.SUPPLY_CAPSULE_ENTITY.get(), SupplyCapsuleBlock::smoke) : null;
    }

    /** Client: the particles are forced, so they show beyond the usual 32 blocks. */
    private static void smoke(Level level, BlockPos pos, BlockState state, SupplyCapsuleBlockEntity capsule) {
        RandomSource random = level.random;
        if (level.getGameTime() % 4 == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, pos.getX() + 0.5 + random.nextGaussian() * 0.2,
                    pos.getY() + 1 + random.nextInt(COLUMN), pos.getZ() + 0.5 + random.nextGaussian() * 0.2, 0, 0.07, 0);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof SupplyCapsuleBlockEntity capsule) {
            player.openMenu(capsule);
            opened(server, pos, state);
            if (player instanceof ServerPlayer finder) {
                ModTriggers.CAPSULE_OPENED.get().trigger(finder);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Somebody has found it: the smoke ends, and the Anchor strikes it off its list. */
    static void opened(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(SMOKING)) {
            level.setBlockAndUpdate(pos, state.setValue(SMOKING, false));
        }
        CapsuleRecords.opened(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        Containers.dropContentsOnDestroy(state, now, level, pos);
        if (!state.is(now.getBlock()) && level instanceof ServerLevel server) {
            CapsuleRecords.opened(server, pos);
        }
        super.onRemove(state, level, pos, now, moved);
    }
}
