package dev.fabmods.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.ModContent;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * The ingredient {@code fabcore:wafer}: an item with one wafer type, {@code {"type": "fabcore:wafer", "item":
 * "fabcore:exposed_wafer", "wafer_type": "logic"}}. As an input it matches only that type; as an output (Multiblocked2
 * makes outputs from {@link #getItems()}) it gives the item with that type.
 *
 * <p>NeoForge's {@code neoforge:components} does the same, but its item list needs a registry to decode, and
 * Multiblocked2 loads the recipes of its recipe types without one: it drops such an entry without a word. This codec
 * names the item by its ID, which decodes everywhere.
 */
public record WaferIngredient(Item item, String waferType) implements ICustomIngredient {
    public static final MapCodec<WaferIngredient> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(WaferIngredient::item),
            Codec.STRING.fieldOf("wafer_type").forGetter(WaferIngredient::waferType)
    ).apply(i, WaferIngredient::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, WaferIngredient> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), WaferIngredient::item,
            ByteBufCodecs.STRING_UTF8, WaferIngredient::waferType,
            WaferIngredient::new);
    public static final IngredientType<WaferIngredient> TYPE = new IngredientType<>(CODEC, STREAM_CODEC);

    /** The ingredient for {@code item} with the wafer type {@code waferType}. */
    public static Ingredient of(ItemLike item, String waferType) {
        return new WaferIngredient(item.asItem(), waferType).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(item) && waferType.equals(stack.get(ModContent.WAFER_TYPE.get()));
    }

    @Override
    public Stream<ItemStack> getItems() {
        ItemStack stack = new ItemStack(item);
        stack.set(ModContent.WAFER_TYPE.get(), waferType);
        return Stream.of(stack);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return ModContent.WAFER_INGREDIENT.get();
    }
}
