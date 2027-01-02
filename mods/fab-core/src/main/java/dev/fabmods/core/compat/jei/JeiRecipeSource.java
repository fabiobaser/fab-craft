package dev.fabmods.core.compat.jei;

import dev.fabmods.core.compat.recipedump.RecipeSource;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The recipes of JEI for {@code /recipedump}. JEI only knows what a page shows in which slot: it has no chances, and a slot
 * of an output that depends on the input counts as all of its items.
 */
public final class JeiRecipeSource implements RecipeSource {
    @Override
    public String name() {
        return "JEI";
    }

    @Override
    public String notReady() {
        return FabCoreJeiPlugin.runtime() == null ? "JEI has not finished loading." : null;
    }

    @Override
    public Object session() {
        return FabCoreJeiPlugin.runtime();
    }

    @Override
    public List<? extends Recipe> recipes() {
        IJeiRuntime jei = FabCoreJeiPlugin.runtime();
        return jei.getRecipeManager().createRecipeCategoryLookup().get()
                .flatMap(category -> recipes(jei, category)).toList();
    }

    private static <T> Stream<SourceRecipe<T>> recipes(IJeiRuntime jei, IRecipeCategory<T> category) {
        return jei.getRecipeManager().createRecipeLookup(category.getRecipeType()).get()
                .map(recipe -> new SourceRecipe<>(jei, category, recipe));
    }

    private record SourceRecipe<T>(IJeiRuntime jei, IRecipeCategory<T> jeiCategory, T recipe) implements Recipe {
        @Override
        public ResourceLocation id() {
            return jeiCategory.getRegistryName(recipe);
        }

        @Override
        public Category category() {
            return new SourceCategory(jei, jeiCategory);
        }

        @Override
        public Contents contents() {
            var manager = jei.getRecipeManager();
            var page = manager.createRecipeLayoutDrawable(jeiCategory, recipe, jei.getJeiHelpers().getFocusFactory().getEmptyFocusGroup())
                    .orElseThrow(() -> new IllegalStateException("JEI cannot show the recipe"));
            List<IRecipeSlotView> views = page.getRecipeSlotsView().getSlotViews();
            return new Contents(slots(views, RecipeIngredientRole.INPUT), slots(views, RecipeIngredientRole.CATALYST),
                    slots(views, RecipeIngredientRole.OUTPUT).stream().flatMap(slot -> slot.options().stream()).toList(), false);
        }

        /** A role without a visible slot can still have ingredients that the recipe is found through. */
        private List<Slot> slots(List<IRecipeSlotView> views, RecipeIngredientRole role) {
            List<Slot> slots = new ArrayList<>();
            for (IRecipeSlotView view : views) {
                if (view.getRole() == role) {
                    add(slots, view.getAllIngredients(), view);
                }
            }
            if (slots.isEmpty()) {
                jei.getRecipeManager().getRecipeIngredients(jeiCategory, recipe).getIngredients(role)
                        .forEach(ingredient -> add(slots, Stream.of(ingredient), null));
            }
            return slots;
        }

        private void add(List<Slot> slots, Stream<ITypedIngredient<?>> ingredients, IRecipeSlotView view) {
            boolean crafting = jeiCategory.getRecipeType().equals(RecipeTypes.CRAFTING);
            List<Stack> options = ingredients.<Stack>map(ingredient -> new SourceStack<>(jei, ingredient, crafting)).toList();
            if (!options.isEmpty()) {
                slots.add(new Slot(options.getFirst().amount(), 1, options, view == null ? null : view.getTagKey().orElse(null)));
            }
        }

        @Override
        public RecipeHolder<?> backingRecipe() {
            if (recipe instanceof RecipeHolder<?> holder) {
                return holder;
            }
            ResourceLocation id = id();
            var level = Minecraft.getInstance().level;
            return id == null || level == null ? null : level.getRecipeManager().byKey(id).orElse(null);
        }
    }

    private record SourceCategory(IJeiRuntime jei, IRecipeCategory<?> category) implements Category {
        @Override
        public ResourceLocation id() {
            return category.getRecipeType().getUid();
        }

        @Override
        public Component name() {
            return category.getTitle();
        }

        /** Without an icon of its own, JEI shows the first machine too. */
        @Override
        public void drawIcon(GuiGraphics graphics) {
            IDrawable icon = category.getIcon();
            if (icon != null) {
                icon.draw(graphics, (16 - icon.getWidth()) / 2, (16 - icon.getHeight()) / 2);
            } else {
                jei.getRecipeManager().createRecipeCatalystLookup(category.getRecipeType()).get().findFirst()
                        .ifPresent(machine -> new SourceStack<>(jei, machine, false).drawIcon(graphics));
            }
        }
    }

    /** @param crafting whether crafting uses it, which can leave something in the grid */
    private record SourceStack<V>(IJeiRuntime jei, ITypedIngredient<V> ingredient, boolean crafting) implements Stack {
        private IIngredientHelper<V> helper() {
            return jei.getIngredientManager().getIngredientHelper(ingredient.getType());
        }

        private <R> R byKind(Function<ItemStack, R> item, Function<FluidStack, R> fluid, Function<V, R> other) {
            V value = ingredient.getIngredient();
            return value instanceof ItemStack stack ? item.apply(stack)
                    : value instanceof FluidStack stack ? fluid.apply(stack) : other.apply(value);
        }

        @Override
        public Kind kind() {
            return byKind(item -> Kind.ITEM, fluid -> Kind.FLUID, other -> Kind.OTHER);
        }

        @Override
        public ResourceLocation id() {
            return helper().getResourceLocation(ingredient.getIngredient());
        }

        @Override
        public long amount() {
            return byKind(item -> (long) item.getCount(), fluid -> (long) fluid.getAmount(),
                    other -> other instanceof ChemicalStack chemical
                            ? chemical.getAmount() : Math.max(1, helper().getAmount(other)));
        }

        @Override
        public float chance() {
            return 1;
        }

        @Override
        public String type() {
            return ingredient.getIngredient().getClass().getName();
        }

        @Override
        public DataComponentPatch components() {
            return byKind(ItemStack::getComponentsPatch, FluidStack::getComponentsPatch, other -> DataComponentPatch.EMPTY);
        }

        @Override
        public String name() {
            return helper().getDisplayName(ingredient.getIngredient());
        }

        @Override
        public void drawIcon(GuiGraphics graphics) {
            if (ingredient.getIngredient() instanceof ItemStack stack) {
                graphics.renderItem(stack, 0, 0);
            } else {
                // A full tank, not one with the amount of the recipe
                jei.getIngredientManager().getIngredientRenderer(ingredient.getType())
                        .render(graphics, helper().normalizeIngredient(ingredient.getIngredient()), 0, 0);
            }
        }

        @Override
        public Stack remainder() {
            ItemStack left = crafting && ingredient.getIngredient() instanceof ItemStack stack
                    ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
            return left.isEmpty() ? null : jei.getIngredientManager().createTypedIngredient(VanillaTypes.ITEM_STACK, left)
                    .<Stack>map(typed -> new SourceStack<>(jei, typed, true)).orElse(null);
        }
    }
}
