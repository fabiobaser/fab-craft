package dev.fabmods.crops.breeding;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Inheritance;
import dev.fabmods.crops.genetics.NumericGene;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Decides what grows in crossed crop sticks. */
public final class Breeding {
    /** A crop with the genome of one plant. */
    public record Plant(Holder.Reference<Crop> crop, Genome genome) {
        /** The plant that grows from an item, if it is a seed. */
        public static Optional<Plant> ofSeed(HolderLookup.Provider registries, ItemStack seed) {
            return Crop.bySeed(registries, seed)
                    .map(crop -> new Plant(
                            crop, seed.getOrDefault(ModContent.GENOME, crop.value().genome())));
        }

        boolean growsOn(BlockState soil) {
            return crop.value().growsOn(soil);
        }
    }

    private Breeding() {}

    /**
     * One attempt. One parent is copied exactly, two are crossed.
     *
     * @param parents    at most two ripe plants
     * @param fertilized whether the parents give their nutrients for more good mutations
     * @param infested   whether at least one parent is infested by weeds, which makes all mutations more likely
     * @param soil       the block below the sticks, which the new plant must grow on
     */
    public static Optional<Plant> attempt(
            HolderLookup.Provider registries,
            List<Plant> parents,
            boolean fertilized,
            boolean infested,
            BlockState soil,
            RandomSource random) {
        if (parents.isEmpty()) {
            return Optional.empty();
        }
        Plant a = parents.getFirst();
        Plant b = parents.getLast();

        Settings settings = Settings.get(registries);
        if (random.nextDouble() >= chancePerAttempt(settings, a, b)) {
            return Optional.empty();
        }
        if (parents.size() == 1) {
            return Optional.of(a).filter(plant -> plant.growsOn(soil));
        }
        Inheritance inheritance = inheritance(settings, fertilized, infested);
        return cropsOfChild(registries, a, b, crop -> crop.growsOn(soil))
                .pick(random)
                .map(crop -> new Plant(crop, inheritance.child(a.genome(), b.genome(), random)));
    }

    /**
     * The chance that one attempt, in one growth tick, of these parents gives a child. With one parent, both are the
     * same. The setting is per 5 seconds, so it does not depend on the tick interval.
     */
    static double chancePerAttempt(Settings settings, Plant a, Plant b) {
        double fertility = (fertility(a) + fertility(b)) / 2.0;
        return settings.growth().chancePerTick(fertility * settings.breeding().chancePerFertility());
    }

    private static int fertility(Plant plant) {
        return NumericGene.express(plant.genome.fertility());
    }

    static Inheritance inheritance(Settings settings, boolean fertilized, boolean infested) {
        Inheritance inheritance = settings.mutation();
        if (infested) {
            inheritance = inheritance.withMutationFactor(settings.weeds().infestedMutationMultiplier());
        }
        return fertilized
                ? inheritance.withImprovementFactor(settings.breeding().fertilizerMultiplier())
                : inheritance;
    }

    /**
     * The crop of a child of two parents. If it can be none at all, the chances are missing to 1.
     *
     * @param growsOnSoil whether a crop can grow on the soil of the child
     */
    public static Chances<Holder.Reference<Crop>> cropsOfChild(
            HolderLookup.Provider registries, Plant a, Plant b, Predicate<Crop> growsOnSoil) {
        return cropsOfChild(registries, a, b, growsOnSoil, CropFamily.all(registries));
    }

    /**
     * The crop of a child of two parents, with the given families and the crossbreeding recipes of the registry.
     *
     * @param growsOnSoil whether a crop can grow on the soil of the child
     */
    public static Chances<Holder.Reference<Crop>> cropsOfChild(
            HolderLookup.Provider registries,
            Plant a,
            Plant b,
            Predicate<Crop> growsOnSoil,
            List<CropFamily> families) {
        List<CrossbreedingRecipe> recipes = registries
                .lookupOrThrow(CrossbreedingRecipe.REGISTRY)
                .listElements()
                .map(Holder.Reference::value)
                .toList();
        return cropsOfChild(registries, a, b, growsOnSoil, families, recipes);
    }

    /**
     * The crop of a child of two parents, with the given families and recipes. First come the crossbreeding recipes, each with its
     * own chance. The rest is split evenly over the crops of the families both parents share that grow on the soil, the
     * parent crops included; if they share none, over the parent crops.
     *
     * @param growsOnSoil whether a crop can grow on the soil of the child
     */
    public static Chances<Holder.Reference<Crop>> cropsOfChild(
            HolderLookup.Provider registries,
            Plant a,
            Plant b,
            Predicate<Crop> growsOnSoil,
            List<CropFamily> families,
            List<CrossbreedingRecipe> allRecipes) {
        HolderLookup.RegistryLookup<Crop> crops = registries.lookupOrThrow(Crop.REGISTRY);
        List<CrossbreedingRecipe> recipes =
                allRecipes.stream().filter(recipe -> recipe.matches(a, b)).toList();
        Chances<Holder.Reference<Crop>> result = new Chances<>();
        // Each recipe has its own chance, as long as they are not more than 1 together.
        double chanceLeft = 1;
        double chanceOfRest = 0;
        for (CrossbreedingRecipe recipe : recipes) {
            double chance = Math.min(chanceLeft, recipe.chance());
            chanceLeft -= chance;
            Optional<Holder.Reference<Crop>> crop =
                    crops.get(recipe.result()).filter(newCrop -> growsOnSoil.test(newCrop.value()));
            if (crop.isPresent()) {
                result.add(crop.get(), chance);
            } else {
                chanceOfRest += chance;
            }
        }

        chanceOfRest += chanceLeft;
        List<Holder.Reference<Crop>> possible = restCrops(a, b, growsOnSoil, families);
        for (Holder.Reference<Crop> crop : possible) {
            result.add(crop, chanceOfRest / possible.size());
        }
        return result;
    }

    /**
     * The crops that share the chance left after the recipes, each once. If both parents share families: all their members
     * that grow on the soil and whose genes both parents have; the parent crops need only the soil. Otherwise the parent
     * crops that grow on the soil.
     */
    private static List<Holder.Reference<Crop>> restCrops(
            Plant a, Plant b, Predicate<Crop> growsOnSoil, List<CropFamily> families) {
        Stream<Holder.Reference<Crop>> fromFamilies = families.stream()
                .filter(family -> family.contains(a.crop) && family.contains(b.crop))
                .flatMap(family -> family.members().stream())
                .filter(crop -> crop.value().requires().areMetBy(a.genome)
                        && crop.value().requires().areMetBy(b.genome));
        Map<ResourceKey<Crop>, Holder.Reference<Crop>> crops = new LinkedHashMap<>();
        Stream.concat(Stream.of(a.crop, b.crop), fromFamilies)
                .filter(crop -> growsOnSoil.test(crop.value()))
                .forEach(crop -> crops.putIfAbsent(crop.key(), crop));
        return List.copyOf(crops.values());
    }
}
