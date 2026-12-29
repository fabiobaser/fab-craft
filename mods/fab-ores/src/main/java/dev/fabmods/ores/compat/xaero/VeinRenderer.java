package dev.fabmods.ores.compat.xaero;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fabmods.ores.FabOresClient;
import dev.fabmods.ores.prospecting.ClientVeins;
import dev.fabmods.ores.prospecting.KnownVeins.Known;
import dev.fabmods.ores.vein.Vein;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import xaero.map.WorldMapSession;
import xaero.map.element.render.ElementReader;
import xaero.map.element.render.ElementRenderInfo;
import xaero.map.element.render.ElementRenderLocation;
import xaero.map.element.render.ElementRenderProvider;
import xaero.map.element.render.ElementRenderer;
import xaero.map.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;

/** Draws the main ore of each known vein at its middle, with the vein's name when the mouse is over it. */
class VeinRenderer extends ElementRenderer<Known, VeinRenderer.Context, VeinRenderer> {
    /** Half the side of a mark in pixels of the window. */
    private static final int HALF = 16;

    /** The veins of the dimension the map shows, while they are drawn. */
    static class Context {
        private Iterator<Known> veins = Collections.emptyIterator();
    }

    VeinRenderer() {
        super(new Context(), new Provider(), new Reader());
    }

    @Override
    public boolean shouldRender(ElementRenderLocation location, boolean shadow) {
        return !shadow && location == ElementRenderLocation.WORLD_MAP && FabOresClient.SHOW_VEINS_ON_MAP.get();
    }

    @Override
    public void preRender(ElementRenderInfo info, MultiBufferSource.BufferSource buffers,
                          MultiTextureRenderTypeRendererProvider renderers, boolean shadow) {
    }

    @Override
    public void postRender(ElementRenderInfo info, MultiBufferSource.BufferSource buffers,
                           MultiTextureRenderTypeRendererProvider renderers, boolean shadow) {
    }

    @Override
    public void renderElementShadow(Known vein, boolean hovered, float optionalScale, double partialX, double partialY,
                                    ElementRenderInfo info, GuiGraphics graphics, MultiBufferSource.BufferSource buffers,
                                    MultiTextureRenderTypeRendererProvider renderers) {
    }

    @Override
    public boolean renderElement(Known vein, boolean hovered, double optionalDepth, float optionalScale, double partialX,
                                 double partialY, ElementRenderInfo info, GuiGraphics graphics, MultiBufferSource.BufferSource buffers,
                                 MultiTextureRenderTypeRendererProvider renderers) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(partialX, partialY, optionalDepth);
        pose.scale(2 * optionalScale, 2 * optionalScale, 1);
        int half = HALF / 2;
        graphics.fill(-half - 1, -half - 1, half + 1, half + 1, hovered ? 0xE0FFD048 : 0xA0000000);
        graphics.renderItem(icon(vein), -half, -half);
        if (hovered) {
            Font font = Minecraft.getInstance().font;
            Component name = Vein.name(vein.vein());
            int width = font.width(name);
            pose.translate(0, 0, 200); // in front of the item
            graphics.fill(-width / 2 - 2, half + 3, width / 2 + 3, half + 14, 0xE0000000);
            graphics.drawString(font, name, -width / 2, half + 5, 0xFFFFFF);
        }
        graphics.flush();
        pose.popPose();
        return true;
    }

    /** The vein's main ore. A vein that left the data packs gets raw iron. */
    private static ItemStack icon(Known vein) {
        var level = Minecraft.getInstance().level;
        return level == null ? ItemStack.EMPTY : level.registryAccess().lookupOrThrow(Vein.REGISTRY)
                .get(ResourceKey.create(Vein.REGISTRY, vein.vein()))
                .map(Holder::value)
                .map(type -> new ItemStack(type.ores().main()))
                .orElseGet(() -> new ItemStack(Items.RAW_IRON));
    }

    private static class Provider extends ElementRenderProvider<Known, Context> {
        @Override
        public void begin(ElementRenderLocation location, Context context) {
            var dimension = WorldMapSession.getCurrentSession().getMapProcessor().getMapWorld().getCurrentDimensionId();
            context.veins = ClientVeins.in(dimension).iterator();
        }

        @Override
        public boolean hasNext(ElementRenderLocation location, Context context) {
            return context.veins.hasNext();
        }

        @Override
        public Known getNext(ElementRenderLocation location, Context context) {
            return context.veins.next();
        }

        @Override
        public void end(ElementRenderLocation location, Context context) {
            context.veins = Collections.emptyIterator();
        }
    }

    private static class Reader extends ElementReader<Known, Context, VeinRenderer> {
        @Override
        public boolean isHidden(Known vein, Context context) {
            return false;
        }

        @Override
        public boolean isInteractable(ElementRenderLocation location, Known vein) {
            return true;
        }

        @Override
        public double getRenderX(Known vein, Context context, float partialTicks) {
            return vein.middle().getX() + 0.5;
        }

        @Override
        public double getRenderZ(Known vein, Context context, float partialTicks) {
            return vein.middle().getZ() + 0.5;
        }

        @Override
        public int getInteractionBoxLeft(Known vein, Context context, float partialTicks) {
            return -HALF;
        }

        @Override
        public int getInteractionBoxRight(Known vein, Context context, float partialTicks) {
            return HALF;
        }

        @Override
        public int getInteractionBoxTop(Known vein, Context context, float partialTicks) {
            return -HALF;
        }

        @Override
        public int getInteractionBoxBottom(Known vein, Context context, float partialTicks) {
            return HALF;
        }

        @Override
        public int getRenderBoxLeft(Known vein, Context context, float partialTicks) {
            return -HALF - 2;
        }

        @Override
        public int getRenderBoxRight(Known vein, Context context, float partialTicks) {
            return HALF + 2;
        }

        @Override
        public int getRenderBoxTop(Known vein, Context context, float partialTicks) {
            return -HALF - 2;
        }

        @Override
        public int getRenderBoxBottom(Known vein, Context context, float partialTicks) {
            return HALF + 2;
        }

        @Override
        public int getLeftSideLength(Known vein, Minecraft minecraft) {
            return 0;
        }

        @Override
        public String getMenuName(Known vein) {
            return Vein.name(vein.vein()).getString();
        }

        @Override
        public String getFilterName(Known vein) {
            return getMenuName(vein);
        }

        @Override
        public int getMenuTextFillLeftPadding(Known vein) {
            return 0;
        }

        @Override
        public int getRightClickTitleBackgroundColor(Known vein) {
            return 0xFF8A6A2A;
        }

        @Override
        public boolean shouldScaleBoxWithOptionalScale() {
            return true;
        }
    }
}
