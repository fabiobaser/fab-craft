package dev.fabmods.ores.compat.jei;

import dev.fabmods.ores.FabOres;
import dev.fabmods.ores.ModContent;
import dev.fabmods.ores.compat.RecipeViewers;
import dev.fabmods.ores.compat.page.VeinPage;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Found and loaded by JEI itself, so the mod also runs without JEI. With EMI installed, EMI shows the pages. */
@JeiPlugin
public final class FabOresJeiPlugin implements IModPlugin {
    @Nullable
    private static IJeiRuntime runtime;
    @Nullable
    private static VeinCategory category;

    @Override
    public ResourceLocation getPluginUid() {
        return FabOres.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var level = Minecraft.getInstance().level;
        category = null;
        if (RecipeViewers.usesJei() && level != null) {
            // JEI starts anew when the world or its data packs change, and then asks again.
            category = new VeinCategory(registration.getJeiHelpers().getGuiHelper(), VeinPage.all(level.registryAccess()));
            registration.addRecipeCategories(category);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (category != null) {
            registration.addRecipes(VeinCategory.TYPE, category.pages());
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (category != null) {
            registration.addRecipeCatalysts(
                    VeinCategory.TYPE, ModContent.PROSPECTOR_HAMMER.get(), ModContent.ELECTRIC_PROSPECTOR.get());
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime available) {
        runtime = available;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /** Opens the page of a vein. */
    public static void open(ResourceLocation vein) {
        if (runtime == null || category == null) {
            return;
        }
        List<VeinPage> pages = category.pages().stream().filter(page -> page.vein().equals(vein)).toList();
        if (!pages.isEmpty()) {
            runtime.getGuiRuntime().getRecipesGui().showRecipes(category, pages, List.of());
        }
    }
}
