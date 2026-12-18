package dev.fabmods.crops.crop;

import java.util.Comparator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import org.apache.commons.lang3.text.WordUtils;

/**
 * A family of crops: a tag of the crop registry, in {@code data/<namespace>/tags/fabcrops/crop/<family>.json}. Two
 * parents in the same family can give another crop of it.
 *
 * @param members the crops of the family, by tier and then by name
 */
public record CropFamily(TagKey<Crop> key, List<Holder.Reference<Crop>> members) {
    private static final Comparator<Holder.Reference<Crop>> BY_TIER = Comparator.<Holder.Reference<Crop>>comparingInt(
                    crop -> crop.value().tier())
            .thenComparing(crop -> crop.key().location());

    /** All families, by name of their tag. */
    public static List<CropFamily> all(HolderLookup.Provider registries) {
        return registries
                .lookupOrThrow(Crop.REGISTRY)
                .listTags()
                .map(tag -> new CropFamily(
                        tag.key(),
                        tag.stream()
                                .filter(holder -> holder instanceof Holder.Reference<Crop>)
                                .map(holder -> (Holder.Reference<Crop>) holder)
                                .sorted(BY_TIER)
                                .toList()))
                .filter(family -> !family.members.isEmpty())
                .sorted(Comparator.comparing(family -> family.key.location()))
                .toList();
    }

    /** The families of one crop. */
    public static List<CropFamily> of(HolderLookup.Provider registries, Holder<Crop> crop) {
        return all(registries).stream().filter(family -> family.contains(crop)).toList();
    }

    public boolean contains(Holder<Crop> crop) {
        return members.stream().anyMatch(member -> member.key().equals(crop.unwrapKey().orElse(null)));
    }

    /**
     * The name of the family, for example "Metal". It is the translation of {@code family.<namespace>.<name>}, or is
     * made from the name of the tag if there is none.
     */
    public Component displayName() {
        String path = key.location().getPath();
        String name = WordUtils.capitalize(path.substring(path.lastIndexOf('/') + 1).replace('_', ' '));
        return Component.translatableWithFallback(Util.makeDescriptionId("family", key.location()), name);
    }
}
