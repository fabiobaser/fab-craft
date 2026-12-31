package dev.fabmods.core.projector.client;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Scene;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ScrollerView;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextField;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Toggle;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.style.StyleOrigin;
import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.lowdraglib2.utils.virtuallevel.TrackedDummyWorld;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.gui.FabGui;
import dev.fabmods.core.multiblock.MachineScreens;
import dev.fabmods.core.projector.LayerMode;
import dev.fabmods.core.projector.ProjectorShape;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;

/**
 * The screen of the Machine Projector (mockup in {@code docs/design/machine-projector}): a searchable list of every
 * Fab Core multiblock, and for the chosen one a 3D view, the layers, the blocks it needs and the toolbar.
 * The look is that of the machine screens ({@link MachineScreens#STYLESHEET}) with {@value #STYLESHEET} on top.
 */
final class ProjectorScreen {
    static final ResourceLocation STYLESHEET = FabCore.id("lss/projector.lss");
    private static final ResourceLocation BASE_STYLESHEET = ResourceLocation.parse("ldlib2:lss/mc.lss");
    /** Where the dummy world of the 3D view starts; the shapes are built from this height up. */
    private static final int ORIGIN_Y = 50;

    private final List<ProjectorShape> shapes = ProjectorShape.all();
    private final Map<ResourceLocation, TrackedDummyWorld> worlds = new HashMap<>();
    private ProjectorShape selected;
    private LayerMode mode;
    private int layer;
    private String query = "";

    private final ScrollerView list = new ScrollerView();
    private final Label count = new Label();
    private final Scene scene = new Scene();
    private final Label name = new Label();
    private final Label info = new Label();
    private final Label view = new Label();
    private final Label layerText = new Label();
    private final ScrollerView layerColumn = new ScrollerView();
    private final Label blockCount = new Label();
    private final ScrollerView materials = new ScrollerView();
    private final Map<LayerMode, Button> modeButtons = new HashMap<>();
    private Button place;

    // The size of the screen follows the window: 80 % of its height. Sizes in GUI pixels.
    /** The same as in the stylesheet. */
    private static final int LIST_WIDTH = 126;

    private final int panelWidth;
    private final int panelHeight;
    private final int bodyHeight;
    private final int sideWidth;
    private final int layersHeight;
    private final int materialsHeight;

    static void open() {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        ProjectorScreen screen = new ProjectorScreen();
        Minecraft.getInstance().setScreen(new ModularUIScreen(ModularUI.of(screen.build()),
                Component.translatable("item.fabcore.machine_projector")));
    }

    private ProjectorScreen() {
        var window = Minecraft.getInstance().getWindow();
        panelHeight = Math.max(200, (int) (window.getGuiScaledHeight() * 0.8F));
        panelWidth = Math.max(320, Math.min((int) (window.getGuiScaledWidth() * 0.85F), (int) (panelHeight * 2.4F)));
        bodyHeight = panelHeight - 36;
        sideWidth = Math.max(96, (int) (panelWidth * 0.25F));
        layersHeight = bodyHeight * 2 / 5;
        materialsHeight = bodyHeight - layersHeight - 57;
        ProjectorShape last = ProjectorClient.lastShape();
        selected = last != null && shapes.stream().anyMatch(shape -> shape.id().equals(last.id())) ? last
                : shapes.isEmpty() ? null : shapes.get(0);
        mode = ProjectorClient.lastMode();
        layer = ProjectorClient.lastLayer();
    }

