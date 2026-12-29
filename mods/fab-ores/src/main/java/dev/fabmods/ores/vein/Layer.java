package dev.fabmods.ores.vein;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.ores.FabOres;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * A kind of rock with veins of its own: {@code data/<namespace>/fabores/layer/<name>.json}. A square grid lies over the
 * dimension, and each of its cells gets one vein of the layer.
 *
 * @param dimension   the dimension it is in
 * @param replace     the blocks its veins replace
 * @param spacing     side of a grid cell in chunks
 * @param offset      blocks the middle of a vein may be away from the middle of its cell, in x and in z
 * @param emptyWeight weight of a cell without a vein, against the weights of the veins
 */
public record Layer(ResourceKey<Level> dimension, HolderSet<Block> replace, int spacing, int offset, int emptyWeight) {
    public static final ResourceKey<Registry<Layer>> REGISTRY = ResourceKey.createRegistryKey(FabOres.id("layer"));

    public static final Codec<Layer> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Layer::dimension),
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replace").forGetter(Layer::replace),
            Codec.intRange(1, 64).optionalFieldOf("spacing", 5).forGetter(Layer::spacing),
            Codec.intRange(0, 512).optionalFieldOf("offset", 12).forGetter(Layer::offset),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("empty_weight", 0).forGetter(Layer::emptyWeight)
    ).apply(i, Layer::new));

    public static Component name(Holder<Layer> layer) {
        return Component.translatable(layer.unwrapKey().orElseThrow().location().toLanguageKey("fabores.layer"));
    }
}
