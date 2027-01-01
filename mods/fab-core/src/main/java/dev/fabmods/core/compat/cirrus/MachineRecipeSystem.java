package dev.fabmods.core.compat.cirrus;

import com.lowdragmc.mbd2.api.capability.recipe.RecipeCapability;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.MBDRecipeType;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.capability.recipe.FluidRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.machine.definition.MBDMachineDefinition;
import com.lowdragmc.mbd2.integration.mekanism.MekanismChemicalRecipeCapability;
import dev.fabmods.core.multiblock.RecipePages;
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
import dev.vfyjxf.cirrus.api.recipe.system.ResolveError;
import dev.vfyjxf.cirrus.api.recipe.system.ResolveResult;
import dev.vfyjxf.cirrus.api.recipe.system.RoutingRecipeView;
import dev.vfyjxf.cirrus.integration.mekanism.MekanismTypes;
import dev.vfyjxf.cirrus.recipe.system.BasicRecipeSystem;
import dev.vfyjxf.cloudlib.api.util.Namespace;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.fluids.FluidStack;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Lists;
import org.jetbrains.annotations.Nullable;

/**
 * The recipes of one machine for Calculator Cirrus. From JEI's pages it only learns what goes in and out; here it also learns
 * the time, the energy, the chances, and that a mould or photomask stays in the machine. Cirrus has no word for rotation, and
 * the fuel of a burning machine is left out.
 */
final class MachineRecipeSystem extends BasicRecipeSystem<MBDRecipe> {
    private final MBDRecipeType type;
    private final List<MachineEntry> machines;

    MachineRecipeSystem(MBDRecipeType type) {
        super(id(type));
        this.type = type;
        this.machines = MBDRegistries.MACHINE_DEFINITIONS.values().stream()
                .filter(machine -> machine.item() != null && machine.runsRecipeType(type))
                .map(MBDMachineDefinition::item)
                .<MachineEntry>map(item -> MachineEntry.fromItemStack(new ItemStack(item)))
                .toList();
    }

    static Namespace id(MBDRecipeType type) {
        return Namespace.of(type.getRegistryName().getNamespace(), type.getRegistryName().getPath());
    }

    MBDRecipeType type() {
        return type;
    }

    List<MachineEntry> machines() {
        return machines;
    }

    @Override
    public Component displayName() {
        return Component.translatable(type.getRegistryName().toLanguageKey("recipe_type"));
    }

    @Override
    public Class<?> basicType() {
        return MBDRecipe.class;
    }

    @Override
    public boolean contains(MBDRecipe recipe) {
        return recipe.recipeType == type;
    }

    @Override
    public ResourceLocation getId(MBDRecipe recipe) {
        return recipe.id;
    }

    @Override
    @Nullable
    public MBDRecipe findRecipe(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? null : findRecipe(location);
    }

    @Override
    @Nullable
    public MBDRecipe findRecipe(ResourceLocation id) {
        return recipes().filter(recipe -> id.equals(recipe.id)).findFirst().orElse(null);
    }

    @Override
    public int hash(MBDRecipe recipe) {
        return recipe.id.hashCode();
    }

    @Override
    public boolean sameRecipe(MBDRecipe a, MBDRecipe b) {
        return a.id.equals(b.id);
    }

    @Override
    public MachineEntry conventionMachine() {
        return machines.isEmpty() ? MachineEntry.empty : machines.getFirst();
    }

    @Override
    public RichIterable<MBDRecipe> allRecipes() {
        return Lists.immutable.withAll(recipes().toList());
    }

    private Stream<MBDRecipe> recipes() {
        RecipeManager manager = FabCoreCirrusPlugin.recipeManager();
        return manager == null ? Stream.empty()
                : manager.getAllRecipesFor(type).stream().map(RecipeHolder::value).filter(recipe -> !recipe.isXEIHidden);
    }

    /** No short way: it would not know the time and the energy. */
    @Override
    @Nullable
    public RoutingRecipeView routingView(ResolveContext context, MBDRecipe recipe) {
        return null;
    }

