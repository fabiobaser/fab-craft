package dev.fabmods.ores.vein;

import com.google.common.collect.MapMaker;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * The ores a player can search for. Copper ore and deepslate copper ore are the same ore: they share a tag
 * {@code c:ores/<name>}.
 */
public final class OreTypes {
    /** Samples take a while. The keys go with the data packs. */
    private static final Map<Vein, VeinSample> SAMPLES = new MapMaker().weakKeys().makeMap();

    private OreTypes() {
    }

    /** The veins of all layers in a dimension, by ID. */
    public static List<Holder.Reference<Vein>> veins(HolderLookup.Provider registries, ResourceKey<Level> dimension) {
        return registries.lookupOrThrow(Vein.REGISTRY).listElements()
                .filter(vein -> vein.value().layer().value().dimension() == dimension)
                .sorted((a, b) -> a.key().location().compareTo(b.key().location()))
                .toList();
    }

    /** One block for each ore of these veins, the main ores first. */
    public static List<Block> of(List<Holder.Reference<Vein>> veins) {
        List<Block> ores = new ArrayList<>();
        List<Function<Vein.Ores, Optional<Block>>> places =
                List.of(all -> Optional.of(all.main()), Vein.Ores::second, Vein.Ores::between, Vein.Ores::rare);
        places.forEach(place -> veins.forEach(vein -> place.apply(vein.value().ores())
                .filter(ore -> ores.stream().noneMatch(other -> same(ore, other)))
                .ifPresent(ores::add)));
        return ores;
    }

    /**
     * What mining these veins gives: the ores, and what has the same name as an ore in the tags {@code c:raw_materials/<name>}
     * and {@code c:gems/<name>}. Only the server knows what a block really drops.
     */
    public static Set<Item> mined(Stream<Vein> veins) {
        Set<Item> items = new LinkedHashSet<>();
        veins.flatMap(vein -> vein.ores().blocks()).distinct().forEach(ore -> {
            items.add(ore.asItem());
            ore.builtInRegistryHolder().tags().map(TagKey::location)
                    .filter(tag -> tag.getNamespace().equals("c") && tag.getPath().startsWith("ores/"))
                    .map(tag -> tag.getPath().substring("ores/".length()))
                    .flatMap(name -> Stream.of("raw_materials/" + name, "gems/" + name))
                    .map(path -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path)))
                    .forEach(tag -> BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(item -> items.add(item.value())));
        });
        items.remove(Items.AIR);
        return items;
    }

    public static boolean same(Block a, Block b) {
        return a == b || a.builtInRegistryHolder().tags()
                .filter(tag -> tag.location().getNamespace().equals("c") && tag.location().getPath().startsWith("ores/"))
                .anyMatch(b.builtInRegistryHolder()::is);
    }

    /**
     * The veins that are worth a way for this ore.
     *
     * @param minShare how much of the ore a vein needs, against the vein with the largest share of it
     */
    public static Set<ResourceLocation> richIn(Block ore, List<Holder.Reference<Vein>> veins, double minShare) {
        Map<ResourceLocation, Double> shares = veins.stream()
                .filter(vein -> vein.value().ores().blocks().anyMatch(block -> same(ore, block)))
                .collect(Collectors.toMap(vein -> vein.key().location(), vein -> share(ore, vein)));
        double most = shares.values().stream().mapToDouble(share -> share).max().orElse(0);
        return shares.keySet().stream().filter(vein -> shares.get(vein) >= minShare * most).collect(Collectors.toSet());
    }

    private static double share(Block ore, Holder.Reference<Vein> vein) {
        return SAMPLES.computeIfAbsent(vein.value(), key -> VeinSample.of(vein)).shares().entrySet().stream()
                .filter(share -> same(ore, share.getKey())).mapToDouble(Map.Entry::getValue).sum();
    }
}
