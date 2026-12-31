package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ScrollerView;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.lowdraglib2.gui.util.DrawerHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Hatches view of a machine screen: a card for each hatch, inputs on the left and outputs on the right, with its type,
 * what it holds and how full it is. The client makes the cards from the list the server sends
 * ({@link MachineTabs#hatches}); while the hatches stay the same, only their contents are set anew, so the list keeps its
 * scroll position.
 */
final class HatchCards {
    /** Items a card shows; more are counted ("+3"). */
    private static final int ITEMS = 4;
    /** Room for the name of a fluid or chemical, as in the stylesheet ({@code fab-hatch-text}). */
    private static final int NAME_WIDTH = 78;

    private final HolderLookup.Provider registries;
    private final ScrollerView scroller = new ScrollerView();
    private final UIElement[] columns = {MachineScreens.element("fab-hatch-column"), MachineScreens.element("fab-hatch-column")};
    private final Label[] counts = {new Label(), new Label()};
    private final Label none = new Label();
    private final List<Card> cards = new ArrayList<>();
    private List<String> shown;

    HatchCards(UIElement view, HolderLookup.Provider registries) {
        this.registries = registries;
        UIElement titles = MachineScreens.element("fab-hatch-titles");
        for (int i = 0; i < 2; i++) {
            UIElement title = MachineScreens.element("fab-hatch-title");
            counts[i].addClass("fab-dim");
            title.addChildren(new Label().setText(Component.translatable(i == 0 ? "fabcore.hatch.input" : "fabcore.hatch.output")),
                    MachineScreens.element("fab-spacer"), counts[i]);
            titles.addChild(title);
        }
        scroller.addClass("fab-hatch-rows");
        UIElement row = MachineScreens.element("fab-hatch-columns");
        row.addChildren(columns);
        scroller.addScrollViewChild(row);
        none.setText(Component.translatable("fabcore.machine.tab.no_hatches"));
        none.addClass("fab-dim");
        view.addChildren(titles, MachineScreens.element("fab-rule"), none, scroller);
        MachineScreens.show(none, false);
    }

    void show(Tag tag) {
        ListTag list = tag instanceof ListTag l ? l : new ListTag();
        List<String> hatches = new ArrayList<>();
        for (Tag t : list) {
            CompoundTag row = (CompoundTag) t;
            hatches.add(row.getString("type") + row.getString("direction") + row.getLong("pos"));
        }
        if (!hatches.equals(shown)) {
            shown = hatches;
            cards.clear();
            int[] count = new int[2];
            for (UIElement column : columns) {
                column.clearAllChildren();
            }
            for (Tag t : list) {
                CompoundTag row = (CompoundTag) t;
                // The hatches without a direction serve both or feed the machine, except the ME Output Hatch.
                int side = row.getString("direction").equals(Hatches.OUTPUT) || row.getString("type").equals("me_output") ? 1 : 0;
                Card card = new Card(row);
                cards.add(card);
                columns[side].addChild(card.element);
                count[side]++;
            }
            for (int i = 0; i < 2; i++) {
                counts[i].setText(Component.literal(String.valueOf(count[i])));
            }
            MachineScreens.show(none, list.isEmpty());
            MachineScreens.show(scroller, !list.isEmpty());
        }
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).fill((CompoundTag) list.get(i));
        }
    }

    private final class Card {
        final UIElement element = MachineScreens.element("fab-hatch-card");
        private final Label percent = new Label();
        private final UIElement contents = MachineScreens.element("fab-hatch-contents");
        private final UIElement bar = MachineScreens.element("fab-meter");
        private final UIElement fill = MachineScreens.element("fab-meter-fill");
        private CompoundTag last;

        Card(CompoundTag row) {
            String type = row.getString("type");
            element.addClass("fab-type-" + type);
            Label name = new Label();
            name.setText(Component.translatable("fabcore.hatch.type." + type));
            name.addClass("fab-hatch-name");
            UIElement top = MachineScreens.element("fab-hatch-top");
            top.addChildren(name, percent);
            bar.addChild(fill);
            element.addChildren(MachineScreens.element("fab-stripe"), top, contents, bar);
        }

        void fill(CompoundTag row) {
            if (row.equals(last)) {
                return;
            }
            last = row;
            boolean known = row.contains("capacity");
            long amount = row.getLong("amount");
            long capacity = Math.max(1, row.getLong("capacity"));
            double part = Math.min(1, (double) amount / capacity);
            // "0%" only for an empty hatch
            percent.setText(known ? Component.translatable("fabcore.machine.progress", amount > 0 ? Math.max(1, Math.round(part * 100)) : 0)
                    : Component.empty());
            MachineTabs.setClass(percent, "fab-dim", amount == 0);
            MachineScreens.show(bar, known);
            fill.lss("width", String.format(Locale.ROOT, "%.1f%%", part * 100), StyleOrigin.INLINE);

            contents.clearAllChildren();
            ListTag items = row.getList("items", Tag.TAG_COMPOUND);
            if (amount == 0 && known) {
                contents.addChild(label(Component.translatable("fabcore.machine.tab.empty"), "fab-empty"));
            } else if (!items.isEmpty()) {
                for (int i = 0; i < Math.min(ITEMS, items.size()); i++) {
                    CompoundTag item = items.getCompound(i);
                    contents.addChild(new Icon(ItemStack.parseOptional(registries, item.getCompound("item")), item.getInt("count")));
                }
                if (items.size() > ITEMS) {
                    contents.addChild(label(Component.literal("+" + (items.size() - ITEMS)), "fab-dim"));
                }
            } else if (row.contains("fluid") || row.contains("sprite")) {
                FluidStack fluid = FluidStack.parseOptional(registries, row.getCompound("fluid"));
                Component name = row.contains("name") ? Component.Serializer.fromJson(row.getString("name"), registries) : fluid.getHoverName();
                contents.addChild(row.contains("sprite")
                        ? new Icon(ResourceLocation.parse(row.getString("sprite")), row.getInt("tint")) : new Icon(fluid));
                UIElement text = MachineScreens.element("fab-hatch-text");
                text.addChildren(label(shorten(name, NAME_WIDTH), "fab-hatch-name"),
                        label(Component.literal(MachineEnergy.fe(amount) + " " + row.getString("unit")), "fab-dim"));
                contents.addChild(text);
            } else if (row.contains("amount")) {
                contents.addChild(label(Component.literal(MachineEnergy.fe(amount) + " " + row.getString("unit")), null));
            }

            List<Component> tooltip = new ArrayList<>();
            if (row.contains("name")) {
                tooltip.add(Component.Serializer.fromJson(row.getString("name"), registries));
            } else if (row.contains("fluid")) {
                tooltip.add(FluidStack.parseOptional(registries, row.getCompound("fluid")).getHoverName());
            }
            if (known) {
                tooltip.add(MachineTabs.text(amount, row.getLong("capacity"), row.getString("unit")));
            }
            BlockPos pos = BlockPos.of(row.getLong("pos"));
            tooltip.add(Component.translatable("fabcore.machine.tab.hatch_pos", pos.getX(), pos.getY(), pos.getZ()));
            element.style(s -> s.tooltips(tooltip.toArray(Component[]::new)));
        }
    }

    /** A long name ends in "..."; the tooltip has all of it. */
    static Component shorten(Component name, int width) {
        var font = Minecraft.getInstance().font;
        String text = name.getString();
        return font.width(text) <= width ? name
                : Component.literal(font.plainSubstrByWidth(text, width - font.width("...")).stripTrailing() + "...");
    }

    private static Label label(Component text, String clazz) {
        Label label = new Label();
        label.setText(text);
        label.setOverflowVisible(false);
        if (clazz != null) {
            label.addClass(clazz);
        }
        return label;
    }

    /** An item with its number, or a sample of a fluid or chemical. No slot: the client alone makes these elements. */
    static final class Icon extends UIElement {
        private final ItemStack item;
        private final int count;
        private final FluidStack fluid;
        private final ResourceLocation sprite;
        private final int tint;

        private Icon(ItemStack item, int count, FluidStack fluid, ResourceLocation sprite, int tint) {
            this.item = item;
            this.count = count;
            this.fluid = fluid;
            this.sprite = sprite;
            this.tint = tint;
            addClass(item.isEmpty() ? "fab-sample" : "fab-item");
            if (!item.isEmpty()) {
                style(s -> s.tooltips(item.getHoverName()));
            }
        }

        Icon(ItemStack item, int count) {
            this(item, count, FluidStack.EMPTY, null, 0);
        }

        Icon(FluidStack fluid) {
            this(ItemStack.EMPTY, 0, fluid, null, 0);
        }

        Icon(ResourceLocation sprite, int tint) {
            this(ItemStack.EMPTY, 0, FluidStack.EMPTY, sprite, tint);
        }

        @Override
        public void drawBackgroundAdditional(GUIContext context) {
            super.drawBackgroundAdditional(context);
            float x = getContentX();
            float y = getContentY();
            if (!fluid.isEmpty()) {
                DrawerHelper.drawFluidForGui(context.graphics, fluid, x, y, getContentWidth(), getContentHeight(), -1);
                return;
            }
            GuiGraphics graphics = context.graphics;
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0);
            if (sprite != null) {
                var texture = context.mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(sprite);
                graphics.flush(); // blit draws at once, so what is behind it has to be drawn before
                RenderSystem.disableDepthTest();
                graphics.blit(0, 0, 0, (int) getContentWidth(), (int) getContentHeight(), texture,
                        (tint >> 16 & 255) / 255F, (tint >> 8 & 255) / 255F, (tint & 255) / 255F, 1F);
            } else if (!item.isEmpty()) {
                graphics.pose().translate(0, 0, -200); // as LDLib2's slots do, below tooltips
                DrawerHelper.drawItemStack(graphics, item, 0, 0, -1, count <= 1 ? "" : count < 1000 ? String.valueOf(count) : count / 1000 + "k");
            }
            graphics.pose().popPose();
        }
    }
}
