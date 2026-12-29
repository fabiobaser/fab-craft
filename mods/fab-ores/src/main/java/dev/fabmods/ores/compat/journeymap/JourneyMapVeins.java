package dev.fabmods.ores.compat.journeymap;

import com.mojang.logging.LogUtils;
import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.FabOresClient;
import dev.fabmods.ores.prospecting.ClientVeins;
import dev.fabmods.ores.prospecting.KnownVeins.Known;
import dev.fabmods.ores.vein.Vein;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.display.Context;
import journeymap.api.v2.client.display.MarkerOverlay;
import journeymap.api.v2.client.event.FullscreenDisplayEvent.AddonButtonDisplayEvent;
import journeymap.api.v2.client.event.MappingEvent;
import journeymap.api.v2.client.fullscreen.IThemeButton;
import journeymap.api.v2.common.JourneyMapPlugin;
import journeymap.api.v2.common.event.ClientEventRegistry;
import journeymap.api.v2.common.event.FullscreenEventRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/**
 * JourneyMap: marks for the veins the player knows, on the large map and the minimap, and a button on the large map that
 * hides them. JourneyMap finds the class by its annotation and makes it.
 */
@JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapVeins implements IClientPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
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
    }

    private void addButton(AddonButtonDisplayEvent event) {
        event.getThemeButtonDisplay().addThemeToggleButton(
                Component.translatable("fabores.map.hide").getString(), Component.translatable("fabores.map.show").getString(),
                FabOres.id("textures/item/prospector_hammer.png"), FabOresClient.SHOW_VEINS_ON_MAP.get(), this::toggle);
    }

    private void toggle(IThemeButton button) {
        boolean show = !FabOresClient.SHOW_VEINS_ON_MAP.get();
        FabOresClient.SHOW_VEINS_ON_MAP.set(show);
        FabOresClient.SHOW_VEINS_ON_MAP.save();
        button.setToggled(show);
        update();
    }

    /** Puts the marks on the maps again. JourneyMap shows each one only in its dimension. */
    private void update() {
        api.removeAll(FabOres.MOD_ID);
        if (!FabOresClient.SHOW_VEINS_ON_MAP.get() || Minecraft.getInstance().level == null) {
            return;
        }
        var icons = new VeinIcons();
        for (Known vein : ClientVeins.all()) {
            var mark = new MarkerOverlay(FabOres.MOD_ID, vein.middle(), icons.of(vein.vein()));
            mark.setDimension(vein.dimension());
            mark.setTitle(Vein.name(vein.vein()).getString());
            mark.setActiveUIs(Context.UI.Fullscreen, Context.UI.Minimap);
            try {
                api.show(mark);
            } catch (Exception e) {
                LOGGER.error("JourneyMap does not show the vein {}", vein, e);
                return;
            }
        }
    }
}
