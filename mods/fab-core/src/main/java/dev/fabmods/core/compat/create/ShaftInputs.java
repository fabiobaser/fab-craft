package dev.fabmods.core.compat.create;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.mbd2.api.machine.IMultiController;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineDropsEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureFormedEvent;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineStructureInvalidEvent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.kinetics.base.IRotate;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * The player builds a plain Create shaft where a machine takes rotation; when the machine forms, Fab Core swaps that
 * shaft for the machine's Create input block (an MBD2 Create machine), turned to the shaft's axis, and swaps it back
 * to a shaft when the machine breaks. Mining the input drops a shaft.
 *
 * <p>The pattern must take both the shaft (not proxied while formed) and the input there. Every shaft that is still a
 * real block in the formed structure is swapped; shafts elsewhere in the pattern must be proxied while formed.
 *
 * <p>Which machines: {@code data/<namespace>/shaft_inputs/<name>.json} ({@code machine}, {@code input}, optional
 * {@code shaft}, default {@code create:shaft}), so a modpack can change it.
 */
public final class ShaftInputs {
    public record Settings(ResourceLocation machine, ResourceLocation input, ResourceLocation shaft) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Settings::machine),
                ResourceLocation.CODEC.fieldOf("input").forGetter(Settings::input),
                ResourceLocation.CODEC.optionalFieldOf("shaft", ResourceLocation.parse("create:shaft")).forGetter(Settings::shaft)
        ).apply(i, Settings::new));
    }

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<ResourceLocation, Settings> byMachine = Map.of();
    private static volatile Map<ResourceLocation, Settings> byInput = Map.of();
    /** Positions where a shaft was swapped, by level and controller position. */
    private static final Map<Level, Map<BlockPos, List<BlockPos>>> SWAPPED = new WeakHashMap<>();

    private ShaftInputs() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        NeoForge.EVENT_BUS.addListener(MachineStructureFormedEvent.class, e -> onFormed(e.getMachine()));
        NeoForge.EVENT_BUS.addListener(MachineStructureInvalidEvent.class, e -> onInvalid(e.getMachine()));
        NeoForge.EVENT_BUS.addListener(MachineDropsEvent.class, ShaftInputs::onDrops);
    }

    @Nullable
    public static Settings get(ResourceLocation machine) {
        return byMachine.get(machine);
    }

    private static void onFormed(MBDMachine machine) {
        Settings s = get(machine.getDefinition().id());
        if (s == null || !(machine.getLevel() instanceof ServerLevel level) || !(machine instanceof IMultiController c)) {
            return;
        }
        BlockPos controller = machine.getPos().immutable();
        List<BlockPos> positions = List.copyOf(c.getMultiblockState().getCache());
        // Swapping changes a block of the structure, which makes MBD2 check it again: not inside its own event.
        level.getServer().execute(() -> swapShafts(level, controller, positions, s));
    }

    /** Swaps every shaft among {@code positions} for the input block; returns the positions swapped. */
    public static List<BlockPos> swapShafts(Level level, BlockPos controller, List<BlockPos> positions, Settings s) {
        Block shaft = BuiltInRegistries.BLOCK.get(s.shaft());
        Block input = BuiltInRegistries.BLOCK.get(s.input());
        List<BlockPos> swapped = new ArrayList<>();
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(shaft) && state.hasProperty(BlockStateProperties.AXIS)) {
                BlockState turned = inputState(input, state.getValue(BlockStateProperties.AXIS));
                if (turned != null) {
                    level.setBlockAndUpdate(pos, turned);
                    swapped.add(pos.immutable());
                }
            }
        }
        if (!swapped.isEmpty()) {
            SWAPPED.computeIfAbsent(level, l -> new HashMap<>()).put(controller, swapped);
        }
        return swapped;
    }

    /** A state of the input block that turns about {@code axis}, or null if it has none. */
    @Nullable
    static BlockState inputState(Block input, Direction.Axis axis) {
        if (!(input instanceof IRotate rotate)) {
            return null;
        }
        if (rotate.getRotationAxis(input.defaultBlockState()) == axis) {
            return input.defaultBlockState();
        }
        for (BlockState state : input.getStateDefinition().getPossibleStates()) {
            if (rotate.getRotationAxis(state) == axis) {
                return state;
            }
        }
        return null;
    }

    private static void onInvalid(MBDMachine machine) {
        Settings s = get(machine.getDefinition().id());
        if (s == null || !(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos controller = machine.getPos().immutable();
        level.getServer().execute(() -> restoreShafts(level, controller, s));
    }

    /** Swaps the inputs this controller's shafts became back to shafts. */
    public static void restoreShafts(Level level, BlockPos controller, Settings s) {
        Map<BlockPos, List<BlockPos>> byController = SWAPPED.get(level);
        List<BlockPos> swapped = byController == null ? null : byController.remove(controller);
        if (swapped == null) {
            return;
        }
        Block shaft = BuiltInRegistries.BLOCK.get(s.shaft());
        Block input = BuiltInRegistries.BLOCK.get(s.input());
        for (BlockPos pos : swapped) {
            BlockState state = level.getBlockState(pos);
            if (state.is(input) && input instanceof IRotate rotate && shaft.defaultBlockState().hasProperty(BlockStateProperties.AXIS)) {
                level.setBlockAndUpdate(pos, shaft.defaultBlockState().setValue(BlockStateProperties.AXIS, rotate.getRotationAxis(state)));
            }
        }
    }

    /** The input is not an item of its own: mining it gives the shaft back. */
    private static void onDrops(MachineDropsEvent event) {
        Settings s = byInput.get(event.getMachine().getDefinition().id());
        if (s == null) {
            return;
        }
        event.drops.clear();
        event.drops.add(new ItemStack(BuiltInRegistries.ITEM.get(s.shaft())));
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "shaft_inputs");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Settings> machines = new HashMap<>();
            Map<ResourceLocation, Settings> inputs = new HashMap<>();
            files.forEach((file, json) -> Settings.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read shaft_inputs {}: {}", file, error))
                    .ifPresent(s -> {
                        machines.put(s.machine(), s);
                        inputs.put(s.input(), s);
                    }));
            byMachine = Map.copyOf(machines);
            byInput = Map.copyOf(inputs);
            FabCore.LOGGER.info("Loaded {} shaft inputs", machines.size());
        }
    }
}
