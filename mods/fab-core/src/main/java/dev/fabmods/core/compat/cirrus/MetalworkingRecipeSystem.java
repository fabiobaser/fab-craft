package dev.fabmods.core.compat.cirrus;

import dev.fabmods.core.FabCore;
import dev.fabmods.core.ModContent;
import dev.fabmods.core.metalworking.MetalworkingRecipe;
import dev.vfyjxf.cirrus.api.recipe.RecipeEntry;
import dev.vfyjxf.cirrus.api.recipe.content.InputContent;
import dev.vfyjxf.cirrus.api.recipe.content.OutputContent;
import dev.vfyjxf.cirrus.api.recipe.content.RecipeContent;
import dev.vfyjxf.cirrus.api.recipe.machine.MachineEntry;
import dev.vfyjxf.cirrus.api.recipe.projection.ProjectionAttributes;
import dev.vfyjxf.cirrus.api.recipe.projection.ProjectionKeys;
import dev.vfyjxf.cirrus.api.recipe.projection.ProjectionTags;
import dev.vfyjxf.cirrus.api.recipe.projection.RecipeProjection;
import dev.vfyjxf.cirrus.api.recipe.system.ResolveContext;
import dev.vfyjxf.cirrus.api.recipe.system.ResolveResult;
import dev.vfyjxf.cirrus.api.recipe.system.RoutingRecipeView;
import dev.vfyjxf.cirrus.recipe.system.BasicRecipeSystem;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Lists;
import org.jetbrains.annotations.Nullable;

/** The Metalworking Bench for Calculator Cirrus: the first way to most metal parts. */
final class MetalworkingRecipeSystem extends BasicRecipeSystem<RecipeHolder<MetalworkingRecipe>> {
    MetalworkingRecipeSystem() {
        super(Namespace.of(FabCore.MOD_ID, "metalworking"));
    }

    private static List<RecipeHolder<MetalworkingRecipe>> recipes() {
        RecipeManager manager = FabCoreCirrusPlugin.recipeManager();
        return manager == null ? List.of() : manager.getAllRecipesFor(ModContent.METALWORKING.get());
    }

    @Override
    public Component displayName() {
        return Component.translatable("emi.category.fabcore.metalworking");
    }

    @Override
    public Class<?> basicType() {
        return RecipeHolder.class;
    }

    @Override
    public boolean contains(RecipeHolder<MetalworkingRecipe> recipe) {
        // Cirrus also asks with the recipes of others.
        return ((RecipeHolder<?>) recipe).value() instanceof MetalworkingRecipe;
    }

    @Override
    public ResourceLocation getId(RecipeHolder<MetalworkingRecipe> recipe) {
        return recipe.id();
    }

    @Override
    @Nullable
    public RecipeHolder<MetalworkingRecipe> findRecipe(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? null : findRecipe(location);
    }

    @Override
    @Nullable
    public RecipeHolder<MetalworkingRecipe> findRecipe(ResourceLocation id) {
        return recipes().stream().filter(recipe -> recipe.id().equals(id)).findFirst().orElse(null);
    }

    @Override
    public int hash(RecipeHolder<MetalworkingRecipe> recipe) {
        return recipe.id().hashCode();
    }

    @Override
    public boolean sameRecipe(RecipeHolder<MetalworkingRecipe> a, RecipeHolder<MetalworkingRecipe> b) {
        return a.id().equals(b.id());
    }

    @Override
    public MachineEntry conventionMachine() {
        return MachineEntry.fromItemStack(new ItemStack(ModContent.METALWORKING_BENCH_ITEM.get()));
    }

    @Override
    public RichIterable<RecipeHolder<MetalworkingRecipe>> allRecipes() {
        return Lists.immutable.withAll(recipes());
    }

    @Override
    @Nullable
    public RoutingRecipeView routingView(ResolveContext context, RecipeHolder<MetalworkingRecipe> recipe) {
        return null;
    }

    @Override
    public ResolveResult resolveFallback(ResolveContext context, RecipeHolder<MetalworkingRecipe> holder) {
        MetalworkingRecipe recipe = holder.value();
        return ResolveResult.resolved(RecipeProjection.builder(RecipeEntry.of(this, holder))
                .input(InputContent.fromItemIngredient(recipe.ingredient(), recipe.count()))
                .input(InputContent.fromItemIngredient(recipe.tool(), 1, RecipeContent.MIN_CHANCE),
                        ProjectionAttributes.of(ProjectionKeys.durabilityCost, recipe.toolDamage()),
                        ProjectionTags.of(ProjectionKeys.Tags.catalyst, ProjectionKeys.Tags.durabilityTool))
                .output(OutputContent.fromItemStack(recipe.result()))
                .build());
    }
}