    private UI build() {
        UIElement root = element("fab-machine");
        root.addClass("fab-projector");
        size(root, "width", panelWidth);
        size(root, "height", panelHeight);

        for (String side : List.of("fab-light-top", "fab-light-bottom")) {
            UIElement light = element(side);
            size(light, "left", (panelWidth - 82) / 2);
            root.addChild(light);
        }

        UIElement header = element("fab-header");
        header.addChild(new Label().setText(Component.translatable("item.fabcore.machine_projector")));
        header.addChild(element("fab-spacer"));
        header.addChild(new Label().setText(Component.translatable("fabcore.projector.hint")).addClass("fab-dim"));
        root.addChild(header);

        UIElement body = element("fab-projector-body");
        size(body, "height", bodyHeight);
        body.addChild(listColumn());
        body.addChild(detail());
        root.addChild(body);

        List<Stylesheet> sheets = new ArrayList<>();
        for (ResourceLocation id : List.of(BASE_STYLESHEET, MachineScreens.STYLESHEET, STYLESHEET)) {
            Stylesheet sheet = StylesheetManager.INSTANCE.getStylesheet(id);
            if (sheet != null) {
                sheets.add(sheet);
            }
        }
        UI ui = UI.of(root, sheets);
        select(selected);
        refreshList();
        return ui;
    }

    // ---- the list ----

    private UIElement listColumn() {
        UIElement column = element("fab-projector-list");
        TextField search = new TextField();
        search.addClass("fab-search");
        search.setAnyString();
        search.textFieldStyle(style -> style.placeholder(Component.translatable("fabcore.projector.search")));
        search.setValue("", false);
        search.setTextResponder(text -> {
            query = text.trim().toLowerCase(Locale.ROOT);
            refreshList();
        });
        column.addChild(search);
        list.addClass("fab-machine-list");
        size(list, "height", bodyHeight - 31);
        column.addChild(list);
        count.addClass("fab-dim");
        column.addChild(count);
        return column;
    }

    private void refreshList() {
        list.clearAllScrollViewChildren();
        int shown = 0;
        for (ProjectorShape shape : shapes) {
            if (!matches(shape)) {
                continue;
            }
            shown++;
            UIElement row = element("fab-machine-row");
            if (shape == selected) {
                row.addClass("fab-selected");
            }
            ItemSlot icon = new ItemSlot();
            icon.addClass("fab-machine-icon");
            icon.setItem(shape.definition().asStack());
            UIElement text = element("fab-machine-text");
            text.addChild(new Label().setText(FabGui.fitting(shape.name(), LIST_WIDTH - 33)).addClass("fab-machine-name"));
            text.addChild(new Label().setText(subtitle(shape)).addClasses("fab-machine-sub", "fab-dim"));
            row.addChildren(icon, text);
            row.addEventListener(UIEvents.CLICK, e -> {
                select(shape);
                refreshList();
            });
            list.addScrollViewChild(row);
        }
        if (shown == 0) {
            list.addScrollViewChild(new Label().setText(Component.translatable("fabcore.projector.no_match", query))
                    .addClass("fab-empty"));
        }
        count.setText(Component.translatable("fabcore.projector.count", shown, shapes.size()));
    }

    private boolean matches(ProjectorShape shape) {
        return query.isEmpty() || (shape.name().getString() + " " + subtitle(shape).getString()).toLowerCase(Locale.ROOT).contains(query);
    }

    private static Component subtitle(ProjectorShape shape) {
        Component size = Component.literal(shape.width() + "×" + shape.height() + "×" + shape.depth());
        return shape.stage() == 0 ? size : Component.translatable("fabcore.projector.stage", shape.stage()).append(" · ").append(size);
    }

    // ---- the detail ----

    private UIElement detail() {
        UIElement detail = element("fab-projector-detail");
        UIElement main = element("fab-detail-main");
        UIElement head = element("fab-detail-head");
        info.addClass("fab-dim");
        head.addChildren(name, element("fab-spacer"), info);
        UIElement viewport = element("fab-viewport");
        scene.addClass("fab-scene");
        // Hovering a block of the preview shows its name as a tooltip.
        scene.setIntractable(true).setShowHoverBlockTips(true).setRenderSelect(true);
        view.addClass("fab-view-text");
        viewport.addChildren(scene, view);
        addCreativeBuild(viewport);
        main.addChildren(head, viewport, toolbar());

        UIElement side = element("fab-detail-side");
        size(side, "width", sideWidth);
        UIElement layersHead = element("fab-detail-head");
        layerText.addClass("fab-layer-text");
        layersHead.addChildren(new Label().setText(Component.translatable("fabcore.projector.layers")), element("fab-spacer"), layerText);
        UIElement blocksHead = element("fab-detail-head");
        blockCount.addClass("fab-dim");
        blocksHead.addChildren(new Label().setText(Component.translatable("fabcore.projector.blocks")), element("fab-spacer"), blockCount);
        materials.addClass("fab-materials");
        size(materials, "height", materialsHeight);
        side.addChildren(layersHead, modes(), layers(), blocksHead, materials);
        detail.addChildren(main, side);
        return detail;
    }

