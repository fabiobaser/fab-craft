package dev.fabmods.core.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.config.EmiConfig;
import dev.fabmods.core.compat.corequests.QuestBook;
import dev.fabmods.core.compat.corequests.QuestPanelText;
import dev.nightbeam.corerpg.quests.client.screen.QuestBookScreen;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * EMI's recipe and use keys over the tasks and rewards of an open quest in the quest book of Core RPG - Quests Engine.
 * The mod knows no recipe viewer, and EMI takes its keys only in container screens, so Fab Core listens for the keys
 * itself and opens EMI. It also gives EMI the stack under the mouse. Does nothing without the mod.
 */
@EmiEntrypoint
public class QuestBookEmi implements EmiPlugin {
    private static boolean listening;

    @Override
    public void register(EmiRegistry registry) {
        if (!ModList.get().isLoaded(QuestBook.MOD_ID)) {
            return;
        }
        registry.addGenericStackProvider((screen, x, y) -> {
            EmiStack stack = hovered(screen);
            return stack.isEmpty() ? EmiStackInteraction.EMPTY : new EmiStackInteraction(stack);
        });
        // register() runs again on every EMI reload; the key listener is needed once
        synchronized (QuestBookEmi.class) {
            if (!listening) {
                listening = true;
                NeoForge.EVENT_BUS.addListener(QuestBookEmi::onKey);
            }
        }
    }

    /** Keys only: EMI also binds clicks to recipes and uses, but a click in the quest book belongs to the quest book. */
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
        return screen instanceof QuestBookScreen ? EmiStack.of(QuestPanelText.hovered()) : EmiStack.EMPTY;
    }
}
