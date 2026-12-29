package dev.fabmods.ores.compat.xaero;

import dev.fabmods.ores.FabOresClient;
import dev.fabmods.ores.ModContent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import xaero.map.WorldMap;
import xaero.map.gui.GuiMap;

/** Xaero's World Map: marks for the veins the player knows, and a button at the bottom left that hides them. */
public final class XaeroVeins {
    private static boolean added;

    private XaeroVeins() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, event -> {
            // Not instanceof: GuiMap extends a class of XaeroLib, a jar inside the jar that the build does not see.
            if (!GuiMap.class.isInstance(event.getScreen())) {
                return;
            }
            if (!added && WorldMap.mapElementRenderHandler != null) {
                WorldMap.mapElementRenderHandler.add(new VeinRenderer());
                added = true;
            }
            event.addListener(new Toggle(24, event.getScreen().height - 24));
        });
    }

    private static class Toggle extends AbstractButton {
        private static final int SIZE = 20;
        private final ItemStack icon = ModContent.PROSPECTOR_HAMMER.get().getDefaultInstance();

        Toggle(int x, int y) {
            super(x, y, SIZE, SIZE, Component.empty());
            update();
        }

        private void update() {
            setMessage(Component.translatable(FabOresClient.SHOW_VEINS_ON_MAP.get() ? "fabores.map.hide" : "fabores.map.show"));
            setTooltip(Tooltip.create(getMessage()));
        }

        @Override
        public void onPress() {
            FabOresClient.SHOW_VEINS_ON_MAP.set(!FabOresClient.SHOW_VEINS_ON_MAP.get());
            FabOresClient.SHOW_VEINS_ON_MAP.save();
            update();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean on = FabOresClient.SHOW_VEINS_ON_MAP.get();
            graphics.fill(getX(), getY(), getX() + SIZE, getY() + SIZE, isHoveredOrFocused() ? 0xC0606060 : 0xC0202020);
            graphics.renderOutline(getX(), getY(), SIZE, SIZE, on ? 0xFFFFD048 : 0xFF808080);
            graphics.renderItem(icon, getX() + 2, getY() + 2);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
