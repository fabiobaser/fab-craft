package dev.fabmods.crops.compat.emi;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.fabmods.crops.client.CrossbreedingScene;
import net.minecraft.client.gui.GuiGraphics;

/** Shows a {@link CrossbreedingScene} in a recipe view. */
class SceneWidget extends Widget {
    private final CrossbreedingScene scene;
    private final Bounds bounds;

    SceneWidget(CrossbreedingScene scene, int x, int y, int width, int height) {
        this.scene = scene;
        this.bounds = new Bounds(x, y, width, height);
    }

    @Override
    public Bounds getBounds() {
        return bounds;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        scene.render(graphics, bounds.x(), bounds.y(), bounds.width(), bounds.height(), delta);
    }
}
