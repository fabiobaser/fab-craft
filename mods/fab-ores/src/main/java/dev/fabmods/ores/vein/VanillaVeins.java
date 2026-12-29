package dev.fabmods.ores.vein;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/** Whether Minecraft's own large ore veins generate in the running world; NoiseGeneratorSettingsMixin asks it. */
public final class VanillaVeins {
    private static volatile boolean enabled = true;

    private VanillaVeins() {
    }

    public static void register() {
        // Before the levels exist, so before the first chunk.
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class,
                event -> enabled = Settings.get(event.getServer().registryAccess()).vanillaOreVeins());
    }

    public static boolean enabled() {
        return enabled;
    }
}
