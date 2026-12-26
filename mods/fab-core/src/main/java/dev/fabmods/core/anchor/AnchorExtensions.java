package dev.fabmods.core.anchor;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.multiblock.FormedCasings;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The blocks phases 2 to 4 add to the Orbital Anchor. Multiblocked2 knows only the structure of the first phase; these
 * are checked here, once a second. So an Anchor that is not extended yet, or has lost a block of an extension, stays
 * formed: it only does not charge the phase that needs the blocks, and can still call capsules.
 *
 * <p>The positions are in {@code assets/fabcore/orbital_anchor/extensions.json}, written by {@code orbital_anchor.py}
 * of the skill new-multiblock, from the controller and for a controller that faces north. It is read from the jar, as
 * both sides need it (the Machine Projector on the client).
 */
public final class AnchorExtensions {
    private static final String FILE = "/assets/fabcore/orbital_anchor/extensions.json";
    private static final int CHECK_INTERVAL = 20;

    /** Positions that take any of {@code blocks}; the first is the one to show. */
    public record Group(List<Block> blocks, List<BlockPos> cells) {
    }

    public record Extension(String name, List<Group> groups) {
    }

    /**
     * What stands in the world.
     *
     * @param built   how many extensions are complete, counted from the first
     * @param missing blocks the next one still misses, and the lowest of them; 0 if all are built
     */
    public record Check(int built, int missing, @Nullable BlockPos next, @Nullable Block block, long time) {
    }

    private record Data(BlockPos pad, List<Extension> extensions) {
    }

    private static Data data;
    private static final Map<MBDMultiblockMachine, Check> CHECKS = new WeakHashMap<>();

    private AnchorExtensions() {
    }

    private static synchronized Data data() {
        if (data == null) {
            data = read();
        }
        return data;
    }

    private static Data read() {
        try (var stream = Objects.requireNonNull(AnchorExtensions.class.getResourceAsStream(FILE), FILE);
             Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            List<Extension> extensions = new ArrayList<>();
            for (JsonElement e : json.getAsJsonArray("extensions")) {
                List<Group> groups = new ArrayList<>();
                for (JsonElement g : e.getAsJsonObject().getAsJsonArray("groups")) {
                    List<Block> blocks = new ArrayList<>();
                    for (JsonElement id : g.getAsJsonObject().getAsJsonArray("blocks")) {
                        // a block of a missing mod is left out
                        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id.getAsString())).ifPresent(blocks::add);
                    }
                    List<BlockPos> cells = new ArrayList<>();
                    g.getAsJsonObject().getAsJsonArray("cells").forEach(c -> cells.add(pos(c.getAsJsonArray())));
                    groups.add(new Group(List.copyOf(blocks), List.copyOf(cells)));
                }
                extensions.add(new Extension(e.getAsJsonObject().get("name").getAsString(), List.copyOf(groups)));
            }
            return new Data(pos(json.getAsJsonArray("pad")), List.copyOf(extensions));
        } catch (IOException | RuntimeException e) {
            FabCore.LOGGER.error("Cannot read {}", FILE, e);
            return new Data(BlockPos.ZERO, List.of());
        }
    }

    private static BlockPos pos(JsonArray a) {
        return new BlockPos(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt());
    }

    public static List<Extension> all() {
        return data().extensions();
    }

    private static Rotation rotation(MBDMultiblockMachine controller) {
        return switch (controller.getFrontFacing().orElse(Direction.NORTH)) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    /** The middle of the landing pad (the block of the pad, not the one above). */
    static BlockPos pad(MBDMultiblockMachine controller) {
        return controller.getPos().offset(data().pad().rotate(rotation(controller)));
    }

    /** What stands in the world, at most a second old. Also lets the textures of the finished extensions connect. */
    public static Check check(ServerLevel level, MBDMultiblockMachine controller) {
        Check before = CHECKS.get(controller);
        long time = level.getGameTime();
        if (before != null && time - before.time() < CHECK_INTERVAL && time >= before.time()) {
            return before;
        }
        Check now = look(level, controller, before);
        CHECKS.put(controller, now);
        if (now.built() != (before == null ? 0 : before.built())) {
            connect(level, controller, now.built());
        }
        return now;
    }

    /**
     * The blocks of the extensions that were complete at the last check. Multiblocked2 can form the Anchor again at any
     * time; without these positions the casings of the extensions would lose their texture until the next check.
     */
    static List<BlockPos> finished(ServerLevel level, MBDMultiblockMachine controller) {
        Check last = CHECKS.get(controller);
        return last == null ? List.of() : cells(controller, last.built());
    }

    private static List<BlockPos> cells(MBDMultiblockMachine controller, int built) {
        Rotation rotation = rotation(controller);
        List<BlockPos> positions = new ArrayList<>();
        for (Extension extension : all().subList(0, built)) {
            extension.groups().forEach(g -> g.cells().forEach(c -> positions.add(controller.getPos().offset(c.rotate(rotation)))));
        }
        return positions;
    }

    private static Check look(ServerLevel level, MBDMultiblockMachine controller, @Nullable Check before) {
        Rotation rotation = rotation(controller);
        List<Extension> extensions = all();
        for (int i = 0; i < extensions.size(); i++) {
            int missing = 0;
            BlockPos next = null;
            Block block = null;
            for (Group group : extensions.get(i).groups()) {
                for (BlockPos cell : group.cells()) {
                    BlockPos pos = controller.getPos().offset(cell.rotate(rotation));
                    if (!level.isLoaded(pos)) { // not gone, only out of sight
                        if (before != null && before.built() > i) {
                            continue;
                        }
                    } else if (group.blocks().contains(level.getBlockState(pos).getBlock())) {
                        continue;
                    }
                    missing++;
                    if (next == null || pos.getY() < next.getY()) {
                        next = pos;
                        block = group.blocks().isEmpty() ? null : group.blocks().getFirst();
                    }
                }
            }
            if (missing > 0) {
                return new Check(i, missing, next, block, level.getGameTime());
            }
        }
        return new Check(extensions.size(), 0, null, null, level.getGameTime());
    }

    private static void connect(ServerLevel level, MBDMultiblockMachine controller, int built) {
        List<BlockPos> positions = new ArrayList<>(controller.getMultiblockState().getCache());
        positions.addAll(cells(controller, built));
        FormedCasings.formed(level, controller.getPos(), positions);
    }

    /** Whether the structure takes {@code there} where the plan shows {@code wanted}: copper of any age, girders or bars. */
    public static boolean interchangeable(BlockState there, BlockState wanted) {
        return all().stream().flatMap(e -> e.groups().stream())
                .anyMatch(g -> g.blocks().contains(there.getBlock()) && g.blocks().contains(wanted.getBlock()));
    }
}
