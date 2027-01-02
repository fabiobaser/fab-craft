package dev.fabmods.core.compat.jei;

import dev.fabmods.core.ModContent;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import java.util.Arrays;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The recipes of the Metalworking Bench in JEI: material and tool, then the part. */
final class MetalworkingCategory extends AbstractRecipeCategory<RecipeHolder<MetalworkingRecipe>> {
    static final RecipeType<RecipeHolder<MetalworkingRecipe>> TYPE =
            RecipeType.createFromVanilla(ModContent.METALWORKING.get());

    MetalworkingCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("emi.category.fabcore.metalworking"),
                gui.createDrawableItemLike(ModContent.METALWORKING_BENCH_ITEM.get()), 82, 26);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MetalworkingRecipe> holder, IFocusGroup focuses) {
        MetalworkingRecipe recipe = holder.value();
        builder.addInputSlot(1, 5).setStandardSlotBackground().addItemStacks(
                Arrays.stream(recipe.ingredient().getItems()).map(stack -> stack.copyWithCount(recipe.count())).toList());
        builder.addSlot(RecipeIngredientRole.CATALYST, 21, 5).setStandardSlotBackground().addIngredients(recipe.tool())
                .addRichTooltipCallback((slot, tooltip) ->
                        tooltip.add(Component.translatable("emi.fabcore.metalworking.tool_damage", recipe.toolDamage())));
        builder.addOutputSlot(65, 5).setStandardSlotBackground().addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<MetalworkingRecipe> holder, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(40, 5);
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<MetalworkingRecipe> holder) {
        return holder.id();
    }
}
