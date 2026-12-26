package dev.fabmods.core.advancement;

import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.anchor.AnchorState;
import dev.fabmods.core.anchor.OrbitalAnchor;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The advancement criteria of Fab Core, for what no item in an inventory shows: a formed machine, the phases of the
 * Orbital Anchor, an opened supply capsule. The quest book's advancement tasks use the advancements made of them
 * ({@code data/fabcore/advancement}); other data packs and KubeJS can use the criteria too.
 *
 * <p>A machine does not know who built it, so players near it count. Standing machines are looked at once a second and
 * not only when they form: so a machine or Anchor older than the advancement counts as soon as its owner is near it, and
 * a player who was away gets it on the way back.
 */
public final class ModTriggers {
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, FabCore.MOD_ID);
    public static final DeferredHolder<CriterionTrigger<?>, MachineFormedTrigger> MACHINE_FORMED =
            TRIGGERS.register("machine_formed", MachineFormedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, OrbitalAnchorTrigger> ORBITAL_ANCHOR =
            TRIGGERS.register("orbital_anchor", OrbitalAnchorTrigger::new);
    /** The player opened a supply capsule. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CAPSULE_OPENED =
            TRIGGERS.register("capsule_opened", PlayerTrigger::new);
    private static final int INTERVAL = 20;

    private ModTriggers() {
    }

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, e -> {
            MBDMachine machine = e.getMachine();
            if (machine.getLevel() instanceof ServerLevel level
                    && (level.getGameTime() + machine.getPos().asLong()) % INTERVAL == 0) {
                look(level, machine);
            }
        });
    }

    private static void look(ServerLevel level, MBDMachine machine) {
        if (machine instanceof MBDMultiblockMachine controller && controller.isFormed()) {
            level.players().forEach(player -> look(player, controller));
        }
    }

    /** Tells the player about the machine, if it is formed; each criterion checks the distance itself. */
    public static void look(ServerPlayer player, MBDMultiblockMachine controller) {
        if (!controller.isFormed()) {
            return;
        }
        double distance = Math.sqrt(player.blockPosition().distSqr(controller.getPos()));
        MACHINE_FORMED.get().trigger(player, controller.getDefinition().id(), distance);
        if (controller.getDefinition().id().equals(OrbitalAnchor.ID)) {
            AnchorState anchor = AnchorState.of(controller);
            ORBITAL_ANCHOR.get().trigger(player, anchor.phase, anchor.arrived, distance);
        }
    }
}
