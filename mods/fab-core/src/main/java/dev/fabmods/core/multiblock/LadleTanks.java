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
import com.lowdragmc.mbd2.common.trait.RecipeCapabilityTrait;
import com.lowdragmc.mbd2.common.trait.fluid.FluidTankCapabilityTrait;
import com.lowdragmc.mbd2.integration.mekanism.ChemicalSlot;
import com.lowdragmc.mbd2.integration.mekanism.trait.chemical.ChemicalTankCapabilityTrait;
import dev.fabmods.core.compat.mekanism.ChemicalContents;
import dev.fabmods.core.compat.mekanism.LadleChemicals;
import dev.fabmods.core.fluid.FluidLadleItem;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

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
            if (trait instanceof FluidTankCapabilityTrait tanks) {
                for (int i = 0; i < tanks.storages.length; i++) {
                    int index = i;
                    slots(ui, tanks.getDefinition().uiId(), i, FluidSlot.class)
                            .forEach(slot -> addClicks(slot, (ladle, pour) -> click(ladle, slot, tanks, index, pour)));
                }
            } else if (trait instanceof ChemicalTankCapabilityTrait tanks) {
                for (int i = 0; i < tanks.storages.length; i++) {
                    int index = i;
                    slots(ui, tanks.getDefinition().uiId(), i, ChemicalSlot.class)
                            .forEach(slot -> addClicks(slot, (ladle, pour) -> click(ladle, tanks, index, pour)));
                }
            }
        }
    }

    /** A click on the slot of a tank; returns whether something was moved. */
    private interface Click {
        boolean on(ItemStack ladle, boolean pour);
    }

    private static <S extends UIElement> Stream<S> slots(UI ui, String uiId, int index, Class<S> type) {
        return ui.selectId(uiId + "_" + index).filter(type::isInstance).map(type::cast);
    }

    private static void addClicks(UIElement slot, Click click) {
        RPCEmitter emitter = slot.addRPCEvent(RPCEventBuilder.simple(Boolean.class, pour -> {
            if (slot.getModularUI() != null && slot.getModularUI().getMenu() != null && slot.getModularUI().player != null) {
                ItemStack ladle = slot.getModularUI().getMenu().getCarried();
                ItemStack before = ladle.copy();
                if (click.on(ladle, pour)) {
                    slot.getModularUI().getMenu().setCarried(ladle);
                    FluidLadleItem.playSound(slot.getModularUI().player, pour ? before : ladle, pour);
                }
            }
        }));
        // On the parent, in the capture phase: only there does stopping the event keep it from the slot's own listener.
        slot.getParent().addEventListener(UIEvents.MOUSE_DOWN, e -> {
            if (within(e.target, slot) && (e.button == 0 || e.button == 1) && slot.getModularUI() != null
                    && slot.getModularUI().getMenu() != null
                    && slot.getModularUI().getMenu().getCarried().getItem() instanceof FluidLadleItem) {
                emitter.send(e.button == 1);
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

    /**
     * A click with the held stack on a tank, as far as the tank's slot lets a player fill and empty it; returns whether
     * something was moved.
     */
    public static boolean click(ItemStack ladle, FluidSlot slot, FluidTankCapabilityTrait tanks, int index, boolean pour) {
        if (!(ladle.getItem() instanceof FluidLadleItem)) { // the client chooses when to send the click
            return false;
        }
        FluidStorage tank = tanks.storages[index];
        if (pour) {
            return slot.isAllowClickDrained() && mayPour(tanks, tank, FluidLadleItem.fluid(ladle)) && !FluidLadleItem.pour(ladle, tank).isEmpty();
        }
        return slot.isAllowClickFilled() && !FluidLadleItem.take(ladle, tank).isEmpty();
    }

    /** The same for a tank of a chemical, whose slot does not know its direction: MBD2 only sets that of fluid slots. */
    public static boolean click(ItemStack ladle, ChemicalTankCapabilityTrait tanks, int index, boolean pour) {
        if (!(ladle.getItem() instanceof FluidLadleItem)) {
            return false;
        }
        IChemicalTank tank = tanks.storages[index];
        IO io = tanks.getDefinition().getGuiIO();
        if (pour) {
            return io.support(IO.IN) && mayPour(tanks, tank, LadleChemicals.chemical(ladle)) && LadleChemicals.pour(ladle, tank);
        }
        return io.support(IO.OUT) && LadleChemicals.take(ladle, tank);
    }

    /** Not a second tank with the same liquid, where the machine does not want that: it would block the other liquid. */
    private static boolean mayPour(FluidTankCapabilityTrait tanks, FluidStorage tank, FluidStack fluid) {
        return tanks.allowSameFluids.get() || Stream.of(tanks.storages)
                .noneMatch(other -> other != tank && FluidStack.isSameFluidSameComponents(other.getFluid(), fluid));
    }

    private static boolean mayPour(ChemicalTankCapabilityTrait tanks, IChemicalTank tank, ChemicalStack chemical) {
        return tanks.allowSameChemicals.get() || Stream.of(tanks.storages)
                .noneMatch(other -> other != tank && ChemicalStack.isSameChemical(other.getStack(), chemical));
    }

    // ---------------------------------------------------------------- blocks

    /** Whether the block is a machine or hatch, or another block that holds fluids or chemicals, if only on another side. */
    public static boolean hasTanks(ServerLevel level, BlockPos pos) {
        return !machinesAt(level, pos).isEmpty() || hasTanks(level, pos, null)
                || Stream.of(Direction.values()).anyMatch(side -> hasTanks(level, pos, side));
    }

    private static boolean hasTanks(ServerLevel level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side) != null
                || level.getCapability(ChemicalContents.CHEMICAL, pos, side) != null;
    }

    /**
     * Pours into the input tanks of the machine or hatch at {@code pos}, or into any other block that holds fluids or
     * chemicals; returns whether something was moved.
     */
    public static boolean pour(ServerLevel level, BlockPos pos, Direction side, ItemStack ladle) {
        if (FluidLadleItem.isEmpty(ladle)) {
            return false;
        }
        FluidStack fluid = FluidLadleItem.fluid(ladle);
        ChemicalStack chemical = LadleChemicals.chemical(ladle);
        Set<MBDMachine> machines = machinesAt(level, pos);
        if (!machines.isEmpty()) {
            return fluid.isEmpty()
                    ? traits(machines, IO.OUT, ChemicalTankCapabilityTrait.class).anyMatch(tanks -> Stream.<IChemicalTank>of(tanks.storages)
                            .anyMatch(tank -> mayPour(tanks, tank, chemical) && LadleChemicals.pour(ladle, tank)))
                    : traits(machines, IO.OUT, FluidTankCapabilityTrait.class).anyMatch(tanks -> Stream.of(tanks.storages)
                            .anyMatch(tank -> mayPour(tanks, tank, fluid) && !FluidLadleItem.pour(ladle, tank).isEmpty()));
        }
        if (fluid.isEmpty()) {
            var chemicals = level.getCapability(ChemicalContents.CHEMICAL, pos, side);
            return chemicals != null && LadleChemicals.pour(ladle, chemicals);
        }
        var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
        return fluids != null && !FluidLadleItem.pour(ladle, fluids).isEmpty();
    }

    /**
     * Takes up from the output tanks of the machine or hatch at {@code pos}, or from any other block that holds fluids or
     * chemicals; returns whether something was moved.
     */
    public static boolean take(ServerLevel level, BlockPos pos, Direction side, ItemStack ladle) {
        Set<MBDMachine> machines = machinesAt(level, pos);
        if (!machines.isEmpty()) {
            return traits(machines, IO.IN, FluidTankCapabilityTrait.class).flatMap(tanks -> Stream.of(tanks.storages))
                            .anyMatch(tank -> !FluidLadleItem.take(ladle, tank).isEmpty())
                    || traits(machines, IO.IN, ChemicalTankCapabilityTrait.class).flatMap(tanks -> Stream.<IChemicalTank>of(tanks.storages))
                            .anyMatch(tank -> LadleChemicals.take(ladle, tank));
        }
        var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
        if (fluids != null && !FluidLadleItem.take(ladle, fluids).isEmpty()) {
            return true;
        }
        var chemicals = level.getCapability(ChemicalContents.CHEMICAL, pos, side);
        return chemicals != null && LadleChemicals.take(ladle, chemicals);
    }

    private static <T extends RecipeCapabilityTrait> Stream<T> traits(Set<MBDMachine> machines, IO without, Class<T> type) {
        return machines.stream().flatMap(m -> m.getAdditionalTraits().stream()).filter(type::isInstance).map(type::cast)
                .filter(t -> t.getDefinition().getRecipeHandlerIO() != without);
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
