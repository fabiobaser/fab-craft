package dev.fabmods.crops.compat.ldlib2;

import com.lowdragmc.lowdraglib2.client.scene.FBOWorldSceneRenderer;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.lowdraglib2.utils.virtuallevel.TrackedDummyWorld;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.block.CropSticksBlock;
import dev.fabmods.crops.block.CropSticksBlockEntity;
import dev.fabmods.crops.client.CrossbreedingScene;
import dev.fabmods.crops.crop.Crop;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * The crossbreeding setup in a small world of its own, drawn with the scene renderer of LDLib2: each parent ripe on its
 * soil, crossed crop sticks on the soil of the child between them.
 */
final class SetupScene implements CrossbreedingScene {
    /** How long one turn of the camera takes. */
    private static final long TURN_MILLIS = 16_000;
    private static final Vector3f CENTER = new Vector3f(0.5f, 1f, 0.5f);

    private final TrackedDummyWorld world = new TrackedDummyWorld();
    private final List<BlockPos> positions = new ArrayList<>();
    private FBOWorldSceneRenderer renderer;

    SetupScene(List<Holder.Reference<Crop>> parents, Holder.Reference<Crop> child) {
        BlockState sticks = ModContent.CROP_STICKS.get().defaultBlockState();
        addPlant(-1, parents.get(0), sticks);
        add(new BlockPos(0, 0, 0), new BlockInfo(soil(child)));
        add(new BlockPos(0, 1, 0), new BlockInfo(sticks.setValue(CropSticksBlock.CROSSED, true), true));
        addPlant(1, parents.get(1), sticks);
    }

    static void register() {
        CrossbreedingScene.setFactory(SetupScene::new);
    }

    private void addPlant(int x, Holder.Reference<Crop> crop, BlockState sticks) {
        add(new BlockPos(x, 0, 0), new BlockInfo(soil(crop)));
        add(new BlockPos(x, 1, 0), new BlockInfo(sticks, blockEntity -> {
            if (blockEntity instanceof CropSticksBlockEntity cropSticks) {
                cropSticks.plant(crop, crop.value().genome(), 1);
            }
        }));
    }

    private void add(BlockPos pos, BlockInfo info) {
        world.addBlock(pos, info);
        positions.add(pos);
    }

    /** The first soil block of the crop; farmland is wet. */
    private static BlockState soil(Holder.Reference<Crop> crop) {
        Block block = crop.value().soil().stream().findFirst().map(Holder::value).orElse(Blocks.FARMLAND);
        BlockState state = block.defaultBlockState();
        return state.hasProperty(FarmBlock.MOISTURE) ? state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE) : state;
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTick) {
        if (renderer == null) {
            int scale = (int) Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
            renderer = new FBOWorldSceneRenderer(world, width * scale, height * scale);
            renderer.setClearColor(0, 0, 0, 0);
            renderer.addRenderedBlocks(positions, null);
        }
        double turn = (System.currentTimeMillis() % TURN_MILLIS) / (double) TURN_MILLIS * 2 * Math.PI;
        renderer.setCameraLookAt(CENTER, 3.6, turn, Math.toRadians(35));
        graphics.flush();
        // The renderer of LDLib2 always leaves the scissor test on, behind the back of GlStateManager. Unless it is
        // restored, everything drawn afterwards, even the world, is cut off at the last scissor area.
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        try {
            renderer.drawScene(x, y, width, height, -1, -1);
        } finally {
            if (!scissor) {
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
            }
        }
        renderer.drawAsTexture().draw(graphics, -1, -1, x, y, width, height, partialTick);
    }
}