    private UIElement modes() {
        UIElement modes = element("fab-modes");
        for (LayerMode each : LayerMode.values()) {
            Button button = new Button();
            button.addClass("fab-mode");
            button.setText(Component.translatable("fabcore.projector.mode." + each.name().toLowerCase(Locale.ROOT)));
            button.setOnClick(e -> setMode(each));
            modeButtons.put(each, button);
            modes.addChild(button);
        }
        return modes;
    }

    private UIElement layers() {
        UIElement row = element("fab-layers");
        layerColumn.addClass("fab-layer-column");
        size(row, "height", layersHeight);
        size(layerColumn, "height", layersHeight);
        UIElement controls = element("fab-layer-controls");
        Button up = new Button();
        up.addClass("fab-step");
        up.setText("▲");
        up.setOnClick(e -> step(1));
        Button down = new Button();
        down.addClass("fab-step");
        down.setText("▼");
        down.setOnClick(e -> step(-1));
        controls.addChildren(up, down);
        row.addChildren(layerColumn, controls);
        return row;
    }

    private UIElement toolbar() {
        UIElement bar = element("fab-toolbar");
        place = new Button();
        place.addClass("fab-place");
        place.setText(Component.translatable("fabcore.projector.place"));
        place.style(s -> s.tooltips(Component.translatable("fabcore.projector.place.tooltip")));
        place.setOnClick(e -> {
            if (selected != null) {
                ProjectorClient.startPlacing(selected, mode, layer, creative());
                Minecraft.getInstance().setScreen(null);
            }
        });
        Button clear = new Button();
        clear.addClass("fab-clear");
        clear.setText(Component.translatable("fabcore.projector.clear"));
        clear.style(s -> s.tooltips(Component.translatable("fabcore.projector.clear.tooltip")));
        clear.setOnClick(e -> ProjectorClient.clear(false));
        bar.addChildren(place, clear);
        updatePlaceText();
        return bar;
    }

