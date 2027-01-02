package dev.fabmods.core.compat.corequests;

import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * What the open quest of Core RPG - Quests Engine shows, noted anew in every frame by {@code mixin/corequests}: the lines
 * of its description that can be clicked, and the item of the task or reward under the mouse (for the recipe keys
 * of EMI and JEI, {@code QuestBookEmi} and {@code QuestBookJei}). Client only; needs none of the mod's classes.
 */
public final class QuestPanelText {
    private record Line(FormattedCharSequence text, int x, int y) {
    }

    private static final List<Line> LINES = new ArrayList<>();
    private static ItemStack hovered = ItemStack.EMPTY;

    private QuestPanelText() {
    }

    /** A new frame: forget the last one. */
    public static void clear() {
        LINES.clear();
        hovered = ItemStack.EMPTY;
    }

    /** A description line that is a JSON text component (a link into the guide book), or null for the mod's own text. */
    public static MutableComponent component(String raw) {
        var level = Minecraft.getInstance().level;
        if (level == null || !raw.startsWith("{\"")) {
            return null;
        }
        try {
            return Component.Serializer.fromJson(raw, level.registryAccess());
        } catch (JsonParseException e) {
            return null;
        }
    }

    public static void drawn(FormattedCharSequence text, int x, int y) {
        LINES.add(new Line(text, x, y));
    }

    /** The style of the text at this place if a click on it does something, else null. */
    public static Style clickable(Font font, double mouseX, double mouseY) {
        for (Line line : LINES) {
            if (mouseX >= line.x && mouseY >= line.y && mouseY < line.y + font.lineHeight) {
                Style style = font.getSplitter().componentStyleAtWidth(line.text, (int) (mouseX - line.x));
                if (style != null && style.getClickEvent() != null) {
                    return style;
                }
            }
        }
        return null;
    }

    public static void hover(ItemStack stack) {
        hovered = stack;
    }

    public static ItemStack hovered() {
        return hovered;
    }
}
