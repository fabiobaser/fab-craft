package dev.fabmods.crops.crop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * An item that a ripe crop gives.
 *
 * @param count the average amount at Yield 1. It can be a fraction: 0.02 gives one item in 2 % of the harvests.
 */
public record Product(Item item, float count) {
    public static final Codec<Product> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Product::item),
                    Codec.floatRange(0, 1024).fieldOf("count").forGetter(Product::count))
            .apply(instance, Product::new));
}
