package dev.fabmods.crops.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The look of a crop that has no plant block in vanilla or another mod, such as the Rubber Dandelion. It is not placed
 * in the world and has no item: a crop file names it as its {@code plant}, and the crop sticks draw its model in four
 * stages from its {@code age}.
 */
public class PlantModelBlock extends Block {
    public static final MapCodec<PlantModelBlock> CODEC = simpleCodec(PlantModelBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    public PlantModelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
