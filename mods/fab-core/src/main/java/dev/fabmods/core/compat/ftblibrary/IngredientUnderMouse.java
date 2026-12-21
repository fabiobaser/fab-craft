package dev.fabmods.core.compat.ftblibrary;

import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.util.client.PositionedIngredient;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;

/**
 * The item or fluid of the task or reward (or of one of a task's valid items) under the mouse in the quest book of FTB Quests, a screen of FTB Library.
 * FTB Library tells JEI and REI about it, but not EMI; {@code compat/emi/FtbLibraryEmi} passes it on to EMI. Other
 * widgets, such as the quests on the chapter map, are left alone. Call only when FTB Library is loaded.
 */
public final class IngredientUnderMouse {
    /** FTB Quests' buttons of a task and of a reward, by name, so that Fab Core needs no FTB Quests to compile. */
    private static final Set<String> BUTTONS = Set.of(
            "dev.ftb.mods.ftbquests.client.gui.quests.TaskButton",
            "dev.ftb.mods.ftbquests.client.gui.quests.RewardButton",
            "dev.ftb.mods.ftbquests.client.gui.quests.ValidItemsScreen$ValidItemButton");

    private IngredientUnderMouse() {
    }

    /** What the task or reward under the mouse shows: an ItemStack, a FluidStack or another object, if anything. */
    public static Optional<Object> in(Screen screen) {
        if (!(screen instanceof IScreenWrapper wrapper)) {
            return Optional.empty();
        }
        BaseScreen gui = wrapper.getGui();
        // The open quest is a modal panel over the chapter map, not one of the screen's widgets
        Widget widget = gui.getTopModalPanel().map(IngredientUnderMouse::hoveredTaskOrReward)
                .orElseGet(() -> hoveredTaskOrReward(gui));
        return widget == null ? Optional.empty() : widget.getIngredientUnderMouse().map(PositionedIngredient::ingredient);
    }

    /**
     * The task or reward button under the mouse, or null. Only the button's own mouse-over counts: the panels around it
     * (the open quest lies over the chapter map) do not reliably say whether the mouse is over them, so all are searched.
     */
    private static Widget hoveredTaskOrReward(Panel panel) {
        for (Widget widget : panel.getWidgets()) {
            if (isTaskOrReward(widget)) {
                if (widget.isMouseOver()) {
                    return widget;
                }
            } else if (widget instanceof Panel inner) {
                Widget found = hoveredTaskOrReward(inner);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isTaskOrReward(Widget widget) {
        for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
            if (BUTTONS.contains(type.getName())) {
                return true;
            }
        }
        return false;
    }
}
