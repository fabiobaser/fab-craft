package dev.fabmods.crops.breeding;

import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.Chances;
import dev.fabmods.crops.genetics.Genome;
import dev.fabmods.crops.genetics.Inheritance;
import dev.fabmods.crops.genetics.NumericGene;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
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

    /** The chance that one attempt of these parents gives a child. With one parent, both are the same. */
    static double chancePerAttempt(Settings settings, Plant a, Plant b) {
        double fertility = (fertility(a) + fertility(b)) / 2.0;
        return Math.min(1, fertility * settings.breeding().chancePerFertility());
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
    static Chances<Holder.Reference<Crop>> cropsOfChild(
            HolderLookup.Provider registries, Plant a, Plant b, Predicate<Crop> growsOnSoil) {
        HolderLookup.RegistryLookup<Crop> crops = registries.lookupOrThrow(Crop.REGISTRY);
        List<CrossbreedingRecipe> recipes = registries
                .lookupOrThrow(CrossbreedingRecipe.REGISTRY)
                .listElements()
                .map(Holder.Reference::value)
                .filter(recipe -> recipe.matches(a, b))
                .toList();
        Chances<Holder.Reference<Crop>> result = new Chances<>();
        // Each recipe has its own chance, as long as they are not more than 1 together.
        double chanceLeft = 1;
        double chanceOfParents = 0;
        for (CrossbreedingRecipe recipe : recipes) {
            double chance = Math.min(chanceLeft, recipe.chance());
            chanceLeft -= chance;
            Optional<Holder.Reference<Crop>> crop =
                    crops.get(recipe.result()).filter(newCrop -> growsOnSoil.test(newCrop.value()));
            if (crop.isPresent()) {
                result.add(crop.get(), chance);
            } else {
                chanceOfParents += chance;
            }
        }
        chanceOfParents += chanceLeft;
        List<Plant> possible = Stream.of(a, b)
                .filter(plant -> growsOnSoil.test(plant.crop.value()))
                .toList();
        for (Plant parent : possible) {
            result.add(parent.crop, chanceOfParents / possible.size());
        }
        return result;
    }
}
