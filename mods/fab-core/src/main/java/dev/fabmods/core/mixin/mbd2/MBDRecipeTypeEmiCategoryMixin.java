package dev.fabmods.core.mixin.mbd2;

import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.integration.emi.MBDRecipeTypeEmiCategory;
import dev.fabmods.core.multiblock.RecipePages;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No machine runs the recipes of a fuel, so MBD2 gives their tab a barrier as the icon; a machine that burns it fits better. */
@Mixin(value = MBDRecipeTypeEmiCategory.class, remap = false)
abstract class MBDRecipeTypeEmiCategoryMixin {
    @Inject(method = "pickIconItem", at = @At("HEAD"), cancellable = true)
    private static void fabcore$fuelIcon(MBDRecipeType type, CallbackInfoReturnable<ItemLike> callback) {
        if (RecipePages.covers(type)) {
            RecipePages.machinesBurning(type).stream().findFirst().ifPresent(m -> callback.setReturnValue(m.item()));
        }
    }
}
