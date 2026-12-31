package dev.fabmods.core.fluid.client;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.fluids.FluidStack;

/** The colours of the Fluid Ladle: the liquid in its bowl and the bar that shows how full it is. */
@EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FluidLadleClient {
    private FluidLadleClient() {
    }

    @SubscribeEvent
    static void colors(RegisterColorHandlersEvent.Item event) {
        event.register(new DynamicFluidContainerModel.Colors(), ModContent.FLUID_LADLE.get());
    }

    /** The fluid's tint; one without a tint (lava) has its colour on maps. */
    public static int color(FluidStack fluid) {
        int tint = IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid) & 0xFFFFFF;
        return tint != 0xFFFFFF ? tint : fluid.getFluid().defaultFluidState().createLegacyBlock().getBlock().defaultMapColor().col;
    }
}
