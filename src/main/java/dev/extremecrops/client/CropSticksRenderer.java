package dev.extremecrops.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.extremecrops.block.CropSticksBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Draws the planted crop with the model of its {@code plant} block. The sticks are a normal block model. */
public class CropSticksRenderer implements BlockEntityRenderer<CropSticksBlockEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public CropSticksRenderer(BlockEntityRendererProvider.Context context) {
        blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(
            CropSticksBlockEntity sticks,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay) {
        sticks.crop().ifPresent(crop -> blockRenderer.renderSingleBlock(
                crop.plantState(sticks.progress()), poseStack, buffers, light, overlay));
    }
}
