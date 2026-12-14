package dev.extremecrops.crop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.genetics.Genome;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A crop species, loaded from {@code data/<namespace>/extremecrops/crop/<name>.json}.
 *
 * @param seed   the item that plants this crop
 * @param plant  the block whose look the planted crop uses
 * @param soil   the blocks this crop can be planted on: a block, a list of blocks or a {@code #tag}
 * @param genome the genes of a seed that was not bred
 */
public record Crop(Item seed, Block plant, HolderSet<Block> soil, Genome genome) {
    public static final ResourceKey<Registry<Crop>> REGISTRY = ResourceKey.createRegistryKey(ExtremeCrops.id("crop"));

    public static final Codec<Crop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("seed").forGetter(Crop::seed),
                    BuiltInRegistries.BLOCK.byNameCodec().fieldOf("plant").forGetter(Crop::plant),
                    RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("soil").forGetter(Crop::soil),
                    Genome.CODEC.fieldOf("genome").forGetter(Crop::genome))
            .apply(instance, Crop::new));

    public boolean growsOn(BlockState state) {
        return state.is(soil);
    }

    public static Optional<Holder.Reference<Crop>> bySeed(HolderLookup.Provider registries, ItemStack stack) {
        return registries
                .lookupOrThrow(REGISTRY)
                .listElements()
                .filter(crop -> stack.is(crop.value().seed()))
                .findFirst();
    }
}
