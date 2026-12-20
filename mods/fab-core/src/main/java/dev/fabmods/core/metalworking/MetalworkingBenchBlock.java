package dev.fabmods.core.metalworking;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Metalworking Bench: makes metal parts by hand. It has no block entity and no item capability, so hoppers, pipes,
 * funnels and AE2 cannot reach it; only a player at its screen can make parts.
 */
public class MetalworkingBenchBlock extends Block {
    public static final MapCodec<MetalworkingBenchBlock> CODEC = simpleCodec(MetalworkingBenchBlock::new);
    private static final Component TITLE = Component.translatable("container.fabcore.metalworking_bench");

    public MetalworkingBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        player.openMenu(state.getMenuProvider(level, pos));
        return InteractionResult.CONSUME;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inventory, player) ->
                new MetalworkingMenu(id, inventory, ContainerLevelAccess.create(level, pos)), TITLE);
    }
}
