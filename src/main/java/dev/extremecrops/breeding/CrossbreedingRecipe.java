package dev.extremecrops.breeding;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.crop.Crop;
import dev.extremecrops.genetics.GeneRequirements;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * A way to breed a new crop, loaded from {@code data/<namespace>/extremecrops/crossbreeding/<name>.json}. Crops are named
 * by their key, so a recipe with a crop that does not exist does no harm: it just never happens.
 *
 * @param parents  the two parent crops, in any order
 * @param chance   the chance that a child of these parents is the new crop
 * @param requires the genes that both parents need
 */
public record CrossbreedingRecipe(
        List<ResourceKey<Crop>> parents, ResourceKey<Crop> result, float chance, GeneRequirements requires) {
    public static final ResourceKey<Registry<CrossbreedingRecipe>> REGISTRY =
            ResourceKey.createRegistryKey(ExtremeCrops.id("crossbreeding"));

    public static final Codec<CrossbreedingRecipe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    ResourceKey.codec(Crop.REGISTRY)
                            .listOf(2, 2)
                            .fieldOf("parents")
                            .forGetter(CrossbreedingRecipe::parents),
                    ResourceKey.codec(Crop.REGISTRY).fieldOf("result").forGetter(CrossbreedingRecipe::result),
                    Codec.floatRange(0, 1).fieldOf("chance").forGetter(CrossbreedingRecipe::chance),
                    GeneRequirements.CODEC
                            .optionalFieldOf("requires", GeneRequirements.NONE)
                            .forGetter(CrossbreedingRecipe::requires))
            .apply(instance, CrossbreedingRecipe::new));

    boolean matches(Breeding.Plant a, Breeding.Plant b) {
        ResourceKey<Crop> first = parents.get(0);
        ResourceKey<Crop> second = parents.get(1);
        boolean rightCrops = a.crop().is(first) && b.crop().is(second) || a.crop().is(second) && b.crop().is(first);
        return rightCrops && requires.areMetBy(a.genome()) && requires.areMetBy(b.genome());
    }
}
