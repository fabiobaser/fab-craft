package dev.fabmods.crops.compat.cirrus;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.crop.CropRecipe;
import dev.vfyjxf.cirrus.api.CirrusTypes;
import dev.vfyjxf.cirrus.api.content.MatchStrategy;
import dev.vfyjxf.cirrus.api.content.value.ContentStack;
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
import dev.vfyjxf.cloudlib.api.util.Games;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Lists;
import org.jetbrains.annotations.Nullable;

/** Growing or breeding for Calculator Cirrus. The crop sticks are the machine. */
final class CropRecipeSystem extends BasicRecipeSystem<CropRecipe> {
    private final Component name;
    private final Function<HolderLookup.Provider, List<CropRecipe>> recipes;

    CropRecipeSystem(String path, Component name, Function<HolderLookup.Provider, List<CropRecipe>> recipes) {
        super(Namespace.of(FabCrops.MOD_ID, path));
        this.name = name;
        this.recipes = recipes;
    }

    private List<CropRecipe> recipes() {
        try {
            return recipes.apply(Games.registryAccess());
        } catch (IllegalStateException noWorld) {
            return List.of();
        }
    }

    @Override
    public Component displayName() {
        return name;
    }

    @Override
    public Class<?> basicType() {
        return CropRecipe.class;
    }

    @Override
    public ResourceLocation getId(CropRecipe recipe) {
        return recipe.id();
    }

    @Override
    @Nullable
    public CropRecipe findRecipe(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? null : findRecipe(location);
    }

    @Override
    @Nullable
    public CropRecipe findRecipe(ResourceLocation id) {
        return recipes().stream().filter(recipe -> recipe.id().equals(id)).findFirst().orElse(null);
    }

    @Override
    public boolean contains(CropRecipe recipe) {
        return findRecipe(recipe.id()) != null;
    }

    @Override
    public int hash(CropRecipe recipe) {
        return recipe.id().hashCode();
    }

    @Override
    public boolean sameRecipe(CropRecipe a, CropRecipe b) {
        return a.id().equals(b.id());
    }

    @Override
    public MachineEntry conventionMachine() {
        return MachineEntry.fromItemStack(new ItemStack(ModContent.CROP_STICKS_ITEM.get()));
    }

    @Override
    public RichIterable<CropRecipe> allRecipes() {
        return Lists.immutable.withAll(recipes());
    }

    @Override
    @Nullable
    public RoutingRecipeView routingView(ResolveContext context, CropRecipe recipe) {
        return null;
    }

    @Override
    public ResolveResult resolveFallback(ResolveContext context, CropRecipe recipe) {
        RecipeProjection.Builder builder = RecipeProjection.builder(RecipeEntry.of(this, recipe));
        recipe.plants().forEach(seeds -> builder.input(
                InputContent.fromTypedStackList(CirrusTypes.Contents.itemStack, seeds, 1, RecipeContent.MIN_CHANCE),
                ProjectionAttributes.empty(), ProjectionTags.of(ProjectionKeys.Tags.catalyst)));
        if (recipe.ticks() > 0) {
            builder.input(InputContent.fromTimeTick(recipe.ticks()));
        }
        // Seeds of all crops are one item, so the crop in it counts.
        recipe.results().forEach(stack -> builder.output(OutputContent.fromStack(
                ContentStack.fromStack(stack), RecipeContent.MAX_CHANCE, MatchStrategy.identityAndComponent)));
        return ResolveResult.resolved(builder.build());
    }
}
