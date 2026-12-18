package dev.fabmods.crops.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** The crops that Mystical Agriculture registers. Call only when the mod is installed. */
public final class MysticalAgricultureCrops {
    private MysticalAgricultureCrops() {}

    /** The IDs of all its crops, for example {@code mysticalagriculture:iron}. */
    public static List<ResourceLocation> ids() {
        return MysticalAgricultureAPI.getCropRegistry().getCrops().stream().map(Crop::getId).toList();
    }

    /**
     * The IDs of the crops that are enabled in its configuration and whose material exists, the same as its recipe
     * conditions {@code crop_enabled} and {@code crop_has_material}. Call only once tags are loaded.
     */
    public static List<ResourceLocation> availableIds() {
        return MysticalAgricultureAPI.getCropRegistry().getCrops().stream()
                .filter(crop -> crop.isEnabled() && !crop.getCraftingMaterial().isEmpty())
                .map(Crop::getId)
                .toList();
    }
}
