package dev.fabmods.crops.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fabmods.crops.analyzer.SelectedPlant;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Marks the plants that are selected on the Crop Analyzer, as long as the player holds it. */
final class SelectionHighlight {
    private static final float RED = 0.35F;
    private static final float GREEN = 1;
    private static final float BLUE = 0.35F;
    private static final float FILL_ALPHA = 0.25F;

    private SelectionHighlight() {}

    static void render(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
                || minecraft.player == null
                || minecraft.level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        PoseStack pose = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        for (SelectedPlant selected : SelectedPlant.heldBy(minecraft.player)) {
            BlockPos pos = selected.pos().pos();
            // The selection itself is updated with a delay after the plant is gone.
            if (selected.pos().dimension() != minecraft.level.dimension()
                    || !(minecraft.level.getBlockEntity(pos) instanceof CropSticksBlockEntity sticks)
                    || !sticks.hasPlant()) {
                continue;
            }
            // Slightly larger than the block, so that it does not flicker.
            AABB box = new AABB(pos).inflate(0.005).move(camera.reverse());
            DebugRenderer.renderFilledBox(pose, buffers, box, RED, GREEN, BLUE, FILL_ALPHA);
            LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()), box, RED, GREEN, BLUE, 1);
        }
        buffers.endBatch(RenderType.debugFilledBox());
        buffers.endBatch(RenderType.lines());
    }
}
