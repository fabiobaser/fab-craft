package dev.fabmods.crops.analyzer;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.block.CropSticksBlock;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The crossed crop sticks that a player picked on the Crop Analyzer as the place of the child. They are the last of the
 * selection, after the two parents, and decide the soil of the forecast.
 */
public final class BreedingSticks {
    private BreedingSticks() {}

    public static Optional<GlobalPos> of(ItemStack analyzer) {
        return Optional.ofNullable(analyzer.get(ModContent.BREEDING_STICKS));
    }

    /** The crossed sticks selected on the analyzer in one of the player's hands. */
    public static Optional<GlobalPos> heldBy(Player player) {
        return AnalyzerItem.heldBy(player).flatMap(BreedingSticks::of);
    }

    public static boolean isAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof CropSticksBlock && state.getValue(CropSticksBlock.CROSSED);
    }

    /** Whether the sticks are gone. Unknown, and so false, if they are in another dimension or not loaded. */
    static boolean isGone(Level level, GlobalPos pos) {
        return pos.dimension() == level.dimension() && level.isLoaded(pos.pos()) && !isAt(level, pos.pos());
    }

    /** The soil below the crossed sticks. Empty if they are gone, in another dimension or not loaded. */
    public static Optional<BlockState> soil(Level level, GlobalPos pos) {
        if (pos.dimension() != level.dimension() || !level.isLoaded(pos.pos()) || !isAt(level, pos.pos())) {
            return Optional.empty();
        }
        return Optional.of(level.getBlockState(pos.pos().below()));
    }
}
