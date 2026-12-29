package dev.fabmods.ores;

import dev.fabmods.ores.compat.xaero.XaeroVeins;
import dev.fabmods.ores.prospecting.ClientVeins;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = FabOres.MOD_ID, dist = Dist.CLIENT)
public class FabOresClient {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    /** The button on the world map switches it. */
    public static final ModConfigSpec.BooleanValue SHOW_VEINS_ON_MAP = BUILDER
            .comment("Whether the world map shows the ore veins that prospectors found")
            .define("show_veins_on_map", true);

    public FabOresClient(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, BUILDER.build());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientVeins.clear());
        if (ModList.get().isLoaded("xaeroworldmap")) {
            XaeroVeins.register();
        }
    }
}
