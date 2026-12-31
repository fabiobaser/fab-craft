package dev.fabmods.core.projector;

import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/**
 * Machines side by side in front of a viewer, for testing: their fronts are in one line and face the viewer, and their
 * lowest layers are at one height. A multiblock is built whole, any other block stands alone. Server side.
 */
public final class MachineRow {
    /** Free blocks between two machines, so that they share no block and one can walk between them. */
    private static final int GAP = 3;
    /** Free blocks between the viewer and the fronts. */
    private static final int DISTANCE = 3;
    private static final String TAG = "machines/stage_";

    /** One machine: the position of its controller and all its blocks. {@code shape} is null for a single block. */
    public record Entry(Block block, @Nullable ProjectorShape shape, BlockPos pos, BoundingBox box) {
    }

    private final List<Entry> entries = new ArrayList<>();
    private final List<Block> skipped = new ArrayList<>();
    private final Direction front;
    private BoundingBox box;

    private MachineRow(Direction front) {
        this.front = front;
    }

    /** The machines of a stage, in the order of the block tag {@code fabcore:machines/stage_<stage>}. */
    public static List<Block> machines(int stage) {
        TagKey<Block> tag = TagKey.create(Registries.BLOCK, FabCore.id(TAG + stage));
        return BuiltInRegistries.BLOCK.getTag(tag).map(set -> set.stream().map(Holder::value).toList()).orElse(List.of());
    }

    /** The stages that have machines. */
    public static List<Integer> stages() {
        return BuiltInRegistries.BLOCK.getTags().filter(tag -> tag.getSecond().size() > 0)
                .map(tag -> tag.getFirst().location())
                .filter(id -> id.getNamespace().equals(FabCore.MOD_ID) && id.getPath().matches(TAG + "[1-9]\\d{0,3}"))
                .map(id -> Integer.parseInt(id.getPath().substring(TAG.length()))).sorted().toList();
    }

    /** Plans the row for a viewer at {@code viewer} who looks to {@code view}, from left to right and centred. Builds nothing. */
    public static MachineRow of(List<Block> machines, BlockPos viewer, Direction view) {
        MachineRow row = new MachineRow(view.getOpposite());
        List<Entry> atOrigin = new ArrayList<>();
        int width = -GAP;
        for (Block block : machines) {
            Entry entry = row.atOrigin(block);
            if (entry == null) {
                row.skipped.add(block);
                continue;
            }
            atOrigin.add(entry);
            width += size(entry.box(), view.getClockWise()) + GAP;
        }
        Direction right = view.getClockWise();
        int next = -(width / 2);
        for (Entry entry : atOrigin) {
            BoundingBox box = entry.box();
            BlockPos offset = viewer.relative(right, next - min(box, right)).relative(view, DISTANCE + 1 - min(box, view))
                    .above(-box.minY());
            BoundingBox moved = box.moved(offset.getX(), offset.getY(), offset.getZ());
            row.entries.add(new Entry(entry.block(), entry.shape(), offset, moved));
            row.box = row.box == null ? new BoundingBox(moved.minX(), moved.minY(), moved.minZ(), moved.maxX(), moved.maxY(), moved.maxZ())
                    : row.box.encapsulate(moved);
            next += size(box, right) + GAP;
        }
        return row;
    }

    /** The machine with its controller at 0, 0, 0; null if it is a multiblock whose shape cannot be read. */
    @Nullable
    private Entry atOrigin(Block block) {
        if (!(MBDRegistries.MACHINE_DEFINITIONS.get(BuiltInRegistries.BLOCK.getKey(block)) instanceof MultiblockMachineDefinition definition)) {
            return new Entry(block, null, BlockPos.ZERO, new BoundingBox(BlockPos.ZERO));
        }
        ProjectorShape shape = ProjectorShape.of(definition);
        if (shape == null) {
            return null;
        }
        Rotation rotation = shape.rotationFor(front);
        BoundingBox box = BoundingBox.encapsulatingPositions(
                shape.cells().stream().map(cell -> shape.worldPos(cell, BlockPos.ZERO, rotation)).toList()).orElseThrow();
        return new Entry(block, shape, BlockPos.ZERO, box);
    }

    /** The smallest coordinate of the box when it is counted along {@code direction}. */
    private static int min(BoundingBox box, Direction direction) {
        boolean x = direction.getAxis() == Direction.Axis.X;
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? (x ? box.minX() : box.minZ())
                : -(x ? box.maxX() : box.maxZ());
    }

    private static int size(BoundingBox box, Direction direction) {
        return direction.getAxis() == Direction.Axis.X ? box.getXSpan() : box.getZSpan();
    }

    public boolean insideWorld(ServerLevel level) {
        return box == null || !level.isOutsideBuildHeight(box.minY()) && !level.isOutsideBuildHeight(box.maxY());
    }

    /** A block that is in the way of a machine, or null. Grass, snow and the like are not; liquids are. */
    @Nullable
    public BlockPos firstBlocked(ServerLevel level) {
        for (Entry entry : entries) {
            BoundingBox b = entry.box();
            for (BlockPos pos : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                BlockState state = level.getBlockState(pos);
                if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) {
                    return pos.immutable();
                }
            }
        }
        return null;
    }

    /** Builds all machines. {@code player} becomes the one who placed them. */
    public void build(ServerLevel level, @Nullable ServerPlayer player) {
        for (Entry entry : entries) {
            if (entry.shape() != null) {
                MachineBuilder.build(level, entry.shape(), entry.pos(), front, player);
                continue;
            }
            BlockState state = entry.block().defaultBlockState();
            if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, front);
            }
            level.setBlock(entry.pos(), state, Block.UPDATE_ALL);
        }
    }

    public List<Entry> entries() {
        return entries;
    }

    /** Multiblocks without a readable shape, which the row leaves out. */
    public List<Block> skipped() {
        return skipped;
    }

    public int size() {
        return entries.size();
    }

    /** Blocks from the left end to the right end, seen by the viewer. */
    public int width() {
        return box == null ? 0 : size(box, front.getClockWise());
    }

    public int depth() {
        return box == null ? 0 : size(box, front);
    }

    public int height() {
        return box == null ? 0 : box.getYSpan();
    }
}
