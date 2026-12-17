package dev.fabmods.crops.client;

import dev.fabmods.crops.breeding.Breeding;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.genetics.GenomeText;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Shows the genome on every item that plants a crop: the seed item, and seeds of vanilla and other mods. */
final class SeedTooltip {
    private SeedTooltip() {}

    static void addGenome(ItemTooltipEvent event) {
        HolderLookup.Provider registries = event.getContext().registries();
        // There are no crops before a world is loaded.
        if (registries == null || registries.lookup(Crop.REGISTRY).isEmpty()) {
            return;
        }
        // Directly below the name.
        Breeding.Plant.ofSeed(registries, event.getItemStack())
                .ifPresent(plant -> event.getToolTip().addAll(1, GenomeText.lines(plant.genome(), true)));
    }
}
