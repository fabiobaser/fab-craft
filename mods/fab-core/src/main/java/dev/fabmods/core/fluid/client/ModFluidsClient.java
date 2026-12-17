package dev.fabmods.core.fluid.client;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.fluid.ModFluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws Fab Core's fluids with the grey water textures, tinted in the colour of each fluid. */
@EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModFluidsClient {
    private static final ResourceLocation STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation FLOWING = ResourceLocation.withDefaultNamespace("block/water_flow");

    private ModFluidsClient() {
    }

    @SubscribeEvent
    static void registerExtensions(RegisterClientExtensionsEvent event) {
        for (ModFluids.FabFluid fluid : ModFluids.ALL) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return STILL;
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return FLOWING;
                }

                @Override
                public int getTintColor() {
                    return fluid.tint();
                }
            }, fluid.type().get());
        }
    }
}
