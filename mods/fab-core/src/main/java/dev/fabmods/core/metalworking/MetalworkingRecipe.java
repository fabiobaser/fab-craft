package dev.fabmods.core.metalworking;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.ModContent;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * A metal part made by hand on the Metalworking Bench: {@code count} of the material and one use of the tool give the
 * result. JSON (type {@code fabcore:metalworking}):
 *
 * <pre>{"ingredient": {"tag": "c:ingots/copper"}, "count": 2, "tool": {"tag": "fabcore:tools/hammer"},
 *  "tool_damage": 1, "result": {"id": "ftbmaterials:copper_plate"}}</pre>
 *
 * {@code count} and {@code tool_damage} default to 1.
 */
public record MetalworkingRecipe(Ingredient ingredient, int count, Ingredient tool, int toolDamage, ItemStack result)
        implements Recipe<MetalworkingInput> {

    public static final MapCodec<MetalworkingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(MetalworkingRecipe::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(MetalworkingRecipe::count),
            Ingredient.CODEC_NONEMPTY.fieldOf("tool").forGetter(MetalworkingRecipe::tool),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("tool_damage", 1).forGetter(MetalworkingRecipe::toolDamage),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(MetalworkingRecipe::result)
    ).apply(i, MetalworkingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MetalworkingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, MetalworkingRecipe::ingredient,
            ByteBufCodecs.VAR_INT, MetalworkingRecipe::count,
            Ingredient.CONTENTS_STREAM_CODEC, MetalworkingRecipe::tool,
            ByteBufCodecs.VAR_INT, MetalworkingRecipe::toolDamage,
            ItemStack.STREAM_CODEC, MetalworkingRecipe::result,
            MetalworkingRecipe::new);

    /** Whether the material is this recipe's, in any amount: then the bench lists the recipe. */
    public boolean accepts(ItemStack material) {
        return !material.isEmpty() && ingredient.test(material);
    }

    /** Whether the bench can make the part now: enough material and the right tool. */
    @Override
    public boolean matches(MetalworkingInput input, Level level) {
        return accepts(input.material()) && input.material().getCount() >= count && hasTool(input.tool());
    }

    public boolean hasTool(ItemStack tool) {
        return !tool.isEmpty() && this.tool.test(tool);
    }

    @Override
    public ItemStack assemble(MetalworkingInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModContent.METALWORKING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModContent.METALWORKING.get();
    }

    public static final class Serializer implements RecipeSerializer<MetalworkingRecipe> {
        @Override
        public MapCodec<MetalworkingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MetalworkingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
