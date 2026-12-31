package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.sync.rpc.RPCEmitter;
import com.lowdragmc.lowdraglib2.gui.sync.rpc.RPCEventBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.FluidSlot;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.misc.FluidStorage;
import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.api.pattern.MultiblockState;
import com.lowdragmc.mbd2.api.pattern.MultiblockWorldSavedData;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import dev.fabmods.core.fluid.FluidLadleItem;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * What the {@link FluidLadleItem Fluid Ladle} does with tanks: in the screens of machines and hatches, and on blocks.
 *
 * <p>LDLib2's own click on a tank always fills the held container first and knows no mouse buttons, so a ladle that is
 * half full would never pour into a tank with the same liquid. Here the left button takes up and the right one pours.
 */
public final class LadleTanks {
    private LadleTanks() {
    }

    // ---------------------------------------------------------------- screens

    /** Adds the ladle's clicks to the tanks of the machine; after {@code initTraitUI}, on both sides. */
    static void addClicks(MBDMachine machine, UI ui) {
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (!(trait instanceof FluidTankCapabilityTrait tanks)) {
                continue;
            }
            for (int i = 0; i < tanks.storages.length; i++) {
                int index = i;
                ui.selectId(tanks.getDefinition().uiId() + "_" + i).filter(FluidSlot.class::isInstance).map(FluidSlot.class::cast)
                        .forEach(slot -> addClicks(slot, tanks, index));
            }
        }
    }

    private static void addClicks(FluidSlot slot, FluidTankCapabilityTrait tanks, int index) {
        RPCEmitter click = slot.addRPCEvent(RPCEventBuilder.simple(Boolean.class, pour -> {
            if (slot.getModularUI() != null && slot.getModularUI().getMenu() != null && slot.getModularUI().player != null) {
                Player player = slot.getModularUI().player;
                ItemStack ladle = slot.getModularUI().getMenu().getCarried();
                FluidStack moved = click(ladle, slot, tanks, index, pour);
                if (!moved.isEmpty()) {
                    slot.getModularUI().getMenu().setCarried(ladle);
                    FluidLadleItem.playSound(player, moved, pour);
                }
            }
        }));
        // On the parent, in the capture phase: only there does stopping the event keep it from the slot's own listener.
        slot.getParent().addEventListener(UIEvents.MOUSE_DOWN, e -> {
            if (within(e.target, slot) && (e.button == 0 || e.button == 1) && slot.getModularUI() != null
                    && slot.getModularUI().getMenu() != null
                    && slot.getModularUI().getMenu().getCarried().getItem() instanceof FluidLadleItem) {
                click.send(e.button == 1);
                e.stopImmediatePropagation();
            }
        }, true);
    }

    private static boolean within(UIElement element, UIElement ancestor) {
        for (UIElement e = element; e != null; e = e.getParent()) {
            if (e == ancestor) {
                return true;
            }
        }
        return false;
    }

    /** A click with the held stack on a tank, as far as the tank's slot lets a player fill and empty it. */
    public static FluidStack click(ItemStack ladle, FluidSlot slot, FluidTankCapabilityTrait tanks, int index, boolean pour) {
        if (!(ladle.getItem() instanceof FluidLadleItem)) { // the client chooses when to send the click
            return FluidStack.EMPTY;
        }
        FluidStorage tank = tanks.storages[index];
        if (pour) {
            return slot.isAllowClickDrained() && mayPour(tanks, tank, FluidLadleItem.fluid(ladle))
                    ? FluidLadleItem.pour(ladle, tank) : FluidStack.EMPTY;
        }
        return slot.isAllowClickFilled() ? FluidLadleItem.take(ladle, tank) : FluidStack.EMPTY;
    }

    /** Not a second tank with the same liquid, where the machine does not want that: it would block the other liquid. */
    private static boolean mayPour(FluidTankCapabilityTrait tanks, FluidStorage tank, FluidStack fluid) {
        return tanks.allowSameFluids.get() || Stream.of(tanks.storages)
                .noneMatch(other -> other != tank && FluidStack.isSameFluidSameComponents(other.getFluid(), fluid));
    }

    // ---------------------------------------------------------------- blocks

    /** Pours into the input tanks of the machine or hatch at {@code pos}, or into any other block that holds fluids. */
    public static FluidStack pour(ServerLevel level, BlockPos pos, Direction side, ItemStack ladle) {
        FluidStack fluid = FluidLadleItem.fluid(ladle);
        if (fluid.isEmpty()) {
            return FluidStack.EMPTY;
        }
        Set<MBDMachine> machines = machinesAt(level, pos);
        for (FluidTankCapabilityTrait tanks : tanks(machines, IO.OUT)) {
            for (FluidStorage tank : tanks.storages) {
                if (mayPour(tanks, tank, fluid)) {
                    FluidStack moved = FluidLadleItem.pour(ladle, tank);
                    if (!moved.isEmpty()) {
                        return moved;
                    }
                }
            }
        }
        var other = machines.isEmpty() ? level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side) : null;
        return other == null ? FluidStack.EMPTY : FluidLadleItem.pour(ladle, other);
    }

    /** Takes up from the output tanks of the machine or hatch at {@code pos}, or from any other block that holds fluids. */
    public static FluidStack take(ServerLevel level, BlockPos pos, Direction side, ItemStack ladle) {
        Set<MBDMachine> machines = machinesAt(level, pos);
        for (FluidTankCapabilityTrait tanks : tanks(machines, IO.IN)) {
            for (FluidStorage tank : tanks.storages) {
                FluidStack moved = FluidLadleItem.take(ladle, tank);
                if (!moved.isEmpty()) {
                    return moved;
                }
            }
        }
        var other = machines.isEmpty() ? level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side) : null;
        return other == null ? FluidStack.EMPTY : FluidLadleItem.take(ladle, other);
    }

    private static List<FluidTankCapabilityTrait> tanks(Set<MBDMachine> machines, IO without) {
        return machines.stream().flatMap(m -> m.getAdditionalTraits().stream())
                .filter(FluidTankCapabilityTrait.class::isInstance).map(FluidTankCapabilityTrait.class::cast)
                .filter(t -> t.getDefinition().getRecipeHandlerIO() != without).toList();
    }

    /** The machine or hatch at the position; for another block of a formed multiblock, its controller. */
    private static Set<MBDMachine> machinesAt(ServerLevel level, BlockPos pos) {
        Set<MBDMachine> machines = new LinkedHashSet<>();
        if (IMachine.ofMachine(level, pos).orElse(null) instanceof MBDMachine machine) {
            machines.add(machine);
            if (Hatches.get(machine.getDefinition().id()) != null) {
                return machines;
            }
        }
        MultiblockState[] states = MultiblockWorldSavedData.getOrCreate(level).getControllerInPos(pos);
        if (states != null) {
            for (MultiblockState state : states) {
                if (state.getController() instanceof MBDMultiblockMachine controller && controller.isFormed()) {
                    machines.add(controller);
                }
            }
        }
        return machines;
    }
}
