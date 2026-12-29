package dev.fabmods.ores.prospecting;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** The client's copy of the player's {@link KnownVeins}, for the map. */
public final class ClientVeins {
    private static final Set<KnownVeins.Known> VEINS = new CopyOnWriteArraySet<>();

    private ClientVeins() {
    }

    static void receive(List<KnownVeins.Known> veins, boolean replace) {
        if (replace) {
            VEINS.clear();
        }
        VEINS.addAll(veins);
    }

    public static void clear() {
        VEINS.clear();
    }

    public static List<KnownVeins.Known> in(ResourceKey<Level> dimension) {
        return VEINS.stream().filter(vein -> vein.dimension() == dimension).toList();
    }
}
