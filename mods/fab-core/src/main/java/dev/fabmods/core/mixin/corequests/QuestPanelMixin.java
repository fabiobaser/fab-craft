package dev.fabmods.core.mixin.corequests;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.fabmods.core.compat.RecipeViewers;
import dev.fabmods.core.compat.corequests.QuestPanelText;
import dev.nightbeam.corerpg.quests.client.screen.QuestBookScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The open quest of Core RPG - Quests Engine: lines of the description may be JSON text components and can be clicked,
 * and the item under the mouse is noted for the recipe viewer. The mod has neither. No injection is required, so that another version
 * of the mod costs these two and not the start of the game.
 */
@Pseudo
@Mixin(targets = "dev.nightbeam.corerpg.quests.client.screen.QuestPanel", remap = false)
abstract class QuestPanelMixin {
    @Shadow
    @Final
    private QuestBookScreen screen;

    @WrapOperation(method = "renderDescription", at = @At(value = "INVOKE",
            target = "Ldev/nightbeam/corerpg/quests/util/TextUtil;format(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent fabcore$readComponent(String raw, Operation<MutableComponent> original) {
        MutableComponent component = QuestPanelText.component(raw);
        return component != null ? component : original.call(raw);
    }

    @WrapOperation(method = "renderDescription", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I"))
    private int fabcore$noteLine(GuiGraphics g, Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow,
                                 Operation<Integer> original, GuiGraphics graphics, boolean hidden, int top, int bottom,
                                 int mouseX, int mouseY) {
        if (y >= top && y + font.lineHeight <= bottom) { // not the lines scrolled out of the panel
            QuestPanelText.drawn(text, x, y);
        }
        return original.call(g, font, text, x, y, color, shadow);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;getTooltipFromItem(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private List<Component> fabcore$noteItem(Minecraft minecraft, ItemStack stack, Operation<List<Component>> original) {
        QuestPanelText.hover(stack);
        List<Component> lines = new ArrayList<>(original.call(minecraft, stack));
        if (!screen.editing() && RecipeViewers.isLoaded()) {
            lines.add(Component.translatable("fabcore.quest_book.recipes").withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void fabcore$clickLine(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> callback) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            Style style = QuestPanelText.clickable(Minecraft.getInstance().font, mouseX, mouseY);
            if (style != null && screen.handleComponentClicked(style)) {
                callback.setReturnValue(true);
            }
        }
    }
}
