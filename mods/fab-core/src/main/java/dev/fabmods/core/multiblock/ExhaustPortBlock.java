package dev.fabmods.core.multiblock;

import net.minecraft.world.level.block.Block;

/**
 * The Exhaust Port: a block in the top layer of a burning machine's pattern, where its fumes leave. With Mekanism
 * Diesel Generators, its exhaust pipes and stacks join the port from above (see {@link Exhaust}); the block that is
 * registered then is a subclass in {@code compat/mdg}.
 */
public class ExhaustPortBlock extends Block {
    public ExhaustPortBlock(Properties properties) {
        super(properties);
    }
}
