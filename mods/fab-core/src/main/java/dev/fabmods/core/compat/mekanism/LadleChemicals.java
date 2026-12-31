package dev.fabmods.core.compat.mekanism;

import dev.fabmods.core.ModContent;
import dev.fabmods.core.fluid.FluidLadleItem;
import java.util.function.LongFunction;
import java.util.function.UnaryOperator;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.chemical.IChemicalTank;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * What the {@link FluidLadleItem Fluid Ladle} does with Mekanism chemicals. It holds either a fluid or a chemical, and
 * nothing radioactive, like Mekanism's own chemical tanks: emptying it would make nuclear waste disappear.
 */
public final class LadleChemicals {
    /** Never changed in place: {@link #chemical} gives a copy. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChemicalStack>> CONTENT =
            ModContent.DATA_COMPONENTS.registerComponentType("chemical_content",
                    builder -> builder.persistent(ChemicalStack.CODEC).networkSynchronized(ChemicalStack.STREAM_CODEC));

    /** Mekanism's item capability for chemicals, see {@link ChemicalContents#CHEMICAL}. */
    private static final ItemCapability<IChemicalHandler, Void> CHEMICAL =
            ItemCapability.createVoid(ResourceLocation.parse("mekanism:chemical_handler"), IChemicalHandler.class);

    private LadleChemicals() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterCapabilitiesEvent.class,
                e -> e.registerItem(CHEMICAL, (stack, context) -> new Handler(stack), ModContent.FLUID_LADLE.get()));
    }

    public static ChemicalStack chemical(ItemStack ladle) {
        return ladle.getOrDefault(CONTENT.get(), ChemicalStack.EMPTY).copy();
    }

    private static void set(ItemStack ladle, ChemicalStack chemical) {
        if (chemical.isEmpty()) {
            ladle.remove(CONTENT.get());
        } else {
            ladle.set(CONTENT.get(), chemical.copy());
        }
    }

    /** How much of the chemical still fits into the ladle. */
    private static long room(ItemStack ladle, ChemicalStack chemical) {
        ChemicalStack held = chemical(ladle);
        if (chemical.isEmpty() || chemical.isRadioactive() || !FluidLadleItem.fluid(ladle).isEmpty()
                || !held.isEmpty() && !ChemicalStack.isSameChemical(held, chemical)) {
            return 0;
        }
        return Math.max(0, FluidLadleItem.capacity(ladle) - held.getAmount());
    }

    /** Pours as much as fits from the ladle into the tank; returns whether something was moved. */
    public static boolean pour(ItemStack ladle, IChemicalTank tank) {
        return pour(ladle, chemical -> tank.insert(chemical, Action.EXECUTE, AutomationType.INTERNAL));
    }

    public static boolean pour(ItemStack ladle, IChemicalHandler tanks) {
        return pour(ladle, chemical -> tanks.insertChemical(chemical, Action.EXECUTE));
    }

    /** @param insert returns what did not fit */
    private static boolean pour(ItemStack ladle, UnaryOperator<ChemicalStack> insert) {
        ChemicalStack held = chemical(ladle);
        if (held.isEmpty()) {
            return false;
        }
        long left = insert.apply(held.copy()).getAmount();
        set(ladle, held.copyWithAmount(left));
        return left < held.getAmount();
    }

    /** Takes up as much as fits from the tank into the ladle; returns whether something was moved. */
    public static boolean take(ItemStack ladle, IChemicalTank tank) {
        return take(ladle, tank.getStack(), amount -> tank.extract(amount, Action.EXECUTE, AutomationType.INTERNAL));
    }

    public static boolean take(ItemStack ladle, IChemicalHandler tanks) {
        for (int i = 0; i < tanks.getChemicalTanks(); i++) {
            int tank = i;
            if (take(ladle, tanks.getChemicalInTank(i), amount -> tanks.extractChemical(tank, amount, Action.EXECUTE))) {
                return true;
            }
        }
        return false;
    }

    private static boolean take(ItemStack ladle, ChemicalStack stored, LongFunction<ChemicalStack> extract) {
        long room = room(ladle, stored);
        ChemicalStack taken = room == 0 ? ChemicalStack.EMPTY : extract.apply(room);
        if (taken.isEmpty()) {
            return false;
        }
        set(ladle, taken.copyWithAmount(chemical(ladle).getAmount() + taken.getAmount()));
        return true;
    }

    /** The ladle as a tank, for Mekanism's machines and the tanks in screens of other mods. */
    private record Handler(ItemStack ladle) implements IChemicalHandler {
        @Override
        public int getChemicalTanks() {
            return 1;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return chemical(ladle);
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            set(ladle, stack);
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            return FluidLadleItem.capacity(ladle);
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return !stack.isRadioactive() && FluidLadleItem.fluid(ladle).isEmpty();
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            long moved = Math.min(room(ladle, stack), stack.getAmount());
            if (moved > 0 && action.execute()) {
                set(ladle, stack.copyWithAmount(chemical(ladle).getAmount() + moved));
            }
            return moved == 0 ? stack : stack.copyWithAmount(stack.getAmount() - moved);
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            ChemicalStack held = chemical(ladle);
            long moved = Math.min(held.getAmount(), amount);
            if (moved <= 0) {
                return ChemicalStack.EMPTY;
            }
            if (action.execute()) {
                set(ladle, held.copyWithAmount(held.getAmount() - moved));
            }
            return held.copyWithAmount(moved);
        }
    }
}
