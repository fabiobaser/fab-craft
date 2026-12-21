package dev.fabmods.core.compat.mdg;

import com.jambonbeurre78.mdg.exhaust.ExhaustConnectable;
import dev.fabmods.core.multiblock.ExhaustPortBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** The Exhaust Port with Mekanism Diesel Generators: its exhaust pipes and stacks join the port from above. */
public class MdgExhaustPortBlock extends ExhaustPortBlock implements ExhaustConnectable {
    public MdgExhaustPortBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connectsExhaust(BlockGetter level, BlockPos pos, BlockState state, Direction side) {
        return side == Direction.UP;
    }
}