    @Override
    public ResolveResult resolveFallback(ResolveContext context, MBDRecipe recipe) {
        RecipeProjection.Builder builder = RecipeProjection.builder(RecipeEntry.of(this, recipe));
        boolean complete = true;
        for (Map.Entry<RecipeCapability<?>, List<Content>> entry : recipe.inputs.entrySet()) {
            for (Content content : entry.getValue()) {
                complete &= input(builder, recipe, entry.getKey(), content);
            }
        }
        int outputs = 0;
        for (Map.Entry<RecipeCapability<?>, List<Content>> entry : recipe.outputs.entrySet()) {
            for (Content content : entry.getValue()) {
                outputs += output(builder, recipe, entry.getKey(), content) ? 1 : 0;
            }
        }
        if (!complete || outputs == 0) {
            return ResolveResult.failed(ResolveError.unsupported);
        }
        if (recipe.duration > 0 && !RecipePages.strokes(recipe)) {
            builder.input(InputContent.fromTimeTick(recipe.duration));
        }
        return ResolveResult.resolved(builder.build());
    }

    private static long amount(MBDRecipe recipe, Content content, long amount) {
        return content.perTick ? amount * Math.max(1, recipe.duration) : amount;
    }

    /** False if the input is a thing that Cirrus would miss without knowing it. */
    private static boolean input(RecipeProjection.Builder builder, MBDRecipe recipe, RecipeCapability<?> capability, Content content) {
        // What is used up only sometimes counts as used up, so a plan never has too little.
        float chance = content.chance <= 0 ? RecipeContent.MIN_CHANCE : RecipeContent.MAX_CHANCE;
        InputContent input;
        if (capability == ItemRecipeCapability.CAP) {
            var item = ItemRecipeCapability.CAP.of(content.content);
            input = InputContent.fromItemIngredient(item.ingredient(), amount(recipe, content, item.count()), chance);
        } else if (capability == FluidRecipeCapability.CAP) {
            var fluid = FluidRecipeCapability.CAP.of(content.content);
            input = InputContent.fromFluidIngredient(fluid.ingredient(), amount(recipe, content, fluid.amount()), chance);
        } else if (capability == MekanismChemicalRecipeCapability.CAP) {
            List<ChemicalStack> stacks = MekanismChemicalRecipeCapability.CAP.of(content.content).getRepresentations();
            if (stacks.isEmpty()) {
                return false;
            }
            input = InputContent.fromTypedStackList(
                    MekanismTypes.chemicalStack, stacks, amount(recipe, content, stacks.getFirst().getAmount()), chance);
        } else if (capability == ForgeEnergyRecipeCapability.CAP) {
            builder.input(InputContent.fromEnergy(amount(recipe, content, ForgeEnergyRecipeCapability.CAP.of(content.content))));
            return true;
        } else {
            return true; // rotation
        }
        if (input.isEmpty()) {
            return false;
        }
        if (content.chance <= 0) {
            builder.input(input, ProjectionAttributes.empty(), ProjectionTags.of(ProjectionKeys.Tags.catalyst));
        } else {
            builder.input(input);
        }
        return true;
    }

    private static boolean output(RecipeProjection.Builder builder, MBDRecipe recipe, RecipeCapability<?> capability, Content content) {
        if (content.chance <= 0) {
            return false;
        }
        float chance = Math.min(RecipeContent.MAX_CHANCE, content.chance);
        OutputContent output = null;
        if (capability == ItemRecipeCapability.CAP) {
            var item = ItemRecipeCapability.CAP.of(content.content);
            ItemStack[] stacks = item.getItems();
            if (stacks.length > 0) {
                output = OutputContent.fromItemStack(stacks[0], amount(recipe, content, item.count()), chance);
            }
        } else if (capability == FluidRecipeCapability.CAP) {
            var fluid = FluidRecipeCapability.CAP.of(content.content);
            FluidStack[] stacks = fluid.getFluids();
            if (stacks.length > 0) {
                output = OutputContent.fromFluidStack(stacks[0], amount(recipe, content, fluid.amount()), chance);
            }
        } else if (capability == MekanismChemicalRecipeCapability.CAP) {
            List<ChemicalStack> stacks = MekanismChemicalRecipeCapability.CAP.of(content.content).getRepresentations();
            if (!stacks.isEmpty()) {
                ChemicalStack stack = stacks.getFirst();
                output = OutputContent.fromStack(MekanismTypes.chemicalStack, stack, amount(recipe, content, stack.getAmount()), chance);
            }
        } else if (capability == ForgeEnergyRecipeCapability.CAP) {
            output = OutputContent.fromEnergy(amount(recipe, content, ForgeEnergyRecipeCapability.CAP.of(content.content)));
        }
        if (output == null || output.isEmpty()) {
            return false;
        }
        builder.output(output);
        return true;
    }
}
