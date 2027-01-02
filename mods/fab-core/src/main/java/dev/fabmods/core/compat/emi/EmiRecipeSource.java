package dev.fabmods.core.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.FluidEmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.fabmods.core.compat.recipedump.RecipeSource;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The recipes of EMI for {@code /recipedump}. */
public final class EmiRecipeSource implements RecipeSource {
    @Override
    public String name() {
        return "EMI";
    }

    @Override
    public String notReady() {
        return EmiReloadManager.isLoaded() ? null : "EMI has not finished loading (status " + EmiReloadManager.getStatus() + ").";
    }

    @Override
    public Object session() {
        return EmiReloadManager.isLoaded() ? EmiApi.getRecipeManager() : null;
    }

    @Override
    public List<? extends Recipe> recipes() {
        return EmiApi.getRecipeManager().getRecipes().stream().map(SourceRecipe::new).toList();
    }

    private record SourceRecipe(EmiRecipe recipe) implements Recipe {
        @Override
        public ResourceLocation id() {
            return recipe.getId();
        }

        @Override
        public Category category() {
            EmiRecipeCategory category = recipe.getCategory();
            return category == null || category.getId() == null ? null : new SourceCategory(category);
        }

        @Override
        public Contents contents() {
            return new Contents(slots(recipe.getInputs()), slots(recipe.getCatalysts()), stacks(recipe.getOutputs()), true);
        }

        @Override
        public RecipeHolder<?> backingRecipe() {
            return recipe.getBackingRecipe();
        }

        private static List<Slot> slots(List<EmiIngredient> ingredients) {
            return ingredients == null ? List.of() : ingredients.stream()
                    .filter(ingredient -> ingredient != null && !ingredient.isEmpty())
                    .map(ingredient -> new Slot(ingredient.getAmount(), ingredient.getChance(), stacks(ingredient.getEmiStacks()),
                            ingredient instanceof TagEmiIngredient tag ? tag.key : null))
                    .toList();
        }

        private static List<Stack> stacks(List<EmiStack> stacks) {
            return stacks == null ? List.of() : stacks.stream()
                    .filter(Objects::nonNull).filter(stack -> !stack.isEmpty()).<Stack>map(SourceStack::new).toList();
        }
    }

    private record SourceCategory(EmiRecipeCategory category) implements Category {
        @Override
        public ResourceLocation id() {
            return category.getId();
        }

        @Override
        public Component name() {
            return category.getName();
        }

        @Override
        public void drawIcon(GuiGraphics graphics) {
            // Item icons would otherwise carry the same overlays as stacks in a slot.
            if (category.icon instanceof EmiStack stack) {
                stack.render(graphics, 0, 0, 0f, EmiIngredient.RENDER_ICON);
            } else {
                category.render(graphics, 0, 0, 0f);
            }
        }
    }

    private record SourceStack(EmiStack stack) implements Stack {
        @Override
        public Kind kind() {
            return stack instanceof ItemEmiStack ? Kind.ITEM : stack instanceof FluidEmiStack ? Kind.FLUID : Kind.OTHER;
        }

        @Override
        public ResourceLocation id() {
            return stack.getId();
        }

        @Override
        public long amount() {
            return stack.getAmount();
        }

        @Override
        public float chance() {
            return stack.getChance();
        }

        @Override
        public String type() {
            return stack.getClass().getName();
        }

        @Override
        public DataComponentPatch components() {
            return stack.getComponentChanges();
        }

        @Override
        public String name() {
            return stack.getName().getString();
        }

        @Override
        public void drawIcon(GuiGraphics graphics) {
            stack.render(graphics, 0, 0, 0f, EmiIngredient.RENDER_ICON);
        }

        @Override
        public Stack remainder() {
            EmiStack remainder = stack.getRemainder();
            return remainder == null || remainder.isEmpty() ? null : new SourceStack(remainder);
        }
    }
}
