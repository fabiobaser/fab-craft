package dev.fabmods.ores.prospecting;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The client's copy of the player's {@link KnownVeins}, for the map. */
public final class ClientVeins {
    private static final Map<KnownVeins.Place, KnownVeins.Known> VEINS = new LinkedHashMap<>();
    private static Runnable listener = () -> {
    };

    private ClientVeins() {
    }

    static void receive(List<KnownVeins.Known> veins, boolean replace) {
        if (replace) {
            VEINS.clear();
        }
        veins.forEach(vein -> VEINS.put(vein.place(), vein));
        changed();
    }

    public static void clear() {
        VEINS.clear();
    }

    public static Collection<KnownVeins.Known> all() {
        return VEINS.values();
    }

    /** Veins or the settings of the map changed. */
    public static void changed() {
        listener.run();
    }

    /** @param newListener called on the client's thread after a change */
    public static void listen(Runnable newListener) {
        listener = newListener;
    }
}
