package dev.fabmods.core.mixin.corequests;

import dev.nightbeam.corerpg.quests.book.Chapter;
import dev.nightbeam.corerpg.quests.book.Quest;
import dev.nightbeam.corerpg.quests.book.QuestLink;
import dev.nightbeam.corerpg.quests.book.QuestObject;
import dev.nightbeam.corerpg.quests.client.render.ShapeRenderer;
import dev.nightbeam.corerpg.quests.client.render.Theme;
import dev.nightbeam.corerpg.quests.progress.QuestLogic;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dependency lines from and to quest links in the chapter map. Core RPG - Quests Engine 1.1.0 draws them only between two
 * quests of the chapter; these look the same.
 */
@Pseudo
@Mixin(targets = "dev.nightbeam.corerpg.quests.client.screen.CanvasView")
abstract class CanvasViewMixin {
    @Shadow
    @Final
    private static float NODE;
    @Shadow
    private Chapter chapter;
    @Shadow
    private double zoom;

    @Shadow
    private float sx(double x) {
        throw new AssertionError();
    }

    @Shadow
    private float sy(double y) {
        throw new AssertionError();
    }

    @Shadow
    private double objX(QuestObject object) {
        throw new AssertionError();
    }

    @Shadow
    private double objY(QuestObject object) {
        throw new AssertionError();
    }

    @Inject(method = "renderLines", at = @At("TAIL"))
    private void fabcore$linesOfLinks(GuiGraphics g, QuestLogic logic, boolean editing, long time, CallbackInfo callback) {
        for (QuestLink link : chapter.links) {
            Quest linked = link.target();
            if (linked == null) {
                continue;
            }
            for (Quest quest : chapter.quests) {
                fabcore$line(g, logic, editing, time, link, linked, link.effectiveSize(), quest, quest, quest.effectiveSize());
                fabcore$line(g, logic, editing, time, quest, quest, quest.effectiveSize(), link, linked, link.effectiveSize());
            }
            for (QuestLink other : chapter.links) {
                Quest otherLinked = other.target();
                if (otherLinked != null) {
                    fabcore$line(g, logic, editing, time, link, linked, link.effectiveSize(), other, otherLinked, other.effectiveSize());
                }
            }
        }
    }

    /** The line from one place in the map to another, if the quest there depends on the quest here; as in renderLines. */
    @Unique
    private void fabcore$line(GuiGraphics g, QuestLogic logic, boolean editing, long time, QuestObject from, Quest dep, double fromSize,
                              QuestObject to, Quest quest, double toSize) {
        if (!quest.dependencies.contains(dep.id())) {
            return;
        }
        boolean hidden = quest.effectiveHideDependencyLines() || dep.hideDependentLines;
        if (!editing && (hidden || !logic.isVisible(dep) || !logic.isVisible(quest))) {
            return;
        }
        float x1 = sx(objX(from));
        float y1 = sy(objY(from));
        float x2 = sx(objX(to));
        float y2 = sy(objY(to));
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float r1 = (float) (fromSize * NODE * zoom / 2) + 1;
        float r2 = (float) (toSize * NODE * zoom / 2) + 2;
        if (length <= r1 + r2) {
            return;
        }
        float ax = x1 + dx / length * r1;
        float ay = y1 + dy / length * r1;
        float bx = x2 - dx / length * r2;
        float by = y2 - dy / length * r2;
        boolean depDone = logic.isCompleted(dep);
        boolean questDone = logic.isCompleted(quest);
        boolean open = !questDone && depDone && logic.areDependenciesMet(quest);
        int color = questDone ? Theme.withAlpha(Theme.SAGE, 0xA0)
                : open ? Theme.withAlpha(Theme.GOLD, 0xD0)
                : depDone ? Theme.withAlpha(Theme.SAGE, 0x80) : 0x70857870;
        if (hidden) {
            color = Theme.withAlpha(color, 0x40);
        }
        float scale = (float) zoom;
        float thickness = Math.max(1.2f, 1.8f * scale);
        if (open) {
            ShapeRenderer.line(g, ax, ay, bx, by, thickness, Theme.withAlpha(color, 0x50));
            ShapeRenderer.dashed(g, ax, ay, bx, by, thickness, 5 * scale + 2, 4 * scale + 2, (time % 100000) / 40f * scale, color);
        } else {
            ShapeRenderer.line(g, ax, ay, bx, by, thickness, color);
        }
        ShapeRenderer.arrowHead(g, bx, by, dx, dy, Math.max(5, 7 * scale), color);
    }
}
