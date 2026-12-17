package dev.fabmods.crops.soil;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

/** The water and fertilizer stored in crop sticks, both from 0 to {@link #MAX}. */
public record SoilValues(float moisture, float nutrients) {
    public static final float MAX = 100;
    public static final SoilValues EMPTY = new SoilValues(0, 0);

    public static final Codec<SoilValues> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.FLOAT.optionalFieldOf("moisture", 0F).forGetter(SoilValues::moisture),
                    Codec.FLOAT.optionalFieldOf("nutrients", 0F).forGetter(SoilValues::nutrients))
            .apply(instance, SoilValues::new));

    public SoilValues {
        moisture = Mth.clamp(moisture, 0, MAX);
        nutrients = Mth.clamp(nutrients, 0, MAX);
    }

    public SoilValues plus(float moreMoisture, float moreNutrients) {
        return new SoilValues(moisture + moreMoisture, nutrients + moreNutrients);
    }
}
