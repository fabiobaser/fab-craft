package dev.fabmods.core.multiblock;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineBeforeRecipeWorkingEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTrait;
import dev.fabmods.core.FabCore;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

/**
 * A machine with a mould (item tag {@code fabcore:moulds}) among its inputs only runs recipes that use a mould. The
 * Extrusion Press needs this: its rods take one ingot and its gears four of the same, so the rods would otherwise take
 * the first ingots that arrive.
 */
public final class Moulds {
    public static final TagKey<Item> MOULDS = TagKey.create(Registries.ITEM, FabCore.id("moulds"));

    private Moulds() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineBeforeRecipeWorkingEvent.class, Moulds::onBeforeWorking);
    }

    private static void onBeforeWorking(MachineBeforeRecipeWorkingEvent event) {
        MBDMachine machine = event.getMachine();
        if (machine.getLevel() != null && !machine.getLevel().isClientSide() && MachineNamespaces.covers(machine)
                && holdsMould(machine) && !usesMould(event.getRecipe())) {
            event.setCanceled(true);
        }
    }

    /** Whether an input slot of the machine or of its hatches holds a mould. */
    public static boolean holdsMould(MBDMachine machine) {
        Stream<ITrait> traits = machine.getAdditionalTraits().stream();
        if (machine instanceof MBDMultiblockMachine controller && controller.isFormed()) {
            for (IMultiPart part : controller.getParts()) {
                if (part instanceof MBDMachine m) {
                    traits = Stream.concat(traits, m.getAdditionalTraits().stream());
                }
            }
        }
        return traits.anyMatch(trait -> {
            if (trait instanceof ItemSlotCapabilityTrait items
                    && items.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.IN)) {
                for (int slot = 0; slot < items.storage.getSlots(); slot++) {
                    if (items.storage.getStackInSlot(slot).is(MOULDS)) {
                        return true;
                    }
                }
            }
            return false;
        });
    }

    private static boolean usesMould(MBDRecipe recipe) {
        return recipe.inputs.getOrDefault(ItemRecipeCapability.CAP, List.of()).stream()
                .flatMap(content -> Stream.of(ItemRecipeCapability.CAP.of(content.content).getItems()))
                .anyMatch((ItemStack stack) -> stack.is(MOULDS));
    }
}
