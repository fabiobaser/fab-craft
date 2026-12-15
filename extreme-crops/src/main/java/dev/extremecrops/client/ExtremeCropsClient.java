package dev.extremecrops.client;

import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.ModContent;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ExtremeCrops.MOD_ID, dist = Dist.CLIENT)
public class ExtremeCropsClient {
    public ExtremeCropsClient(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(SeedTooltip::addGenome);
        NeoForge.EVENT_BUS.addListener(SelectionHighlight::render);
        NeoForge.EVENT_BUS.addListener(AnalyzerScreen::colorTooltip);
        if (ModList.get().isLoaded("ldlib2")) {
            dev.extremecrops.compat.ldlib2.CrossbreedingView.register();
        }
        modEventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerBlockEntityRenderer(ModContent.CROP_STICKS_BLOCK_ENTITY.get(), CropSticksRenderer::new));
        modEventBus.addListener(RegisterMenuScreensEvent.class, event ->
                event.register(ModContent.ANALYZER_MENU.get(), AnalyzerScreen::new));
        modEventBus.addListener(ModelEvent.ModifyBakingResult.class, event -> event.getModels()
                .computeIfPresent(
                        ModelResourceLocation.inventory(ModContent.SEED.getId()), (id, bag) -> new SeedModel(bag)));
    }
}
