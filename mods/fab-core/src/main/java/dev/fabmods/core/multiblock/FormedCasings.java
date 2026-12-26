package dev.fabmods.core.multiblock;

import com.lowdragmc.mbd2.api.machine.IMultiController;
import com.lowdragmc.mbd2.api.pattern.MultiblockState;
import com.lowdragmc.mbd2.api.pattern.MultiblockWorldSavedData;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureFormedEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureInvalidEvent;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Sets {@link ConnectedCasingBlock#FORMED} on the casings of a Multiblocked2 structure while it is formed, so that their
 * textures connect, and clears it when the structure breaks.
 *
 * <p>Multiblocked2 checks and forms a structure again whenever the state of one of its blocks changes, even if the block
 * stays the same. {@link #setQuietly} changes a state without that. A casing that two formed structures share stays
 * formed until both are broken.
 */
public final class FormedCasings {
    /** Positions of each formed structure, by level and controller position. */
    private static final Map<Level, Map<BlockPos, LongSet>> STRUCTURES = new WeakHashMap<>();
    /** How far the search for formed casings of a structure that was not recorded goes. */
    private static final int MAX_SEARCH = 4096;

    /** Blocks of a formed machine that Multiblocked2 does not know, by machine. */
    private static final Map<ResourceLocation, BiFunction<ServerLevel, MBDMultiblockMachine, Collection<BlockPos>>> MORE = new HashMap<>();

    private FormedCasings() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineStructureFormedEvent.class, e -> onEvent(e.getMachine(), true));
        NeoForge.EVENT_BUS.addListener(MachineStructureInvalidEvent.class, e -> onEvent(e.getMachine(), false));
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, e -> {
            if (e.getLevel() instanceof Level level) {
                STRUCTURES.remove(level);
            }
        });
    }

    /** The casings at the positions {@code more} gives connect too whenever the machine forms. Called on the server thread. */
    public static void addPositions(ResourceLocation machine, BiFunction<ServerLevel, MBDMultiblockMachine, Collection<BlockPos>> more) {
        MORE.put(machine, more);
    }

    private static void onEvent(MBDMachine machine, boolean formed) {
        if (!(machine.getLevel() instanceof ServerLevel level) || !(machine instanceof IMultiController controller)) {
            return;
        }
        // Multiblocked2 may check structures on another thread: read the positions now, change blocks on the server thread.
        BlockPos pos = machine.getPos().immutable();
        List<BlockPos> positions = List.copyOf(controller.getMultiblockState().getCache());
        level.getServer().execute(() -> {
            if (formed) {
                var more = MORE.get(machine.getDefinition().id());
                if (more != null && machine instanceof MBDMultiblockMachine multiblock) {
                    List<BlockPos> all = new ArrayList<>(positions);
                    all.addAll(more.apply(level, multiblock));
                    formed(level, pos, all);
                } else {
                    formed(level, pos, positions);
                }
            } else {
                invalid(level, pos, positions);
            }
        });
    }

    /** The structure of the controller at {@code controller} is formed of the blocks at {@code positions}. */
    public static void formed(Level level, BlockPos controller, Collection<BlockPos> positions) {
        LongSet now = new LongOpenHashSet();
        positions.forEach(p -> now.add(p.asLong()));
        LongSet before = structures(level).put(controller.immutable(), now);
        for (long p : now) {
            setFormed(level, BlockPos.of(p), true);
        }
        if (before != null) {  // the structure changed its shape
            for (long p : before) {
                if (!now.contains(p) && !inOtherStructure(level, controller, p)) {
                    setFormed(level, BlockPos.of(p), false);
                }
            }
        }
    }

    /**
     * The structure of the controller at {@code controller} broke. {@code lastKnown} are the positions Multiblocked2
     * still knows of it; they are used only if the structure was not recorded (formed before the server started), and
     * then the formed casings connected to them are cleared too.
     */
    public static void invalid(Level level, BlockPos controller, Collection<BlockPos> lastKnown) {
        LongSet positions = structures(level).remove(controller);
        if (positions == null) {
            positions = connectedFormedCasings(level, controller, lastKnown);
        }
        for (long p : positions) {
            if (!inOtherStructure(level, controller, p)) {
                setFormed(level, BlockPos.of(p), false);
            }
        }
    }

    private static Map<BlockPos, LongSet> structures(Level level) {
        return STRUCTURES.computeIfAbsent(level, l -> new HashMap<>());
    }

    private static boolean inOtherStructure(Level level, BlockPos controller, long pos) {
        for (Map.Entry<BlockPos, LongSet> e : structures(level).entrySet()) {
            if (!e.getKey().equals(controller) && e.getValue().contains(pos)) {
                return true;
            }
        }
        return false;
    }

    private static LongSet connectedFormedCasings(Level level, BlockPos controller, Collection<BlockPos> start) {
        LongSet found = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(start);
        for (Direction d : Direction.values()) {
            queue.add(controller.relative(d));
        }
        while (!queue.isEmpty() && found.size() < MAX_SEARCH) {
            BlockPos p = queue.poll();
            if (found.contains(p.asLong()) || inOtherStructure(level, controller, p.asLong()) || !isFormed(level.getBlockState(p))) {
                continue;
            }
            found.add(p.asLong());
            for (Direction d : Direction.values()) {
                queue.add(p.relative(d));
            }
        }
        return found;
    }

    private static boolean isFormed(BlockState state) {
        return state.getBlock() instanceof ConnectedCasingBlock && state.getValue(ConnectedCasingBlock.FORMED);
    }

    private static void setFormed(Level level, BlockPos pos, boolean formed) {
        if (!level.isLoaded(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ConnectedCasingBlock && state.getValue(ConnectedCasingBlock.FORMED) != formed) {
            setQuietly(level, pos, state.setValue(ConnectedCasingBlock.FORMED, formed));
        }
    }

    /**
     * Changes the state of a block, which must stay the same block, without Multiblocked2 checking and forming the
     * structures around it again. Only on the server thread.
     */
    public static void setQuietly(Level level, BlockPos pos, BlockState state) {
        Runnable set = () -> level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (level instanceof ServerLevel server) {
            for (MultiblockState structure : MultiblockWorldSavedData.getOrCreate(server).getControllerInPos(pos)) {
                if (structure.isPosInCache(pos)) {
                    Runnable inner = set;
                    set = () -> structure.runInternalStructureInvaliding(inner);
                }
            }
        }
        set.run();
    }
}
