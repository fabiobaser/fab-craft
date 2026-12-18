package dev.fabmods.core.compat.emi.recipedump;

import java.nio.file.Path;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Chat output helpers. Must be called on the client thread. */
final class Chat {
    private Chat() {}

    private static MutableComponent prefix() {
        return Component.literal("[RecipeDump] ").withStyle(ChatFormatting.GOLD);
    }

    static void info(String text) {
        send(prefix().append(Component.literal(text).withStyle(ChatFormatting.GRAY)));
    }

    static void error(String text) {
        send(prefix().append(Component.literal(text).withStyle(ChatFormatting.RED)));
    }

    static void success(Path file, int recipes, int errors) {
        MutableComponent path = Component.literal(file.toString())
                .withStyle(Style.EMPTY
                        .withColor(ChatFormatting.AQUA)
                        .withUnderlined(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file.toString())));
        MutableComponent msg = prefix()
                .append(Component.literal("Export done: ").withStyle(ChatFormatting.GREEN))
                .append(path)
                .append(Component.literal(" | Recipes: " + recipes + " | Errors: " + errors)
                        .withStyle(errors == 0 ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        send(msg);
    }

    private static void send(Component component) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            mc.gui.getChat().addMessage(component);
        }
    }
}
