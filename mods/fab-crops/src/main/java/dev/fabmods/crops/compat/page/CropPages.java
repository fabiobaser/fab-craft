package dev.fabmods.crops.compat.page;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.Settings;
import dev.fabmods.crops.breeding.CrossbreedingRecipe;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.CropFamily;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** All pages of this mod, by category. */
public record CropPages(List<CropPage> crops, List<FamilyPage> families, List<CrossbreedingPage> crossbreeding) {
    /** A tab of the recipe viewer. Crop sticks are the workstation of all of them. */
    public enum Category {
        CROP("crop") {
            @Override
            public ItemLike icon() {
                return Items.WHEAT;
            }
        },
        CROSSBREEDING("crossbreeding"),
        FAMILY("family");

        private final ResourceLocation id;

        Category(String id) {
            this.id = FabCrops.id(id);
        }

        public ResourceLocation id() {
            return id;
        }

        public Component title() {
            return Component.translatable(id.toLanguageKey("emi.category"));
        }

        public ItemLike icon() {
            return ModContent.CROP_STICKS_ITEM.get();
        }
    }

    public static CropPages of(HolderLookup.Provider registries) {
        HolderLookup.RegistryLookup<Crop> crops = registries.lookupOrThrow(Crop.REGISTRY);
        Settings settings = Settings.get(registries);
        List<CropFamily> families = CropFamily.all(registries);
        return new CropPages(
                crops.listElements().map(crop -> new CropPage(crop, settings, families)).toList(),
                families.stream().flatMap(family -> FamilyPage.of(family).stream()).toList(),
                registries.lookupOrThrow(CrossbreedingRecipe.REGISTRY)
                        .listElements()
                        .flatMap(recipe -> CrossbreedingPage.of(recipe, crops).stream())
                        .toList());
    }

    public List<? extends RecipePage> of(Category category) {
        return switch (category) {
            case CROP -> crops;
            case CROSSBREEDING -> crossbreeding;
            case FAMILY -> families;
        };
    }
}
