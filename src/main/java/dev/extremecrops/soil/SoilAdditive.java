package dev.extremecrops.soil;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.extremecrops.ModContent;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/**
 * What an item adds to crop sticks when a player uses it on them. Loaded from the data map
 * {@code data/extremecrops/data_maps/item/soil_additives.json}.
 */
public record SoilAdditive(float moisture, float nutrients) {
    private static final Codec<Float> AMOUNT = Codec.floatRange(0, SoilValues.MAX);

    public static final Codec<SoilAdditive> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    AMOUNT.optionalFieldOf("moisture", 0F).forGetter(SoilAdditive::moisture),
                    AMOUNT.optionalFieldOf("nutrients", 0F).forGetter(SoilAdditive::nutrients))
            .apply(instance, SoilAdditive::new));

    /** Of all potions, which are one item, only water counts. */
    public static Optional<SoilAdditive> of(ItemStack stack) {
        if (stack.getItem() instanceof PotionItem
                && !stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                        .is(Potions.WATER)) {
            return Optional.empty();
        }
        return Optional.ofNullable(stack.getItemHolder().getData(ModContent.SOIL_ADDITIVES));
    }

    /** What is left of the item after use, for example the bucket. */
    public static ItemStack remainder(ItemStack stack) {
        return stack.getItem() instanceof PotionItem
                ? new ItemStack(Items.GLASS_BOTTLE)
                : stack.getCraftingRemainingItem();
    }

    /** Whether this still changes anything. Full sticks do not take more. */
    public boolean isUsefulFor(SoilValues soil) {
        return moisture > 0 && soil.moisture() < SoilValues.MAX || nutrients > 0 && soil.nutrients() < SoilValues.MAX;
    }
}
