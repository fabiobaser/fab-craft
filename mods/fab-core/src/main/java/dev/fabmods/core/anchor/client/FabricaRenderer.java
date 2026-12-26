package dev.fabmods.core.anchor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.anchor.FabricaEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

/** Draws the <i>Fabrica</i> over the Anchor as boxes with block textures, and the beam that holds her. */
public class FabricaRenderer extends EntityRenderer<FabricaEntity> {
    /** The middle of the ship over the tip of the mast, at the start of the descent and at rest. */
    private static final float HIGH = 200;
    private static final float REST = 22;
    private static final int BEAM = 0xFFB9F8FF;

    private static final String HULL = "minecraft:block/white_concrete";
    private static final String PLATE = "minecraft:block/light_gray_concrete";
    private static final String DARK = "minecraft:block/gray_concrete";
    private static final String GLOW = "minecraft:block/shroomlight";
    private static final String WINDOW = "minecraft:block/light_blue_stained_glass";

    /** From and to in blocks, x along the ship with the bow at +x. */
    private record Box(String texture, boolean bright, float x0, float y0, float z0, float x1, float y1, float z1) {
    }

    private static final Box[] SHIP = {
            new Box(HULL, false, -15, -2, -3.5F, 15, 3, 3.5F),
            new Box(HULL, false, 15, -1.5F, -2.5F, 21, 2, 2.5F), // bow
            new Box(PLATE, false, 21, -1, -1.5F, 24, 1, 1.5F),
            new Box(DARK, false, -20, -3, -5, -14, 4, 5), // engines, burned out but for a glow
            new Box(GLOW, true, -20.5F, -2, -4, -20, 0, -1),
            new Box(GLOW, true, -20.5F, -2, 1, -20, 0, 4),
            new Box(DARK, false, -21, 1, -3, -20, 3, 3),
            new Box(DARK, false, -12, -1, -8, 6, 0, 8), // the platform the lander is missing from
            new Box(PLATE, false, -8, 3, -2, 1, 6, 2), // bridge
            new Box(WINDOW, true, 1, 4.2F, -1.5F, 1.2F, 5.4F, 1.5F),
            new Box(DARK, false, -11, -2.5F, -4, -8, 3.5F, 4), // frames over the holds
            new Box(DARK, false, -5, -2.5F, -4, -2, 3.5F, 4),
            new Box(DARK, false, 1.5F, -2.5F, -4, 4.5F, 3.5F, 4),
            new Box(DARK, false, 8, -2.5F, -4, 11, 3.5F, 4),
            new Box(GLOW, true, -1.5F, -2.3F, -1.5F, 1, -2, 1.5F), // where the beam takes hold
    };

    public FabricaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static final class Registration {
        @SubscribeEvent
        static void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModContent.FABRICA.get(), FabricaRenderer::new);
        }
    }

    @Override
    public boolean shouldRender(FabricaEntity ship, Frustum frustum, double x, double y, double z) {
        return true; // far larger than its hitbox
    }

    @Override
    public ResourceLocation getTextureLocation(FabricaEntity ship) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    public void render(FabricaEntity ship, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        long time = ship.level().getGameTime();
        float down = ship.descent(partialTick);
        float height = HIGH + (REST - HIGH) * down;
        if (down >= 1) {
            height += (float) Math.sin((time % 400 + partialTick) / 400 * Math.PI * 2) * 0.25F; // the beam gives a little
        }

        pose.pushPose();
        pose.translate(-0.5, 0, -0.5);
        BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1, time, 0,
                Math.max(1, (int) (height - 2)), BEAM, 0.4F, 0.7F);
        pose.popPose();

        pose.pushPose();
        pose.translate(0, height, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(-6 * (1 - down))); // bow down on the way
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        int day = LightTexture.pack(0, 15);
        for (Box box : SHIP) {
            TextureAtlasSprite sprite = atlas.apply(ResourceLocation.parse(box.texture()));
            for (Direction side : Direction.values()) {
                side(pose.last(), buffer, sprite, box, side, box.bright() ? LightTexture.FULL_BRIGHT : day);
            }
        }
        pose.popPose();
    }

    /** One side of a box, in tiles of one block so that the texture keeps its size. */
    private static void side(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, Box box, Direction side, int light) {
        Vector3f from = new Vector3f(box.x0(), box.y0(), box.z0());
        Vector3f to = new Vector3f(box.x1(), box.y1(), box.z1());
        int n = side.getAxis().ordinal();
        int a = (n + 1) % 3;
        int b = (n + 2) % 3;
        boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        float at = positive ? to.get(n) : from.get(n);
        for (float s = from.get(a); s < to.get(a); s++) {
            for (float t = from.get(b); t < to.get(b); t++) {
                float w = Math.min(1, to.get(a) - s);
                float h = Math.min(1, to.get(b) - t);
                // counterclockwise seen from outside: a, b, n are a right-handed system
                for (int i = 0; i < 4; i++) {
                    int corner = positive ? i : 3 - i;
                    float u = corner == 1 || corner == 2 ? w : 0;
                    float v = corner >= 2 ? h : 0;
                    Vector3f p = new Vector3f();
                    p.setComponent(n, at);
                    p.setComponent(a, s + u);
                    p.setComponent(b, t + v);
                    buffer.addVertex(pose, p.x, p.y, p.z).setColor(-1).setUv(sprite.getU(u), sprite.getV(v))
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                            .setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
                }
            }
        }
    }
}
