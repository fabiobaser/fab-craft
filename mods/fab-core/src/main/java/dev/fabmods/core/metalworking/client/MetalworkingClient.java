package dev.fabmods.core.metalworking.client;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import net.minecraft.client.RecipeBookCategories;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;

@EventBusSubscriber(modid = FabCore.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MetalworkingClient {
    private MetalworkingClient() {
    }

    @SubscribeEvent
    static void screens(RegisterMenuScreensEvent event) {
        event.register(ModContent.METALWORKING_MENU.get(), MetalworkingScreen::new);
    }

    /** The recipe book has no page for the bench; without this the client logs every bench recipe as unknown. */
    @SubscribeEvent
    static void recipeBook(RegisterRecipeBookCategoriesEvent event) {
        event.registerRecipeCategoryFinder(ModContent.METALWORKING.get(), recipe -> RecipeBookCategories.UNKNOWN);
    }
}
