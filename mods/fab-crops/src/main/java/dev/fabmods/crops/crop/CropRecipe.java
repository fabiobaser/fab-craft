package dev.fabmods.crops.crop;

import dev.fabmods.crops.Settings;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
import dev.fabmods.crops.genetics.NumericGene;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Growing and breeding as recipes with whole amounts, for mods that plan with recipes. The plants stay in the field, so they
 * are needed but not used up. Chances only cost time: a breeding recipe gives its seed for certain.
 *
 * @param plants  the plants that are needed: for each the seeds that will do
 * @param results what one run gives
 * @param ticks   the time of one run, 0 if it depends on luck
 */
public record CropRecipe(ResourceLocation id, List<List<ItemStack>> plants, List<ItemStack> results, int ticks) {
    /** The most harvests in one recipe, for products that come only sometimes. */
    private static final int MAX_HARVESTS = 64;

    /** The harvest of every crop. */
    public static List<CropRecipe> growing(HolderLookup.Provider registries) {
        Settings settings = Settings.get(registries);
        return registries.lookupOrThrow(Crop.REGISTRY).listElements()
                .filter(crop -> crop.value().harvest().stream().anyMatch(product -> product.count() > 0))
                .map(crop -> growing(crop, settings))
                .toList();
    }

    private static CropRecipe growing(Holder.Reference<Crop> crop, Settings settings) {
        List<Product> products = crop.value().harvest().stream().filter(product -> product.count() > 0).toList();
        int harvests = IntStream.rangeClosed(1, MAX_HARVESTS)
                .filter(runs -> products.stream().allMatch(product -> isWhole(product.count() * runs)))
                .findFirst()
                .orElse(MAX_HARVESTS);
        List<ItemStack> results = products.stream()
                .map(product -> new ItemStack(product.item(), Math.round(product.count() * harvests)))
                .filter(stack -> !stack.isEmpty())
                .toList();
        float seconds = crop.value().growthSeconds()
                / settings.growth().speed(NumericGene.express(crop.value().genome().growth()));
        return new CropRecipe(
                crop.key().location().withPrefix("crop/"), List.of(seeds(crop)), results, Math.round(seconds * 20 * harvests));
    }

    private static boolean isWhole(float count) {
        return count >= 1 && Math.abs(count - Math.round(count)) < 0.01F;
    }

    /** Every way to breed a seed: the crossbreeding recipes, and each tier of a family from the tier before it. */
    public static List<CropRecipe> breeding(HolderLookup.Provider registries) {
        HolderLookup.RegistryLookup<Crop> crops = registries.lookupOrThrow(Crop.REGISTRY);
        List<CropRecipe> recipes = new ArrayList<>();
        registries.lookupOrThrow(CrossbreedingRecipe.REGISTRY).listElements().forEach(holder -> {
            CrossbreedingRecipe recipe = holder.value();
            List<List<ItemStack>> parents =
                    recipe.parents().stream().flatMap(key -> crops.get(key).stream()).map(CropRecipe::seeds).toList();
            if (recipe.chance() > 0 && parents.size() == recipe.parents().size() && crops.get(recipe.result()).isPresent()) {
                recipes.add(new CropRecipe(
                        holder.key().location().withPrefix("crossbreeding/"), parents, List.of(SeedItem.of(recipe.result())), 0));
            }
        });
        for (CropFamily family : CropFamily.all(registries)) {
            for (Holder.Reference<Crop> crop : family.members()) {
                int tier = crop.value().tier();
                Optional<Integer> before = family.members().stream()
                        .map(member -> member.value().tier()).filter(other -> other < tier).max(Integer::compare);
                before.ifPresent(parentTier -> {
                    List<ItemStack> parents = family.members().stream()
                            .filter(member -> member.value().tier() == parentTier)
                            .flatMap(member -> seeds(member).stream())
                            .toList();
                    ResourceLocation id = crop.key().location()
                            .withPrefix("family/" + family.key().location().toString().replace(':', '/') + "/");
                    recipes.add(new CropRecipe(id, List.of(parents, parents), List.of(SeedItem.of(crop.key())), 0));
                });
            }
        }
        return recipes;
    }

    /** What plants this crop: our seed, and the item of vanilla or another mod. */
    private static List<ItemStack> seeds(Holder.Reference<Crop> crop) {
        List<ItemStack> seeds = new ArrayList<>();
        crop.value().seed().ifPresent(item -> seeds.add(new ItemStack(item)));
        seeds.add(SeedItem.of(crop.key()));
        return seeds;
    }
}
