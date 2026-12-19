package dev.fabmods.core.multiblock;

import dev.fabmods.core.FabCore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A casing of the machines from stage 4 on. While it is part of a formed Multiblocked2 structure, {@link FormedCasings}
 * sets {@link #FORMED}, and the model of that state ({@code ConnectedCasingModel}) joins the textures of neighbouring
 * formed casings of the same kind: the frame is drawn only around the whole casing area.
 *
 * <p>A formed casing also joins blocks in the block tag {@code fabcore:casing_connects/<casing>}, such as the hatches of
 * its stage, so the frame does not go round them.
 *
 * <p>Multiblocked2 predicates for this block must take both states (the generator writes both into the predicate).
 */
public class ConnectedCasingBlock extends Block {
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    private TagKey<Block> connectsTo;

    public ConnectedCasingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FORMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED);
    }

    /** The block tag of the blocks this casing joins besides itself: {@code fabcore:casing_connects/<casing>}. */
    public TagKey<Block> connectsTo() {
        if (connectsTo == null) {
            connectsTo = TagKey.create(Registries.BLOCK, FabCore.id("casing_connects/" + BuiltInRegistries.BLOCK.getKey(this).getPath()));
        }
        return connectsTo;
    }

    /**
     * Whether a formed casing joins its texture to a neighbour: a formed casing of the same block, or a block in its
     * {@link #connectsTo()} tag.
     */
    public static boolean connects(BlockState state, BlockState neighbour) {
        if (!(state.getBlock() instanceof ConnectedCasingBlock casing) || !state.getOptionalValue(FORMED).orElse(false)) {
            return false;
        }
        return neighbour.is(casing) ? neighbour.getOptionalValue(FORMED).orElse(false) : neighbour.is(casing.connectsTo());
    }
}
