package dev.fabmods.crops.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fabmods.crops.analyzer.BreedingSticks;
import dev.fabmods.crops.analyzer.SelectedPlant;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Marks what is selected on the Crop Analyzer, as long as the player holds it: the parents in blue and the crossed sticks
 * of the child in green.
 */
final class SelectionHighlight {
    private static final float[] PARENT = {0.35F, 0.6F, 1};
    private static final float[] CHILD = {0.35F, 1, 0.35F};
    private static final float FILL_ALPHA = 0.25F;

    private SelectionHighlight() {}

    static void render(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
                || minecraft.player == null
                || level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        PoseStack pose = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        for (SelectedPlant selected : SelectedPlant.heldBy(minecraft.player)) {
            // The selection itself is updated with a delay after the plant is gone.
            if (isHere(level, selected.pos())
                    && level.getBlockEntity(selected.pos().pos()) instanceof CropSticksBlockEntity sticks
                    && sticks.hasPlant()) {
                box(pose, buffers, camera, selected.pos().pos(), PARENT);
            }
        }
        BreedingSticks.heldBy(minecraft.player)
                .filter(sticks -> isHere(level, sticks) && BreedingSticks.isAt(level, sticks.pos()))
                .ifPresent(sticks -> box(pose, buffers, camera, sticks.pos(), CHILD));
        buffers.endBatch(RenderType.debugFilledBox());
        buffers.endBatch(RenderType.lines());
    }

    private static boolean isHere(ClientLevel level, GlobalPos pos) {
        return pos.dimension() == level.dimension();
    }

    private static void box(
            PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 camera, BlockPos pos, float[] color) {
        // Slightly larger than the block, so that it does not flicker.
        AABB box = new AABB(pos).inflate(0.005).move(camera.reverse());
        DebugRenderer.renderFilledBox(pose, buffers, box, color[0], color[1], color[2], FILL_ALPHA);
        LevelRenderer.renderLineBox(
                pose, buffers.getBuffer(RenderType.lines()), box, color[0], color[1], color[2], 1);
    }
}
