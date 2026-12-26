package dev.fabmods.core.projector;

import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.mbd2.api.pattern.MultiblockShapeInfo;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import com.lowdragmc.mbd2.utils.ControllerBlockInfo;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.anchor.AnchorExtensions;
import dev.fabmods.core.anchor.OrbitalAnchor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;

/**
 * The blocks of one Fab Core multiblock, as the Machine Projector shows them: the first shape of the machine's
 * Multiblocked2 definition, with the controller as a block that faces the way the shape says.
 *
 * <p>Coordinates are those of the shape, moved so that the lowest layer is {@code y = 0}.
 */
public final class ProjectorShape {
    /** One block of the structure. */
    public record Cell(int x, int y, int z, BlockState state) {
    }

    private final MultiblockMachineDefinition definition;
    private final List<Cell> cells;
    private final int width;
    private final int height;
    private final int depth;
    private final Cell controller;
    private final Direction facing;
    private final int stage;
    /** Phase of the Orbital Anchor whose blocks are in this shape too, or 0, and the index of its first cell of an extension. */
    private int phase;
    private int extensionStart;

    private ProjectorShape(MultiblockMachineDefinition definition, List<Cell> cells, int width, int height, int depth,
            Cell controller, Direction facing, int stage) {
        this.definition = definition;
        this.cells = cells;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.controller = controller;
        this.facing = facing;
        this.stage = stage;
    }

    /** Every Fab Core multiblock whose shape can be read, by stage and then name. */
    public static List<ProjectorShape> all() {
        List<ProjectorShape> shapes = new ArrayList<>();
        for (var definition : MBDRegistries.MACHINE_DEFINITIONS) {
            if (definition instanceof MultiblockMachineDefinition multiblock
                    && multiblock.id().getNamespace().equals(FabCore.MOD_ID)) {
                ProjectorShape shape = of(multiblock);
                if (shape != null) {
                    shapes.add(shape);
                    if (multiblock.id().equals(OrbitalAnchor.ID)) {
                        for (int phase = 2; phase <= AnchorExtensions.all().size() + 1; phase++) {
                            shapes.add(shape.extended(phase));
                        }
                    }
                }
            }
        }
        shapes.sort(Comparator.comparingInt(ProjectorShape::stage).thenComparing(shape -> shape.name().getString()));
        return shapes;
    }

