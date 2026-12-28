package dev.fabmods.core.multiblock;

import com.lowdragmc.mbd2.api.capability.recipe.IO;
import com.lowdragmc.mbd2.api.machine.IMultiPart;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.RecipeLogic;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.MBDMultiblockMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineTickEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.forgeenergy.ForgeEnergyCapabilityTrait;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ae2.MeOutputTrait;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Power of Fab Core's multiblocks with hatches.
 * <ul>
 * <li>Every tick the controller takes the energy of its energy input hatches into its own storage, as far as it has
 * room, so that the energy bar on its screen shows what the machine has; recipes take from both.</li>
 * <li>MBD2 starts no recipe whose per-tick inputs (energy) are missing and stays idle, so the player cannot tell why
 * nothing happens. Once a second an idle controller looks for a recipe whose other inputs are there but whose per-tick
 * ones are not, and then waits with the reason, until that changes.</li>
 * </ul>
 */
public final class MachinePower {
    public static final String NOT_ENOUGH_ENERGY = "fabcore.machine.not_enough_energy";
    public static final String NOT_ENOUGH_STORAGE = "fabcore.machine.not_enough_energy_storage";
    public static final String ME_OUTPUT_FULL = "fabcore.machine.me_output_full";

    private MachinePower() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineTickEvent.class, MachinePower::onTick);
    }

    private static void onTick(MachineTickEvent event) {
        if (!(event.getMachine() instanceof MBDMultiblockMachine controller) || !controller.isFormed()
                || controller.getLevel() == null || controller.getLevel().isClientSide()
                || !MachineNamespaces.covers(controller)) {
            return;
        }
        takeHatchEnergy(controller);
        if ((controller.getLevel().getGameTime() + controller.getPos().asLong()) % 20 == 0) {
            updateStatus(controller);
        }
    }

    private static void takeHatchEnergy(MBDMultiblockMachine controller) {
        ForgeEnergyCapabilityTrait own = null;
        for (ITrait trait : controller.getAdditionalTraits()) {
            if (trait instanceof ForgeEnergyCapabilityTrait energy && isInput(energy)) {
                own = energy;
                break;
            }
        }
        if (own == null) {
            return;
        }
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine m && Hatches.get(m.getDefinition().id()) != null) {
                for (ITrait trait : m.getAdditionalTraits()) {
                    int room = own.storage.getMaxEnergyStored() - own.storage.getEnergyStored();
                    if (room <= 0) {
                        return;
                    }
                    if (trait instanceof ForgeEnergyCapabilityTrait hatch && isInput(hatch)) {
                        int moved = own.storage.receiveEnergy(Math.min(room, hatch.storage.getEnergyStored()), true);
                        own.storage.receiveEnergy(hatch.storage.extractEnergy(moved, false), false);
                    }
                }
            }
        }
    }

    private static boolean isInput(ForgeEnergyCapabilityTrait trait) {
        return trait.getRecipeHandlerTraits().stream().anyMatch(h -> h.getHandlerIO() == IO.IN);
    }

    /** Whether the machine has an ME Output Hatch that takes no products (full or without a cell). */
    private static boolean meOutputFull(MBDMultiblockMachine controller) {
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof MBDMachine m) {
                MeOutputTrait output = MeOutputTrait.of(m);
                if (output != null && !output.takesProducts()) {
                    return true;
                }
            }
        }
        return false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void updateStatus(MBDMultiblockMachine controller) {
        RecipeLogic logic = controller.getRecipeLogic();
        boolean ours = logic.getStatus() == RecipeLogic.Status.WAITING && logic.getLastRecipe() == null;
        if (logic.getStatus() != RecipeLogic.Status.IDLE && !ours) {
            return;
        }
        if (controller.getLevel().getRecipeManager().getAllRecipesFor((RecipeType) controller.getRecipeType()).isEmpty()) {
            return; // a machine without recipes (such as the Managed Greenhouse) sets its status itself
        }
        Component reason = null;
        boolean meFull = meOutputFull(controller);
        for (Object o : controller.getLevel().getRecipeManager().getAllRecipesFor((RecipeType) controller.getRecipeType())) {
            RecipeHolder<?> holder = (RecipeHolder<?>) o;
            if (holder.value() instanceof MBDRecipe recipe && recipe.matchRecipe(controller).isSuccess()) {
                MBDRecipe overclocked = Overclocking.apply(controller, recipe);
                var tick = overclocked.matchTickRecipe(controller);
                if (tick.isSuccess()) {
                    reason = null; // a recipe can start: MBD2 does it
                    break;
                }
                if (reason == null) {
                    int needed = Overclocking.neverEnough(controller, overclocked);
                    reason = needed > 0 ? Component.translatable(NOT_ENOUGH_STORAGE, MachineEnergy.fe(needed))
                            : Component.translatable(NOT_ENOUGH_ENERGY);
                }
            } else if (meFull && reason == null && holder.value() instanceof MBDRecipe recipe
                    && recipe.matchRecipe(false, IO.IN, controller, recipe.inputs, false).isSuccess()) {
                reason = Component.translatable(ME_OUTPUT_FULL); // the inputs are there, the products do not fit
            }
        }
        if (reason != null) {
            logic.setWaiting(reason);
        } else if (ours) {
            logic.setStatus(RecipeLogic.Status.IDLE);
        }
    }
}
