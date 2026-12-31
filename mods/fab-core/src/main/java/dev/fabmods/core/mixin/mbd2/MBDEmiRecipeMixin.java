package dev.fabmods.core.mixin.mbd2;

import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.integration.emi.MBDRecipeTypeEmiCategory;
import dev.fabmods.core.multiblock.RecipePages;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MBD2 makes every recipe page as wide as 176 and as high as the UI of the type; ours ({@link RecipePages}) fit the recipe. */
@Mixin(value = MBDRecipeTypeEmiCategory.MBDEmiRecipe.class, remap = false)
abstract class MBDEmiRecipeMixin {
    @Shadow
    @Final
    private MBDRecipe recipe;

    @Inject(method = "getDisplayWidth", at = @At("HEAD"), cancellable = true)
    private void fabcore$width(CallbackInfoReturnable<Integer> callback) {
        if (RecipePages.covers(recipe.recipeType)) {
            callback.setReturnValue(RecipePages.width(recipe));
        }
    }

    @Inject(method = "getDisplayHeight", at = @At("HEAD"), cancellable = true)
    private void fabcore$height(CallbackInfoReturnable<Integer> callback) {
        if (RecipePages.covers(recipe.recipeType)) {
            callback.setReturnValue(RecipePages.height(recipe));
        }
    }
}