    /** The shape of a machine; {@code null} if its definition has none, or it has no controller. */
    @Nullable
    public static ProjectorShape of(MultiblockMachineDefinition definition) {
        MultiblockShapeInfo[] infos;
        try {
            infos = definition.shapeInfoFactory().apply(definition);
        } catch (RuntimeException e) {
            FabCore.LOGGER.warn("The shape of {} could not be read", definition.id(), e);
            return null;
        }
        if (infos == null || infos.length == 0) {
            return null;
        }
        BlockInfo[][][] blocks = infos[0].getBlocks();
        int minY = Integer.MAX_VALUE;
        int maxX = 0;
        int maxY = 0;
        int maxZ = 0;
        List<Cell> cells = new ArrayList<>();
        Cell controller = null;
        Direction facing = Direction.NORTH;
        for (int x = 0; x < blocks.length; x++) {
            for (int y = 0; y < blocks[x].length; y++) {
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) {
                        continue;
                    }
                    BlockState state = info instanceof ControllerBlockInfo controllerInfo
                            ? controllerState(definition, controllerInfo.getFacing()) : info.getBlockState();
                    if (state == null || state.isAir()) {
                        continue;
                    }
                    // MBD2 marks the controller with a ControllerBlockInfo in editor shapes, but a shape read from a
                    // definition file holds the controller's own block state.
                    boolean isController = info instanceof ControllerBlockInfo || state.getBlock() == definition.block();
                    Cell cell = new Cell(x, y, z, state);
                    cells.add(cell);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                    maxZ = Math.max(maxZ, z);
                    if (isController) {
                        controller = cell;
                        Direction direction = facingOf(definition, state);
                        facing = direction == null || direction.getAxis().isVertical() ? Direction.NORTH : direction;
                    }
                }
            }
        }
        if (controller == null || cells.isEmpty()) {
            return null;
        }
        // Move the lowest layer to y = 0, and the lowest x and z to 0, so that sizes and layers count from 0.
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        for (Cell cell : cells) {
            minX = Math.min(minX, cell.x());
            minZ = Math.min(minZ, cell.z());
        }
        List<Cell> moved = new ArrayList<>(cells.size());
        Cell movedController = null;
        for (Cell cell : cells) {
            Cell next = new Cell(cell.x() - minX, cell.y() - minY, cell.z() - minZ, cell.state());
            moved.add(next);
            if (cell == controller) {
                movedController = next;
            }
        }
        return new ProjectorShape(definition, moved, maxX - minX + 1, maxY - minY + 1, maxZ - minZ + 1,
                movedController, facing, stageOf(moved));
    }

    /** The Orbital Anchor as it stands in {@code phase} (2 to 4): this shape and the blocks the phases up to it add. */
    public ProjectorShape extended(int phase) {
        List<Cell> all = new ArrayList<>(cells);
        Rotation rotation = Rotation.NONE;
        while (rotation.rotate(Direction.NORTH) != facing && rotation != Rotation.COUNTERCLOCKWISE_90) {
            rotation = rotation.getRotated(Rotation.CLOCKWISE_90);
        }
        for (AnchorExtensions.Extension extension : AnchorExtensions.all().subList(0, phase - 1)) {
            for (AnchorExtensions.Group group : extension.groups()) {
                for (BlockPos cell : group.blocks().isEmpty() ? List.<BlockPos>of() : group.cells()) {
                    BlockPos p = cell.rotate(rotation);
                    all.add(new Cell(controller.x() + p.getX(), controller.y() + p.getY(), controller.z() + p.getZ(),
                            group.blocks().getFirst().defaultBlockState()));
                }
            }
        }
        // the landing pad may lie on any side of the plate
        int minX = all.stream().mapToInt(Cell::x).min().orElse(0);
        int minZ = all.stream().mapToInt(Cell::z).min().orElse(0);
        List<Cell> moved = all.stream().map(c -> new Cell(c.x() - minX, c.y(), c.z() - minZ, c.state())).toList();
        ProjectorShape shape = new ProjectorShape(definition, moved, moved.stream().mapToInt(Cell::x).max().orElse(0) + 1,
                moved.stream().mapToInt(Cell::y).max().orElse(0) + 1, moved.stream().mapToInt(Cell::z).max().orElse(0) + 1,
                moved.get(cells.indexOf(controller)), facing, stageOf(moved));
        shape.phase = phase;
        shape.extensionStart = cells.size();
        return shape;
    }

    /** The cells the extensions of the Orbital Anchor add; empty for every other shape. */
    public List<Cell> extension() {
        return phase == 0 ? List.of() : cells.subList(extensionStart, cells.size());
    }

    @Nullable
    private static Direction facingOf(MultiblockMachineDefinition definition, BlockState state) {
        DirectionProperty property = definition.blockProperties().rotationState().property.orElse(null);
        return property != null && state.hasProperty(property) ? state.getValue(property) : null;
    }

    private static BlockState controllerState(MultiblockMachineDefinition definition, @Nullable Direction facing) {
        BlockState state = definition.block().defaultBlockState();
        DirectionProperty property = definition.blockProperties().rotationState().property.orElse(null);
        if (facing != null && property != null && property.getPossibleValues().contains(facing)) {
            state = state.setValue(property, facing);
        }
        return state;
    }

    /** The stage from the casing the machine is built of: riveted iron is stage 4 up to titanium, stage 7; 0 if none. */
    private static int stageOf(List<Cell> cells) {
        int stage = 0;
        for (Cell cell : cells) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(cell.state().getBlock());
            if (id.getNamespace().equals(FabCore.MOD_ID)) {
                stage = Math.max(stage, switch (id.getPath()) {
                    case "riveted_iron_casing" -> 4;
                    case "steel_casing" -> 5;
                    case "aluminium_casing" -> 6;
                    case "titanium_casing" -> 7;
                    default -> 0;
                });
            }
        }
        return stage;
    }

    public MultiblockMachineDefinition definition() {
        return definition;
    }

    /** The machine's ID, for a later phase of the Orbital Anchor with {@code /<phase>} behind it. */
    public ResourceLocation id() {
        return phase == 0 ? definition.id() : definition.id().withSuffix("/" + phase);
    }

    public Component name() {
        Component name = Component.translatable(definition.getDescriptionId());
        return phase == 0 ? name : Component.translatable("fabcore.projector.phase", name, phase);
    }

    public List<Cell> cells() {
        return cells;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int depth() {
        return depth;
    }

    /** The controller's cell. */
    public Cell controller() {
        return controller;
    }

    /** The way the controller faces in the shape. */
    public Direction facing() {
        return facing;
    }

    /** 4 to 7 for the machines of the casing stages, 0 for the others. */
    public int stage() {
        return stage;
    }

    /** The turn that makes the controller, which faces {@link #facing()} in the shape, face {@code wanted}. */
    public Rotation rotationFor(Direction wanted) {
        Rotation rotation = Rotation.NONE;
        for (int i = 0; i < 4 && rotation.rotate(facing) != wanted; i++) {
            rotation = rotation.getRotated(Rotation.CLOCKWISE_90);
        }
        return rotation;
    }

    /** Where a cell is in the world when the controller stands at {@code controllerPos} and the shape is turned by {@code rotation}. */
    public BlockPos worldPos(Cell cell, BlockPos controllerPos, Rotation rotation) {
        BlockPos offset = new BlockPos(cell.x() - controller.x(), 0, cell.z() - controller.z()).rotate(rotation);
        return controllerPos.offset(offset.getX(), cell.y() - controller.y(), offset.getZ());
    }

    /** The cells of the layers {@code from} to {@code to}, both included. */
    public List<Cell> layers(int from, int to) {
        List<Cell> result = new ArrayList<>();
        for (Cell cell : cells) {
            if (cell.y() >= from && cell.y() <= to) {
                result.add(cell);
            }
        }
        return result;
    }

    /** How many of each block the layers {@code from} to {@code to} need, most first. */
    public Map<ItemStack, Integer> materials(int from, int to) {
        Map<Block, Integer> counts = new LinkedHashMap<>();
        for (Cell cell : layers(from, to)) {
            counts.merge(cell.state().getBlock(), 1, Integer::sum);
        }
        Map<ItemStack, Integer> result = new LinkedHashMap<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<Block, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    ItemStack stack = entry.getKey() == definition.block() ? definition.asStack() : new ItemStack(entry.getKey());
                    result.put(stack, entry.getValue());
                });
        return result;
    }
}
