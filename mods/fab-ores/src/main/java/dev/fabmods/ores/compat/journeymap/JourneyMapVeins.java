package dev.fabmods.ores.compat.journeymap;

import com.mojang.logging.LogUtils;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.FabOresClient;
import dev.fabmods.ores.compat.emi.VeinPages;
import dev.fabmods.ores.prospecting.ClientVeins;
import dev.fabmods.ores.prospecting.KnownVeins;
import dev.fabmods.ores.prospecting.KnownVeins.Known;
import dev.fabmods.ores.prospecting.KnownVeins.Place;
import dev.fabmods.ores.vein.Shape;
import dev.fabmods.ores.vein.Vein;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.display.Context;
import journeymap.api.v2.client.display.DisplayType;
import journeymap.api.v2.client.display.IOverlayListener;
import journeymap.api.v2.client.display.MarkerOverlay;
import journeymap.api.v2.client.display.Overlay;
import journeymap.api.v2.client.display.PolygonOverlay;
import journeymap.api.v2.client.event.FullscreenDisplayEvent.AddonButtonDisplayEvent;
import journeymap.api.v2.client.event.FullscreenRenderEvent;
import journeymap.api.v2.client.event.MappingEvent;
import journeymap.api.v2.client.event.PopupMenuEvent.FullscreenPopupMenuEvent;
import journeymap.api.v2.client.fullscreen.IThemeButton;
import journeymap.api.v2.client.fullscreen.ModPopupMenu;
import journeymap.api.v2.client.model.MapImage;
import journeymap.api.v2.client.model.MapPolygon;
import journeymap.api.v2.client.model.ShapeProperties;
import journeymap.api.v2.client.util.UIState;
import journeymap.api.v2.common.JourneyMapPlugin;
import journeymap.api.v2.common.event.ClientEventRegistry;
import journeymap.api.v2.common.event.FullscreenEventRegistry;
import journeymap.api.v2.common.waypoint.Waypoint;
import journeymap.api.v2.common.waypoint.WaypointFactory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/**
 * JourneyMap: the area and the main ore of each vein the player knows, on the large map and the minimap. On the large map
 * a button hides them, and a right-click on one has a menu. JourneyMap finds the class by its annotation and makes it.
 */
@JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapVeins implements IClientPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MINED_COLOR = 0x808080;

    /** The veins under the mouse on the large map. */
    private final Set<Known> hovered = new LinkedHashSet<>();
    private IClientAPI api;

    @Override
    public String getModId() {
        return FabOres.MOD_ID;
    }

    @Override
    public void initialize(IClientAPI clientApi) {
        api = clientApi;
        ClientVeins.listen(this::update);
        ClientEventRegistry.MAPPING_EVENT.subscribe(FabOres.MOD_ID, event -> {
            if (event.getStage() == MappingEvent.Stage.MAPPING_STARTED) {
                Minecraft.getInstance().execute(this::update);
            }
        });
        FullscreenEventRegistry.ADDON_BUTTON_DISPLAY_EVENT.subscribe(FabOres.MOD_ID, this::addButton);
        FullscreenEventRegistry.FULLSCREEN_POPUP_MENU_EVENT.subscribe(FabOres.MOD_ID, this::addToMenu);
        FullscreenEventRegistry.FULLSCREEN_RENDER_EVENT.subscribe(FabOres.MOD_ID, this::drawTooltip);
    }

    private void addButton(AddonButtonDisplayEvent event) {
        // The map opens. When it closed, no vein heard that the mouse left it.
        hovered.clear();
        event.getThemeButtonDisplay().addThemeToggleButton(text("hide"), text("show"),
                FabOres.id("textures/item/prospector_hammer.png"), FabOresClient.SHOW_VEINS_ON_MAP.get(), this::toggle);
    }

    private void toggle(IThemeButton button) {
        boolean show = !FabOresClient.SHOW_VEINS_ON_MAP.get();
        FabOresClient.SHOW_VEINS_ON_MAP.set(show);
        FabOresClient.SHOW_VEINS_ON_MAP.save();
        button.setToggled(show);
        update();
    }

    /** Two veins can lie on top of each other. Then each gets a menu of its own. */
    private void addToMenu(FullscreenPopupMenuEvent event) {
        ModPopupMenu menu = event.getPopupMenu();
        for (Known vein : hovered) {
            addToMenu(hovered.size() == 1 ? menu : menu.createSubItemList(name(vein).getString() + " (" + vein.place().middle().getY() + ")"), vein);
        }
    }

    private void addToMenu(ModPopupMenu menu, Known vein) {
        Optional<? extends Waypoint> waypoint = api.getWaypoints(FabOres.MOD_ID).stream()
                .filter(other -> other.getBlockPos().equals(vein.place().middle())
                        && other.getPrimaryDimension().equals(vein.place().dimension().location().toString()))
                .findFirst();
        if (waypoint.isPresent()) {
            menu.addMenuItem(text("remove_waypoint"), pos -> api.removeWaypoint(FabOres.MOD_ID, waypoint.get()));
        } else {
            menu.addMenuItem(text("add_waypoint"), pos -> addWaypoint(vein));
        }
        if (ModList.get().isLoaded("emi")) {
            // Later, because JourneyMap still works with its screen after the click.
            menu.addMenuItem(text("open_page"), pos -> Minecraft.getInstance().tell(() -> VeinPages.open(vein.place().vein())));
        }
        menu.addMenuItem(text(vein.mined() ? "not_mined" : "mined"), pos -> KnownVeins.requestMark(vein.place(), !vein.mined()));
    }

    private void addWaypoint(Known vein) {
        Waypoint waypoint = WaypointFactory.createClientWaypoint(FabOres.MOD_ID, vein.place().middle(), name(vein).getString(),
                vein.place().dimension(), true);
        type(vein).ifPresent(type -> waypoint.setColor(type.color()));
        api.addWaypoint(FabOres.MOD_ID, waypoint);
    }

    /** Puts the veins on the maps again. JourneyMap shows each one only in its dimension. */
    private void update() {
        // Not everything of this mod, because that includes the player's waypoints.
        api.removeAll(FabOres.MOD_ID, DisplayType.Polygon);
        api.removeAll(FabOres.MOD_ID, DisplayType.Marker);
        hovered.clear();
        if (!FabOresClient.SHOW_VEINS_ON_MAP.get() || Minecraft.getInstance().level == null) {
            return;
        }
        var icons = new VeinIcons();
        try {
            for (Known vein : ClientVeins.all()) {
                if (!vein.mined() || FabOresClient.SHOW_MINED_VEINS.get()) {
                    show(vein, icons);
                }
            }
        } catch (Exception e) {
            LOGGER.error("JourneyMap does not show the ore veins", e);
        }
    }

    private void show(Known vein, VeinIcons icons) throws Exception {
        Place place = vein.place();
        Optional<Vein> type = type(vein);
        boolean minimap = FabOresClient.MINIMAP_ICON_SIZE.get() > 0 && !vein.mined();
        Optional<Shape> shape = vein.shape().or(() -> type.map(values -> Shape.mean(values.diameter())));
        if (shape.isPresent()) {
            int color = vein.mined() ? MINED_COLOR : type.map(Vein::color).orElse(MINED_COLOR);
            var look = new ShapeProperties().setFillColor(color).setFillOpacity(vein.mined() ? 0.2F : 0.35F)
                    .setStrokeColor(color).setStrokeOpacity(0.9F).setStrokeWidth(2);
            var area = new PolygonOverlay(FabOres.MOD_ID, place.dimension(), look, new MapPolygon(shape.get().outline(place.middle())));
            area.setActiveUIs(minimap ? new Context.UI[] {Context.UI.Fullscreen, Context.UI.Minimap} : new Context.UI[] {Context.UI.Fullscreen});
            show(area, vein, 0);
        }
        show(icon(vein, icons.of(place.vein(), VeinIcons.FULL_SIZE), Context.UI.Fullscreen), vein, 1);
        if (minimap) {
            show(icon(vein, icons.of(place.vein(), FabOresClient.MINIMAP_ICON_SIZE.get()), Context.UI.Minimap), vein, 1);
        }
    }

    private static MarkerOverlay icon(Known vein, MapImage image, Context.UI map) {
        var icon = new MarkerOverlay(FabOres.MOD_ID, vein.place().middle(), image.setOpacity(vein.mined() ? 0.4F : 1));
        icon.setActiveUIs(map);
        return icon;
    }

    private void show(Overlay overlay, Known vein, int order) throws Exception {
        overlay.setDimension(vein.place().dimension());
        overlay.setDisplayOrder(order);
        overlay.setOverlayListener(new IOverlayListener() {
            @Override
            public void onMouseMove(UIState state, Point2D.Double mouse, BlockPos pos) {
                hovered.add(vein);
            }

            @Override
            public void onMouseOut(UIState state, Point2D.Double mouse, BlockPos pos) {
                hovered.remove(vein);
            }
        });
        api.show(overlay);
    }

    /** Not the titles of JourneyMap's overlays, because other icons cover those. */
    private void drawTooltip(FullscreenRenderEvent event) {
        List<Component> lines = hovered.stream().flatMap(vein -> tooltip(vein).stream()).toList();
        if (!lines.isEmpty() && event.getFullscreen().getScreen() == Minecraft.getInstance().screen) {
            event.getGraphics().renderComponentTooltip(Minecraft.getInstance().font, lines, event.getMouseX(), event.getMouseY());
        }
    }

    /** Name, height and ores, a line each. */
    private static List<Component> tooltip(Known vein) {
        List<Component> lines = new ArrayList<>();
        var name = name(vein).copy();
        lines.add(vein.mined() ? name.append(" ").append(Component.translatable("fabores.map.is_mined")).withStyle(ChatFormatting.GRAY)
                : name.withColor(type(vein).map(Vein::color).orElse(MINED_COLOR)));
        lines.add(Component.translatable("fabores.map.height", vein.place().middle().getY()).withStyle(ChatFormatting.GRAY));
        type(vein).map(Vein::ores).ifPresent(ores -> lines.add(ComponentUtils.formatList(Stream
                .concat(Stream.of(ores.main()), Stream.of(ores.second(), ores.between(), ores.rare()).flatMap(Optional::stream))
                .distinct().map(ore -> (Component) ore.getName()).toList(), Component.literal(", ")).copy().withStyle(ChatFormatting.GRAY)));
        return lines;
    }

    private static Component name(Known vein) {
        return Vein.name(vein.place().vein());
    }

    /** Empty if the vein left the data packs. */
    private static Optional<Vein> type(Known vein) {
        return type(vein.place().vein());
    }

    static Optional<Vein> type(ResourceLocation vein) {
        return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Vein.REGISTRY)
                .get(ResourceKey.create(Vein.REGISTRY, vein)).map(Holder::value);
    }

    private static String text(String key) {
        return Component.translatable("fabores.map." + key).getString();
    }
}
