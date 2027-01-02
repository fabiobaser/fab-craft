package dev.fabmods.core.compat.jei;

import com.mojang.blaze3d.platform.InputConstants;
import dev.fabmods.core.compat.corequests.QuestPanelText;
import dev.nightbeam.corerpg.quests.client.screen.QuestBookScreen;
import java.util.stream.Stream;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * The same for JEI as {@code compat/emi/QuestBookEmi} for EMI: the recipes and uses of the items in an open quest, with a
 * click on a task or reward, or with JEI's keys. JEI goes back to the quest book by itself. Needs the quest book's mod.
 */
final class QuestBookJei {
    private static boolean listening;

    private QuestBookJei() {
    }

    /** JEI is ready again after every reload; the listeners are needed once. */
    static void listen() {
        if (!listening) {
            listening = true;
            NeoForge.EVENT_BUS.addListener(QuestBookJei::onKey);
            NeoForge.EVENT_BUS.addListener(QuestBookJei::onClick);
        }
    }

    private static void onKey(ScreenEvent.KeyPressed.Pre event) {
        IJeiRuntime jei = FabCoreJeiPlugin.runtime();
        if (jei == null || !(event.getScreen() instanceof QuestBookScreen)) {
            return;
        }
        InputConstants.Key key = InputConstants.getKey(event.getKeyCode(), event.getScanCode());
        boolean recipes = jei.getKeyMappings().getShowRecipe().isActiveAndMatches(key);
        if (recipes || jei.getKeyMappings().getShowUses().isActiveAndMatches(key)) {
            event.setCanceled(open(recipes));
        }
    }

    /** A left click on an item shows its recipes, a right click its uses. In the quest editor clicks belong to the editor. */
    private static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
        boolean recipes = event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT;
        if ((recipes || event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                && event.getScreen() instanceof QuestBookScreen book && !book.editing()) {
            event.setCanceled(open(recipes));
        }
    }

    private static boolean open(boolean recipes) {
        IJeiRuntime jei = FabCoreJeiPlugin.runtime();
        ItemStack stack = QuestPanelText.hovered();
        if (jei == null || stack.isEmpty()) {
            return false;
        }
        var focuses = jei.getJeiHelpers().getFocusFactory();
        Stream<RecipeIngredientRole> roles = recipes
                ? Stream.of(RecipeIngredientRole.OUTPUT)
                : Stream.of(RecipeIngredientRole.INPUT, RecipeIngredientRole.CATALYST);
        jei.getGuiRuntime().getRecipesGui().show(roles
                .<IFocus<?>>map(role -> focuses.createFocus(role, VanillaTypes.ITEM_STACK, stack)).toList());
        return true;
    }
}
