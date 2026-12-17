package dev.fabmods.crops.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.block.WeedsBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws the planted crop with the model of its {@code plant} block, and the weeds that climb up the sticks with the model
 * of the weeds block. An infested plant has fully grown weeds around it. The sticks and the mulch are a normal block
 * model.
 */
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
        if (sticks.hasWeeds() || sticks.isInfested()) {
            int age = sticks.hasWeeds() ? sticks.weedStage() : WeedsBlock.MAX_AGE;
            blockRenderer.renderSingleBlock(ModContent.WEEDS.get().withAge(age), poseStack, buffers, light, overlay);
        }
        sticks.crop().ifPresent(crop -> blockRenderer.renderSingleBlock(
                crop.plantState(sticks.progress()), poseStack, buffers, light, overlay));
    }
}