    /** Lies on the 3D view, because the toolbar has no room for it in a small window. */
    private void addCreativeBuild(UIElement viewport) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative()) {
            Toggle build = new Toggle();
            build.addClass("fab-creative");
            build.setText(Component.translatable("fabcore.projector.creative"));
            build.style(s -> s.tooltips(Component.translatable("fabcore.projector.creative.tooltip")));
            build.setOn(ProjectorClient.creativeBuild(), false);
            build.setOnToggleChanged(on -> {
                ProjectorClient.creativeBuild(on);
                updatePlaceText();
            });
            viewport.addChild(build);
        }
    }

    /** Creative Build only counts while the player is in creative mode. */
    private static boolean creative() {
        return ProjectorClient.creativeBuild() && Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.isCreative();
    }

    private void updatePlaceText() {
        place.setText(Component.translatable(creative() ? "fabcore.projector.build" : "fabcore.projector.place"));
    }

    // ---- state ----

    private void select(ProjectorShape shape) {
        selected = shape;
        if (shape == null) {
            return;
        }
        layer = Math.max(0, Math.min(layer, shape.height() - 1));
        TrackedDummyWorld world = worlds.computeIfAbsent(shape.id(), id -> world(shape));
        scene.useOrtho().useCacheBuffer().createScene(world).setClipContext(ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE);
        scene.setOrthoRange(0.5F);
        refreshDetail();
    }

    private static TrackedDummyWorld world(ProjectorShape shape) {
        TrackedDummyWorld world = new TrackedDummyWorld();
        for (ProjectorShape.Cell cell : shape.cells()) {
            world.addBlock(new BlockPos(cell.x(), ORIGIN_Y + cell.y(), cell.z()), BlockInfo.fromBlockState(cell.state()));
        }
        return world;
    }

    private void setMode(LayerMode next) {
        mode = next;
        refreshDetail();
    }

    private void step(int delta) {
        if (selected == null) {
            return;
        }
        layer = Math.max(0, Math.min(selected.height() - 1, layer + delta));
        if (mode == LayerMode.ALL) {
            mode = LayerMode.UP_TO;
        }
        refreshDetail();
    }

    private int[] range() {
        return switch (mode) {
            case ALL -> new int[] {0, selected.height() - 1};
            case UP_TO -> new int[] {0, layer};
            case ONLY -> new int[] {layer, layer};
        };
    }

    /** Everything that depends on the machine, the mode and the layer. */
    private void refreshDetail() {
        place.lss("display", selected == null ? "none" : "flex", StyleOrigin.INLINE);
        if (selected == null) {
            name.setText(Component.translatable("fabcore.projector.none"));
            return;
        }
        int[] range = range();
        name.setText(selected.name());
        info.setText(subtitle(selected));
        view.setText(switch (mode) {
            case ALL -> Component.translatable("fabcore.projector.view.all");
            case UP_TO -> Component.translatable("fabcore.projector.view.up_to", layer + 1);
            case ONLY -> Component.translatable("fabcore.projector.view.only", layer + 1);
        });
        modeButtons.forEach((each, button) -> {
            if (each == mode) {
                button.addClass("fab-on");
            } else {
                button.removeClass("fab-on");
            }
        });
        layerText.setText(mode == LayerMode.ALL ? Component.translatable("fabcore.projector.mode.all")
                : Component.literal((layer + 1) + "/" + selected.height()));

        layerColumn.clearAllScrollViewChildren();
        for (int y = selected.height() - 1; y >= 0; y--) {
            int each = y;
            Button segment = new Button();
            segment.addClass("fab-layer");
            segment.setText(String.valueOf(y + 1));
            if (y >= range[0] && y <= range[1]) {
                segment.addClass("fab-shown");
            }
            if (mode != LayerMode.ALL && y == layer) {
                segment.addClass("fab-current");
            }
            segment.setOnClick(e -> {
                layer = each;
                if (mode == LayerMode.ALL) {
                    mode = LayerMode.UP_TO;
                }
                refreshDetail();
            });
            layerColumn.addScrollViewChild(segment);
        }

        Set<BlockPos> visible = new HashSet<>();
        for (ProjectorShape.Cell cell : selected.layers(range[0], range[1])) {
            visible.add(new BlockPos(cell.x(), ORIGIN_Y + cell.y(), cell.z()));
        }
        worlds.get(selected.id()).setBlockFilter(visible::contains);
        scene.setRenderedCore(visible);

        materials.clearAllScrollViewChildren();
        int total = 0;
        for (Map.Entry<ItemStack, Integer> entry : selected.materials(range[0], range[1]).entrySet()) {
            total += entry.getValue();
            UIElement row = element("fab-material");
            ItemSlot icon = new ItemSlot();
            icon.addClass("fab-material-icon");
            icon.setItem(entry.getKey());
            // the name gets what the scroll bar, the icon and the amount leave
            Label block = new Label();
            block.setText(FabGui.fitting(entry.getKey().getHoverName(), sideWidth - 36 - Minecraft.getInstance().font.width(entry.getValue().toString())));
            block.addClass("fab-material-text");
            row.addChildren(icon, block, element("fab-spacer"), new Label().setText(Component.literal(entry.getValue().toString())));
            materials.addScrollViewChild(row);
        }
        blockCount.setText(Component.literal(String.valueOf(total)));
    }

    /** Sets a size in GUI pixels; the sizes depend on the window, so they cannot be in the stylesheet. */
    private static void size(UIElement element, String property, int pixels) {
        element.lss(property, String.valueOf(pixels), StyleOrigin.INLINE);
    }

    private static UIElement element(String clazz) {
        UIElement element = new UIElement();
        element.addClass(clazz);
        return element;
    }
}
