package dev.fabmods.crops.compat.jei;

import dev.fabmods.core.compat.RecipeViewers;
import dev.fabmods.core.gui.FabTab;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.client.AnalyzerScreen;
import dev.fabmods.crops.client.SeedCabinetScreen;
import dev.fabmods.crops.compat.page.CropPages;
import java.util.List;
import java.util.stream.Stream;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Found and loaded by JEI itself, so the mod also runs without JEI. With EMI installed, EMI shows the pages. */
@JeiPlugin
public final class FabCropsJeiPlugin implements IModPlugin {
    private List<PageCategory> categories = List.of();

    @Override
    public ResourceLocation getPluginUid() {
        return FabCrops.id("jei");
    }

    /** Seeds of one crop are the same thing for JEI, whatever their genome is. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModContent.SEED.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public Object getSubtypeData(ItemStack seed, UidContext context) {
                return seed.get(ModContent.CROP.get());
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack seed, UidContext context) {
                var crop = seed.get(ModContent.CROP.get());
                return crop == null ? "" : crop.location().toString();
            }
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (!RecipeViewers.usesJei() || level == null) {
            categories = List.of();
            return;
        }
        // JEI starts anew when the world or its data packs change, and then asks again.
        CropPages pages = CropPages.of(level.registryAccess());
        categories = Stream.of(CropPages.Category.values())
                .map(category -> new PageCategory(
                        registration.getJeiHelpers().getGuiHelper(), category, List.copyOf(pages.of(category))))
                .toList();
        registration.addRecipeCategories(categories.toArray(PageCategory[]::new));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        categories.forEach(category -> registration.addRecipes(category.getRecipeType(), category.pages()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        categories.forEach(category ->
                registration.addRecipeCatalysts(category.getRecipeType(), ModContent.CROP_STICKS_ITEM.get()));
    }

    /** The tabs stand out of the frame. */
    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(AnalyzerScreen.class, new Tabs<>());
        registration.addGuiContainerHandler(SeedCabinetScreen.class, new Tabs<>());
    }

    private static final class Tabs<T extends AbstractContainerScreen<?>> implements IGuiContainerHandler<T> {
        @Override
        public List<Rect2i> getGuiExtraAreas(T screen) {
            return List.of(new Rect2i(screen.getGuiLeft() - FabTab.WIDTH, screen.getGuiTop(), FabTab.WIDTH, 80));
        }
    }
}
