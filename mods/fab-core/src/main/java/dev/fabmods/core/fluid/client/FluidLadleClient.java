package dev.fabmods.core.fluid.client;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.compat.mekanism.LadleChemicals;
import dev.fabmods.core.fluid.FluidLadleItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.fluids.FluidStack;

/** The colours of the Fluid Ladle: what is in its bowl and the bar that shows how full it is. */
@EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FluidLadleClient {
    private FluidLadleClient() {
    }

    @SubscribeEvent
    static void colors(RegisterColorHandlersEvent.Item event) {
        var fluids = new DynamicFluidContainerModel.Colors();
        event.register((stack, layer) -> layer == 1 && holdsChemical(stack) ? 0xFF000000 | LadleChemicals.chemical(stack).getChemicalTint()
                : fluids.getColor(stack, layer), ModContent.FLUID_LADLE.get());
    }

    /** The loader of the ladle's model only knows fluids; with this property it changes to the model for chemicals. */
    @SubscribeEvent
    static void properties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModContent.FLUID_LADLE.get(), FabCore.id("chemical"),
                (stack, level, entity, seed) -> holdsChemical(stack) ? 1 : 0));
    }

    private static boolean holdsChemical(ItemStack ladle) {
        return !LadleChemicals.chemical(ladle).isEmpty();
    }

    /** The tint of what the ladle holds; a fluid without a tint (lava) has its colour on maps. */
    public static int color(ItemStack ladle) {
        if (holdsChemical(ladle)) {
            return LadleChemicals.chemical(ladle).getChemicalTint() & 0xFFFFFF;
        }
        FluidStack fluid = FluidLadleItem.fluid(ladle);
        int tint = IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid) & 0xFFFFFF;
        return tint != 0xFFFFFF ? tint : fluid.getFluid().defaultFluidState().createLegacyBlock().getBlock().defaultMapColor().col;
    }
}
