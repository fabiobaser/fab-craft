package dev.fabmods.core.multiblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.lowdragmc.mbd2.api.machine.IMultiController;
import com.lowdragmc.mbd2.api.pattern.MultiblockState;
import com.lowdragmc.mbd2.api.pattern.MultiblockWorldSavedData;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineOnRecipeWorkingEvent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Machines worked by hand: their recipe progresses only while a player holds right-click on a block of the formed
 * machine. Holding right-click repeats the click every 4 ticks; each click keeps the machine working for
 * {@code work_ticks}. Sneaking with an empty hand opens the machine's screen instead.
 *
 * <p>Which machines: {@code data/<namespace>/hand_worked/<name>.json}, so a modpack can change it.
 */
public final class HandWorked {
    /**
     * @param machine   the machine definition's ID
     * @param workTicks how long one click keeps the machine working; more than 4, so that holding right-click works
     *                  without a pause
     */
    public record Settings(ResourceLocation machine, int workTicks) {
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Settings::machine),
                Codec.INT.optionalFieldOf("work_ticks", 6).forGetter(Settings::workTicks)
        ).apply(i, Settings::new));
    }

    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<ResourceLocation, Settings> settings = Map.of();
    /** Game time until which each machine is worked. */
    private static final Map<MBDMultiblockMachine, Long> WORKED_UNTIL = new WeakHashMap<>();

    private HandWorked() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new Loader()));
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, HandWorked::onRightClick);
        NeoForge.EVENT_BUS.addListener(MachineOnRecipeWorkingEvent.class, HandWorked::onRecipeWorking);
    }

    @Nullable
    public static Settings get(ResourceLocation machine) {
        return settings.get(machine);
    }

    private static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getEntity().isSecondaryUseActive()) {
            return;
        }
        MBDMultiblockMachine machine = handWorkedMachineAt(level, event.getPos());
        if (machine != null) {
            work(machine);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    /** The formed hand-worked machine the block at {@code pos} belongs to, or null. */
    @Nullable
    static MBDMultiblockMachine handWorkedMachineAt(ServerLevel level, BlockPos pos) {
        if (IMultiController.ofController(level, pos).orElse(null) instanceof MBDMultiblockMachine controller
                && controller.isFormed() && get(controller.getDefinition().id()) != null) {
            return controller;
        }
        MultiblockState[] states = MultiblockWorldSavedData.getOrCreate(level).getControllerInPos(pos);
        if (states != null) {
            for (MultiblockState state : states) {
                if (state.getController() instanceof MBDMultiblockMachine controller && controller.isFormed()
                        && get(controller.getDefinition().id()) != null) {
                    return controller;
                }
            }
        }
        return null;
    }

    /** One click on the machine: it works for the next {@code work_ticks}. */
    public static void work(MBDMultiblockMachine machine) {
        Settings s = get(machine.getDefinition().id());
        Level level = machine.getLevel();
        if (s != null && level != null) {
            WORKED_UNTIL.put(machine, level.getGameTime() + s.workTicks());
        }
    }

    public static boolean isWorked(MBDMultiblockMachine machine) {
        Level level = machine.getLevel();
        return level != null && isWorked(WORKED_UNTIL.get(machine), level.getGameTime());
    }

    /** Whether a machine worked until {@code until} (null: never) is still worked at game time {@code now}. */
    public static boolean isWorked(@Nullable Long until, long now) {
        return until != null && now <= until;
    }

    /** MBD2 adds 1 to the progress after this event: take it back while nobody works the machine. */
    private static void onRecipeWorking(MachineOnRecipeWorkingEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine machine) || machine.getLevel() == null
                || machine.getLevel().isClientSide() || get(machine.getDefinition().id()) == null || isWorked(machine)) {
            return;
        }
        var logic = machine.getRecipeLogic();
        logic.setProgress(Math.max(0, logic.getProgress() - 1));
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(GSON, "hand_worked");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Settings> loaded = new HashMap<>();
            files.forEach((file, json) -> Settings.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> FabCore.LOGGER.error("Cannot read hand_worked {}: {}", file, error))
                    .ifPresent(s -> loaded.put(s.machine(), s)));
            settings = Map.copyOf(loaded);
            FabCore.LOGGER.info("Loaded {} hand-worked machines", loaded.size());
        }
    }
}
