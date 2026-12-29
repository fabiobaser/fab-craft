package dev.fabmods.ores.compat.emi;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.ores.vein.Vein;
import dev.fabmods.ores.vein.VeinSample;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4f;

/** A cut through a vein, block by block. The tooltip names the block under the mouse. */
class SlicePicture {
    private final Map<BlockPos, Block> ores;
    private final Block rock;
    private final int block;
    private final int columns;
    private final int rows;

    /**
     * @param block    side of a block in the picture, in pixels
     * @param maxWidth in pixels; a wider vein is cut off at both sides
     */
    SlicePicture(Vein vein, VeinSample sample, int block, int maxWidth) {
        this.block = block;
        ores = sample.slice();
        rock = vein.layer().value().replace().stream().findFirst().map(Holder::value).orElse(Blocks.STONE);
        // One more block of rock on each side
        int reach = 1 + ores.keySet().stream().mapToInt(pos -> Math.abs(pos.getX())).max().orElse(0);
        int height = 1 + ores.keySet().stream().mapToInt(pos -> Math.abs(pos.getY())).max().orElse(0);
        columns = Math.min(2 * reach + 1, maxWidth / block);
        rows = 2 * height + 1;
    }

    int width() {
        return columns * block;
    }

    int height() {
        return rows * block;
    }

    void add(WidgetHolder widgets, int x, int y) {
        widgets.addDrawable(x, y, width(), height(), (graphics, mouseX, mouseY, delta) -> draw(graphics))
                .tooltip((mouseX, mouseY) -> List.of(ClientTooltipComponent.create(
                        at(Mth.clamp((mouseX - x) / block, 0, columns - 1), Mth.clamp((mouseY - y) / block, 0, rows - 1))
                                .getName().getVisualOrderText())));
    }

    private Block at(int column, int row) {
        return ores.getOrDefault(new BlockPos(column - columns / 2, rows / 2 - row, 0), rock);
    }

    /** All blocks in one go, because they are many. */
    private void draw(GuiGraphics graphics) {
        graphics.flush();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        var models = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper();
        Matrix4f pose = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < rows; row++) {
                TextureAtlasSprite sprite = models.getParticleIcon(at(column, row).defaultBlockState());
                int x = column * block;
                int y = row * block;
                buffer.addVertex(pose, x, y, 0).setUv(sprite.getU0(), sprite.getV0());
                buffer.addVertex(pose, x, y + block, 0).setUv(sprite.getU0(), sprite.getV1());
                buffer.addVertex(pose, x + block, y + block, 0).setUv(sprite.getU1(), sprite.getV1());
                buffer.addVertex(pose, x + block, y, 0).setUv(sprite.getU1(), sprite.getV0());
            }
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
}
