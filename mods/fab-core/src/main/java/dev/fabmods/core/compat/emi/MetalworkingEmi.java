package dev.fabmods.core.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The recipes of the Metalworking Bench in EMI: material and tool, then the part. */
@EmiEntrypoint
public class MetalworkingEmi implements EmiPlugin {
    public static final EmiStack BENCH = EmiStack.of(ModContent.METALWORKING_BENCH_ITEM.get());
    public static final EmiRecipeCategory CATEGORY = new EmiRecipeCategory(FabCore.id("metalworking"), BENCH);

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(CATEGORY);
        registry.addWorkstation(CATEGORY, BENCH);
        for (RecipeHolder<MetalworkingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(ModContent.METALWORKING.get())) {
            registry.addRecipe(new Recipe(holder.id(), holder.value()));
        }
    }

    private record Recipe(ResourceLocation id, MetalworkingRecipe recipe) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(EmiIngredient.of(recipe.ingredient(), recipe.count()));
        }

        @Override
        public List<EmiIngredient> getCatalysts() {
            return List.of(EmiIngredient.of(recipe.tool()));
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(recipe.result()));
        }

        @Override
        public int getDisplayWidth() {
            return 82;
        }

        @Override
        public int getDisplayHeight() {
            return 26;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(getInputs().get(0), 0, 4);
            widgets.addSlot(getCatalysts().get(0), 20, 4).catalyst(true)
                    .appendTooltip(Component.translatable("emi.fabcore.metalworking.tool_damage", recipe.toolDamage()));
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 42, 5);
            widgets.addSlot(getOutputs().get(0), 64, 4).recipeContext(this);
        }
    }
}
