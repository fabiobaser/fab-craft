package dev.extremecrops.client;

import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.ModContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = ExtremeCrops.MOD_ID, dist = Dist.CLIENT)
public class ExtremeCropsClient {
    public ExtremeCropsClient(IEventBus modEventBus) {
        modEventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerBlockEntityRenderer(ModContent.CROP_STICKS_BLOCK_ENTITY.get(), CropSticksRenderer::new));
    }
}
