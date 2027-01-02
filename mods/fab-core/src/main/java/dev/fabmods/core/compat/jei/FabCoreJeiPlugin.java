package dev.fabmods.core.compat.jei;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.integration.jei.MBDRecipeTypeCategory;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.compat.RecipeViewers;
import dev.fabmods.core.compat.corequests.QuestBook;
import dev.fabmods.core.multiblock.RecipePages;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * The Metalworking Bench, the machines that burn a fuel, and the quest book in JEI. The pages of the machines come from
 * MBD2. Found and loaded by JEI itself, so the mod also runs without JEI.
 */
@JeiPlugin
public final class FabCoreJeiPlugin implements IModPlugin {
    @Nullable
    private static IJeiRuntime runtime;

    /** Null while JEI is not ready, such as outside a world. */
    @Nullable
    public static IJeiRuntime runtime() {
        return runtime;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return FabCore.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (RecipeViewers.usesJei()) {
            registration.addRecipeCategories(new MetalworkingCategory(registration.getJeiHelpers().getGuiHelper()));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (RecipeViewers.usesJei() && level != null) {
            registration.addRecipes(MetalworkingCategory.TYPE,
                    level.getRecipeManager().getAllRecipesFor(ModContent.METALWORKING.get()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (!RecipeViewers.usesJei()) {
            return;
        }
        registration.addRecipeCatalysts(MetalworkingCategory.TYPE, ModContent.METALWORKING_BENCH_ITEM.get());
        for (MBDRecipeType type : MBDRegistries.RECIPE_TYPES) {
            if (type.isXEIVisible() && RecipePages.covers(type)) {
                RecipePages.machinesBurning(type).forEach(machine ->
                        registration.addRecipeCatalysts(MBDRecipeTypeCategory.TYPES.apply(type), machine.item()));
            }
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime available) {
        runtime = available;
        if (RecipeViewers.usesJei() && ModList.get().isLoaded(QuestBook.MOD_ID)) {
            QuestBookJei.listen();
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }
}
