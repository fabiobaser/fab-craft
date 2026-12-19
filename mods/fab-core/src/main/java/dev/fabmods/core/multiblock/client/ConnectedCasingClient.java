package dev.fabmods.core.multiblock.client;

import dev.fabmods.core.FabCore;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Registers the model loader of the connected casings ({@code fabcore:connected_casing}). */
@EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ConnectedCasingClient {
    private ConnectedCasingClient() {
    }

    @SubscribeEvent
    static void registerLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(FabCore.id("connected_casing"), ConnectedCasingModel.Loader.INSTANCE);
    }
}
