package dev.fabmods.crops.crop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.genetics.GeneRequirements;
import dev.fabmods.crops.genetics.Genome;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.text.WordUtils;

/**
 * A crop species, loaded from {@code data/<namespace>/fabcrops/crop/<name>.json}.
 *
 * @param seed   the item of another mod or vanilla that plants this crop with its default genome. Crops that can only be
 *               bred have none.
 * @param icon   the item that pictures this crop on its seed, {@code seed} by default
 * @param plant  the block whose look the planted crop uses
 * @param soil   the blocks this crop can be planted on: a block, a list of blocks or a {@code #tag}
 * @param growthSeconds the time from planting to ripe at Growth 1
 * @param harvest the items a ripe plant gives, without seeds
 * @param genome the genes of a seed that was not bred
 * @param tier   the step of this crop in its families: a family gives only crops up to the highest tier of the parents
 *               plus 1
 * @param weight how often this crop is chosen against the other crops a family can give
 * @param requires the genes that both parents need for this crop to come from a family
 */
public record Crop(
        Optional<Item> seed,
        Optional<Item> icon,
        Block plant,
        HolderSet<Block> soil,
        float growthSeconds,
        List<Product> harvest,
        Genome genome,
        int tier,
        float weight,
        GeneRequirements requires) {
    public static final ResourceKey<Registry<Crop>> REGISTRY = ResourceKey.createRegistryKey(FabCrops.id("crop"));

    public static final Codec<Crop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("seed").forGetter(Crop::seed),
                    BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("icon").forGetter(Crop::icon),
                    BuiltInRegistries.BLOCK.byNameCodec().fieldOf("plant").forGetter(Crop::plant),
                    RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("soil").forGetter(Crop::soil),
                    Codec.floatRange(1, 1_000_000).fieldOf("growth_seconds").forGetter(Crop::growthSeconds),
                    Product.CODEC.listOf().fieldOf("harvest").forGetter(Crop::harvest),
                    Genome.CODEC.fieldOf("genome").forGetter(Crop::genome),
                    Codec.intRange(1, 1000).optionalFieldOf("tier", 1).forGetter(Crop::tier),
                    Codec.floatRange(0, 1_000_000).optionalFieldOf("weight", 1F).forGetter(Crop::weight),
                    GeneRequirements.CODEC
                            .optionalFieldOf("requires", GeneRequirements.NONE)
                            .forGetter(Crop::requires))
            .apply(instance, Crop::new));

    public boolean growsOn(BlockState state) {
        return state.is(soil);
    }

    /**
     * The name of a crop, for example "Potato Seeds". It is the translation of {@code crop.<namespace>.<name>}, or is made
     * from the name of the file if there is none.
     */
    public static Component displayName(ResourceKey<Crop> key) {
        String path = key.location().getPath();
        String name = WordUtils.capitalize(path.substring(path.lastIndexOf('/') + 1).replace('_', ' '));
        return Component.translatableWithFallback(Util.makeDescriptionId("crop", key.location()), name + " Seeds");
    }

    /** The item that pictures this crop on its seed. */
    public Optional<Item> iconItem() {
        return icon.or(() -> seed);
    }

    /**
     * A seed of this crop with the given genome. It is the vanilla (or other mod's) seed as long as the genome is the
     * default one, and a {@link SeedItem} otherwise.
     *
     * @param key the key of this crop
     */
    public ItemStack seedWith(ResourceKey<Crop> key, Genome seedGenome) {
        boolean bred = !seedGenome.equals(genome);
        if (!bred && seed.isPresent()) {
            return new ItemStack(seed.get());
        }
        ItemStack stack = SeedItem.of(key);
        if (bred) {
            stack.set(ModContent.GENOME, seedGenome);
        }
        return stack;
    }

    /** The look of the plant, from freshly planted (0) to ripe (1). Uses the {@code age} of the plant block if it has one. */
    public BlockState plantState(float progress) {
        BlockState state = plant.defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                int first = Collections.min(age.getPossibleValues());
                int last = Collections.max(age.getPossibleValues());
                return state.setValue(age, first + (int) (progress * (last - first)));
            }
        }
        return state;
    }

    /** The crop that the given item plants. */
    public static Optional<Holder.Reference<Crop>> bySeed(HolderLookup.Provider registries, ItemStack stack) {
        HolderLookup.RegistryLookup<Crop> crops = registries.lookupOrThrow(REGISTRY);
        if (stack.is(ModContent.SEED)) {
            return Optional.ofNullable(stack.get(ModContent.CROP)).flatMap(crops::get);
        }
        return crops.listElements()
                .filter(crop -> crop.value().seed().filter(stack::is).isPresent())
                .findFirst();
    }
}
