package dev.fabmods.core.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.config.EmiConfig;
import dev.fabmods.core.compat.ftblibrary.IngredientUnderMouse;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * EMI's recipe and use keys over the tasks and rewards in the quest book of FTB Quests, a screen of FTB Library. FTB
 * Library tells only JEI and REI what is under the mouse, and EMI takes its keys only in container screens, so Fab Core
 * listens for the keys itself and opens EMI; clicks are left to FTB Quests. It also gives EMI the stack under the mouse.
 * Does nothing without FTB Library.
 */
@EmiEntrypoint
public class FtbLibraryEmi implements EmiPlugin {
    private static boolean listening;

    @Override
    public void register(EmiRegistry registry) {
        if (!ModList.get().isLoaded("ftblibrary")) {
            return;
        }
        registry.addGenericStackProvider((screen, x, y) -> {
            EmiStack stack = hovered(screen);
            return stack.isEmpty() ? EmiStackInteraction.EMPTY : new EmiStackInteraction(stack);
        });
        // register() runs again on every EMI reload; the key listeners are needed once
        synchronized (FtbLibraryEmi.class) {
            if (!listening) {
                listening = true;
                NeoForge.EVENT_BUS.addListener(FtbLibraryEmi::onKey);
            }
        }
    }

    /** Keys only: EMI also binds clicks to recipes and uses, but a click in the quest book belongs to FTB Quests. */
    private static void onKey(ScreenEvent.KeyPressed.Pre event) {
        boolean recipes = EmiConfig.viewRecipes.matchesKey(event.getKeyCode(), event.getScanCode());
        boolean uses = !recipes && EmiConfig.viewUses.matchesKey(event.getKeyCode(), event.getScanCode());
        if (!recipes && !uses) {
            return;
        }
        EmiStack stack = hovered(event.getScreen());
        if (stack.isEmpty()) {
            return;
        }
        if (recipes) {
            EmiApi.displayRecipes(stack);
        } else {
            EmiApi.displayUses(stack);
        }
        event.setCanceled(true);
    }

    private static EmiStack hovered(Screen screen) {
        return IngredientUnderMouse.in(screen).map(FtbLibraryEmi::toEmi).orElse(EmiStack.EMPTY);
    }

    static EmiStack toEmi(Object ingredient) {
        if (ingredient instanceof ItemStack stack) {
            return EmiStack.of(stack);
        }
        if (ingredient instanceof FluidStack stack) {
            return NeoForgeEmiStack.of(stack);
        }
        return EmiStack.EMPTY;
    }
}
