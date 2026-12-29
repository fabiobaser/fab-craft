package dev.fabmods.core.mixin.corequests;

import dev.fabmods.core.compat.corequests.QuestPanelText;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forgets what the open quest showed at the start of every frame, also when no quest is open any more. */
@Pseudo
@Mixin(targets = "dev.nightbeam.corerpg.quests.client.screen.QuestBookScreen")
abstract class QuestBookScreenMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void fabcore$newFrame(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
        QuestPanelText.clear();
    }
}
