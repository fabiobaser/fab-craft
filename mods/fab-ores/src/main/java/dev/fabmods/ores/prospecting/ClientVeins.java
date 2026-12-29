package dev.fabmods.ores.prospecting;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/** The client's copy of the player's {@link KnownVeins}, for the map. */
public final class ClientVeins {
    private static final Set<KnownVeins.Known> VEINS = new CopyOnWriteArraySet<>();

    private static Runnable listener = () -> {
    };

    private ClientVeins() {
    }

    static void receive(List<KnownVeins.Known> veins, boolean replace) {
        if (replace) {
            VEINS.clear();
        }
        VEINS.addAll(veins);
        listener.run();
    }

    public static void clear() {
        VEINS.clear();
    }

    public static Collection<KnownVeins.Known> all() {
        return VEINS;
    }

    /** @param newListener called on the client's thread after veins arrived */
    public static void listen(Runnable newListener) {
        listener = newListener;
    }
}
