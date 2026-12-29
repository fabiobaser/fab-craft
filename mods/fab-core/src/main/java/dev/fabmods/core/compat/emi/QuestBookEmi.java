package dev.fabmods.core.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.screen.RecipeScreen;
import dev.fabmods.core.compat.corequests.QuestBook;
import dev.fabmods.core.compat.corequests.QuestPanelText;
import dev.nightbeam.corerpg.quests.client.screen.QuestBookScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * The recipes and uses of the items in an open quest of the quest book of Core RPG - Quests Engine: with a click on a task
 * or reward, or with EMI's keys. The mod knows no recipe viewer, and EMI takes its keys only in container screens, so Fab
 * Core listens itself and opens EMI. It also gives EMI the stack under the mouse. Does nothing without the mod.
 */
@EmiEntrypoint
public class QuestBookEmi implements EmiPlugin {
    private static boolean listening;
    /** The quest book that EMI was opened from, and the inventory EMI put in its place; null when EMI is closed. */
    private static Screen questBook;
    private static Screen inventory;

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
                NeoForge.EVENT_BUS.addListener(QuestBookEmi::onClick);
                NeoForge.EVENT_BUS.addListener(QuestBookEmi::onOpening);
            }
        }
    }

    private static void onKey(ScreenEvent.KeyPressed.Pre event) {
        boolean recipes = EmiConfig.viewRecipes.matchesKey(event.getKeyCode(), event.getScanCode());
        if (recipes || EmiConfig.viewUses.matchesKey(event.getKeyCode(), event.getScanCode())) {
            event.setCanceled(open(event.getScreen(), recipes));
        }
    }

    /** A left click on an item shows its recipes, a right click its uses. In the quest editor clicks belong to the editor. */
    private static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
        boolean recipes = event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT;
        if ((recipes || event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                && event.getScreen() instanceof QuestBookScreen book && !book.editing()) {
            event.setCanceled(open(book, recipes));
        }
    }

    private static boolean open(Screen screen, boolean recipes) {
        EmiStack stack = hovered(screen);
        if (stack.isEmpty()) {
            return false;
        }
        if (recipes) {
            EmiApi.displayRecipes(stack);
        } else {
            EmiApi.displayUses(stack);
        }
        if (Minecraft.getInstance().screen instanceof RecipeScreen opened) {
            questBook = screen;
            inventory = opened.old;
        }
        return true;
    }

    /** EMI opens the inventory below its recipes, and goes back to it; from the quest book it has to go back to the quest book. */
    private static void onOpening(ScreenEvent.Opening event) {
        if (questBook != null && event.getNewScreen() == inventory) {
            event.setNewScreen(questBook);
            questBook = null;
            inventory = null;
        }
    }

    private static EmiStack hovered(Screen screen) {
        return screen instanceof QuestBookScreen ? EmiStack.of(QuestPanelText.hovered()) : EmiStack.EMPTY;
    }
}
