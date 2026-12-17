package dev.fabmods.crops.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Weeds are not placed in the world. This block only gives them their model, in three stages, and their drops: its loot
 * table is what a hoe or breaking the crop sticks gives.
 */
public class WeedsBlock extends Block {
    public static final MapCodec<WeedsBlock> CODEC = simpleCodec(WeedsBlock::new);
    public static final int MAX_AGE = 2;
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);

    public WeedsBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    public BlockState withAge(int age) {
        return defaultBlockState().setValue(AGE, age);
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
