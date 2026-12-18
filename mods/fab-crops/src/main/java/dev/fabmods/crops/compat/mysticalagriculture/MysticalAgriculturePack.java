package dev.fabmods.crops.compat.mysticalagriculture;

import dev.fabmods.crops.FabCrops;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * The built-in data pack with the crops of Mystical Agriculture: their crop files, the family tags, and files that take
 * away MA's recipes for seeds. The build makes it from a table (see {@code MysticalAgricultureGenerator} in
 * build-logic). It is always on when Mystical Agriculture is installed, and above the data of the mods, so that its
 * recipe files win over MA's. A modpack can bring a seed recipe back with a data pack of its own.
 */
public final class MysticalAgriculturePack {
    public static final String MOD_ID = "mysticalagriculture";
    static final String PATH = "data/fabcrops/datapacks/mystical_agriculture";

    private MysticalAgriculturePack() {}

    public static void addPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA || !ModList.get().isLoaded(MOD_ID)) {
            return;
        }
        event.addPackFinders(
                FabCrops.id(PATH),
                PackType.SERVER_DATA,
                Component.literal("Fab Crops: Mystical Agriculture"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.TOP);
    }
}
