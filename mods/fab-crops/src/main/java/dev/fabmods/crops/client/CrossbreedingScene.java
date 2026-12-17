package dev.fabmods.crops.client;

import dev.fabmods.crops.crop.Crop;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;

/**
 * A 3D picture of the crossbreeding setup: the two parents, ripe, on their soil, with crossed crop sticks between them.
 * An optional mod draws it (LDLib2), so views such as EMI ask {@link #create} and show nothing when it is empty.
 */
public interface CrossbreedingScene {
    /** Draws the scene into the given area of the screen, slowly turning. */
    void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTick);

    @FunctionalInterface
    interface Factory {
        CrossbreedingScene create(List<Holder.Reference<Crop>> parents, Holder.Reference<Crop> child);
    }

    static void setFactory(Factory factory) {
        Holder_.factory = factory;
    }

    static boolean isAvailable() {
        return Holder_.factory != null;
    }

    static Optional<CrossbreedingScene> create(List<Holder.Reference<Crop>> parents, Holder.Reference<Crop> child) {
        return Optional.ofNullable(Holder_.factory).map(factory -> factory.create(parents, child));
    }

    /** Interfaces cannot have fields that change. */
    final class Holder_ {
        private static Factory factory;

        private Holder_() {}
    }
}
