package dev.fabmods.core.mixin.mbd2;

import com.lowdragmc.lowdraglib2.math.Size;
import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import dev.fabmods.core.multiblock.RecipePages;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The same for JEI as {@link MBDEmiRecipeMixin} and {@link MBDRecipeTypeEmiCategoryMixin} for EMI. JEI has one size for all
 * recipes of a type, so it gets the largest page; the smaller ones are in the middle of it. The target is a name, because
 * JEI is not there when this compiles.
 */
@Mixin(targets = "com.lowdragmc.mbd2.integration.jei.MBDRecipeTypeCategory", remap = false)
abstract class MBDRecipeTypeCategoryMixin {
    @Shadow
    @Final
    private MBDRecipeType recipeType;

    /** JEI makes new categories when the recipes change. */
    @Unique
    private Size fabcore$size;

    @Unique
    private Size fabcore$size() {
        if (fabcore$size == null) {
            fabcore$size = RecipePages.largest(recipeType);
        }
        return fabcore$size;
    }

    @Inject(method = "getWidth", at = @At("HEAD"), cancellable = true)
    private void fabcore$width(CallbackInfoReturnable<Integer> callback) {
        if (RecipePages.covers(recipeType)) {
            callback.setReturnValue(fabcore$size().width);
        }
    }

    @Inject(method = "getHeight", at = @At("HEAD"), cancellable = true)
    private void fabcore$height(CallbackInfoReturnable<Integer> callback) {
        if (RecipePages.covers(recipeType)) {
            callback.setReturnValue(fabcore$size().height);
        }
    }

    @Inject(method = "pickIconItem", at = @At("HEAD"), cancellable = true)
    private static void fabcore$fuelIcon(MBDRecipeType type, CallbackInfoReturnable<ItemLike> callback) {
        if (RecipePages.covers(type)) {
            RecipePages.machinesBurning(type).stream().findFirst().ifPresent(m -> callback.setReturnValue(m.item()));
        }
    }
}
