package dev.fabmods.core.projector.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.projector.BuildMachinePayload;
import dev.fabmods.core.projector.LayerMode;
import dev.fabmods.core.projector.ProjectorShape;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Everything the Machine Projector does on the client: opens its screen, keeps the hologram, draws it and moves its
 * layer with Shift and the mouse wheel.
 */
@EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ProjectorClient {
    /** How see-through the ghost blocks are, 0 to 1. */
    private static final float GHOST_ALPHA = 0.45F;

    @Nullable
    private static Hologram hologram;
    /** What the screen shows when it opens again: the machine and the layers last chosen. */
    @Nullable
    private static ProjectorShape lastShape;
    private static LayerMode lastMode = LayerMode.ALL;
    private static int lastLayer;
    private static boolean creativeBuild;

    private ProjectorClient() {
    }

    // ---- what the item does ----

    /** A right-click in the air: opens the screen; with Shift, takes the hologram away. */
    public static void onUse(boolean sneaking) {
        if (sneaking) {
            clear(true);
        } else {
            ProjectorScreen.open();
        }
    }

    /** A right-click on a block: places the hologram if one waits for it, otherwise opens the screen. */
    public static void onUseOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (hologram != null && hologram.isPlacing() && player != null) {
            hologram.place(context.getLevel(), context.getClickedPos(), context.getClickedFace(), player);
            if (hologram.creative && player.isCreative()) {
                // Creative Build: the server builds the whole machine, there is no hologram to keep.
                PacketDistributor.sendToServer(new BuildMachinePayload(hologram.shape.id(), hologram.controllerPos(), hologram.wantedFacing()));
                hologram = null;
            } else {
                player.displayClientMessage(Component.translatable("fabcore.projector.placed", hologram.shape.name()), true);
            }
        } else {
            onUse(context.getPlayer() != null && context.getPlayer().isShiftKeyDown());
        }
    }

    /** Called by the screen: the next click on a block puts this machine's hologram there. */
    static void startPlacing(ProjectorShape shape, LayerMode mode, int layer, boolean creative) {
        hologram = new Hologram(shape, mode, layer, creative);
        remember(shape, mode, layer);
    }

    static void remember(ProjectorShape shape, LayerMode mode, int layer) {
        lastShape = shape;
        lastMode = mode;
        lastLayer = layer;
    }

    static void clear(boolean message) {
        if (hologram != null && message) {
            Minecraft.getInstance().player.displayClientMessage(Component.translatable("fabcore.projector.cleared"), true);
        }
        hologram = null;
    }

    static boolean creativeBuild() {
        return creativeBuild;
    }

    static void creativeBuild(boolean on) {
        creativeBuild = on;
    }

    static boolean hasHologram() {
        return hologram != null;
    }

    @Nullable
    static ProjectorShape lastShape() {
        return lastShape;
    }

    static LayerMode lastMode() {
        return lastMode;
    }

    static int lastLayer() {
        return lastLayer;
    }

    private static boolean holdsProjector(Player player) {
        return player.getMainHandItem().is(ModContent.MACHINE_PROJECTOR.get())
                || player.getOffhandItem().is(ModContent.MACHINE_PROJECTOR.get());
    }

    // ---- events ----

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (hologram == null || minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (hologram.isPlacing()) {
            if (holdsProjector(minecraft.player) && minecraft.player.tickCount % 10 == 0) {
                minecraft.player.displayClientMessage(Component.translatable(
                        hologram.creative ? "fabcore.projector.placing_creative" : "fabcore.projector.placing"), true);
            }
        } else if (minecraft.player.tickCount % 20 == 0 && hologram.isComplete(minecraft.level)) {
            minecraft.player.displayClientMessage(Component.translatable("fabcore.projector.complete", hologram.shape.name()), true);
            hologram = null;
        }
    }

    /** Shift and the mouse wheel move the layer of the placed hologram while the projector is in hand. */
    @SubscribeEvent
    static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (hologram == null || minecraft.player == null || minecraft.screen != null
                || !minecraft.player.isShiftKeyDown() || !holdsProjector(minecraft.player)) {
            return;
        }
        int delta = event.getScrollDeltaY() > 0 ? 1 : -1;
        hologram.stepLayer(delta);
        remember(hologram.shape, hologram.mode, hologram.layer);
        minecraft.player.displayClientMessage(Component.translatable("fabcore.projector.layer",
                hologram.layer + 1, hologram.shape.height()), true);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (hologram == null || hologram.isPlacing() || minecraft.level == null) {
            return;
        }
        List<Hologram.Missing> missing = hologram.missing(minecraft.level);
        if (missing.isEmpty()) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        RenderType ghost = RenderType.translucentMovingBlock();
        MultiBufferSource ghosts = type -> new AlphaConsumer(buffers.getBuffer(ghost), GHOST_ALPHA);
        // First the ghost blocks, then the outlines: asking the buffer source for another render type ends the
        // builder of the last one, so a consumer must not be kept across the two.
        for (Hologram.Missing block : missing) {
            if (block.wrong()) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(block.pos().getX() - camera.x, block.pos().getY() - camera.y, block.pos().getZ() - camera.z);
            minecraft.getBlockRenderer().renderSingleBlock(block.state(), poseStack, ghosts,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        buffers.endBatch(ghost);
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (Hologram.Missing block : missing) {
            poseStack.pushPose();
            poseStack.translate(block.pos().getX() - camera.x, block.pos().getY() - camera.y, block.pos().getZ() - camera.z);
            // Cyan for a missing block, red for a block that stands there but is the wrong one.
            LevelRenderer.renderLineBox(poseStack, lines, new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).deflate(0.002),
                    block.wrong() ? 1.0F : 0.35F, block.wrong() ? 0.25F : 0.9F, block.wrong() ? 0.2F : 1.0F, 0.85F);
            poseStack.popPose();
        }
        buffers.endBatch(RenderType.lines());
    }
}
