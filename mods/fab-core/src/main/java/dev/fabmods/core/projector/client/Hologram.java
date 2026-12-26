package dev.fabmods.core.projector.client;

import dev.fabmods.core.anchor.AnchorExtensions;
import dev.fabmods.core.multiblock.ConnectedCasingBlock;
import dev.fabmods.core.multiblock.Hatches;
import dev.fabmods.core.projector.LayerMode;
import dev.fabmods.core.projector.ProjectorShape;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;

/**
 * The hologram a player has placed (or is about to place): a machine's shape, the layers that show, and where in
 * the world its controller stands, turned so that it faces the right way. Client only.
 */
final class Hologram {
    final ProjectorShape shape;
    LayerMode mode;
    int layer;
    @Nullable
    private BlockPos controllerPos;
    private Rotation rotation = Rotation.NONE;
    private Direction wantedFacing = Direction.NORTH;
    /** Creative Build: the click builds the whole machine instead of showing a hologram. */
    final boolean creative;

    Hologram(ProjectorShape shape, LayerMode mode, int layer, boolean creative) {
        this.shape = shape;
        this.creative = creative;
        this.mode = mode;
        this.layer = Math.max(0, Math.min(layer, shape.height() - 1));
    }

    /** Whether the player still has to click a block to put it into the world. */
    boolean isPlacing() {
        return controllerPos == null;
    }

    /**
     * Puts the hologram into the world after a click on {@code clicked}. On the machine's own controller the hologram
     * takes its place and its facing. On any other block the controller goes to the block next to the clicked face,
     * facing the player, and the lowest layer rests at that height.
     */
    void place(Level level, BlockPos clicked, Direction face, Player player) {
        BlockState state = level.getBlockState(clicked);
        Direction wanted;
        if (state.getBlock() == shape.definition().block()) {
            controllerPos = clicked;
            DirectionProperty property = shape.definition().blockProperties().rotationState().property.orElse(null);
            wanted = property != null && state.hasProperty(property) ? state.getValue(property) : shape.facing();
        } else {
            BlockPos next = clicked.relative(face);
            controllerPos = next.above(shape.controller().y());
            wanted = player.getDirection().getOpposite();
            if (face.getAxis().isVertical() && face == Direction.DOWN) {
                controllerPos = next.below(shape.height() - 1 - shape.controller().y());
            }
        }
        wantedFacing = wanted;
        rotation = shape.rotationFor(wanted);
    }

    BlockPos controllerPos() {
        return controllerPos;
    }

    /** The way the controller faces once placed. */
    Direction wantedFacing() {
        return wantedFacing;
    }

    /** The first and the last layer that show. */
    int[] range() {
        return switch (mode) {
            case ALL -> new int[] {0, shape.height() - 1};
            case UP_TO -> new int[] {0, layer};
            case ONLY -> new int[] {layer, layer};
        };
    }

    void stepLayer(int delta) {
        layer = Math.max(0, Math.min(shape.height() - 1, layer + delta));
        if (mode == LayerMode.ALL) {
            mode = LayerMode.UP_TO;
        }
    }

    /** Where a cell of the shape is in the world. Only call once the hologram is placed. */
    BlockPos worldPos(ProjectorShape.Cell cell) {
        return shape.worldPos(cell, controllerPos, rotation);
    }

    BlockState worldState(ProjectorShape.Cell cell) {
        return cell.state().rotate(rotation);
    }

    /** One block the hologram still wants: a missing one (shown as a ghost) or a wrong one (outlined in red). */
    record Missing(BlockPos pos, BlockState state, boolean wrong) {
    }

    /** The cells of the shown layers that do not yet stand in the world. */
    List<Missing> missing(Level level) {
        int[] range = range();
        List<Missing> result = new ArrayList<>();
        for (ProjectorShape.Cell cell : shape.layers(range[0], range[1])) {
            BlockPos pos = worldPos(cell);
            BlockState there = level.getBlockState(pos);
            BlockState wanted = worldState(cell);
            if (matches(there, wanted)) {
                continue;
            }
            result.add(new Missing(pos, wanted, !there.isAir()));
        }
        return result;
    }

    /** Whether all blocks of the machine stand. */
    boolean isComplete(Level level) {
        for (ProjectorShape.Cell cell : shape.cells()) {
            if (!matches(level.getBlockState(worldPos(cell)), worldState(cell))) {
                return false;
            }
        }
        return true;
    }

    /** The same block, or a hatch in the place of a casing (hatches may take the casings' places). */
    private static boolean matches(BlockState there, BlockState wanted) {
        if (there.getBlock() == wanted.getBlock() || AnchorExtensions.interchangeable(there, wanted)) {
            return true;
        }
        return wanted.getBlock() instanceof ConnectedCasingBlock
                && Hatches.get(BuiltInRegistries.BLOCK.getKey(there.getBlock())) != null;
    }
}
