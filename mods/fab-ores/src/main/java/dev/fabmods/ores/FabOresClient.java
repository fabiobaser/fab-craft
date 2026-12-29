package dev.fabmods.ores;

import dev.fabmods.ores.prospecting.ClientVeins;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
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
    public static final ModConfigSpec.BooleanValue SHOW_MINED_VEINS = BUILDER
            .comment("Whether the world map shows veins that are marked as mined out, in gray")
            .define("show_mined_veins", true);
    public static final ModConfigSpec.IntValue MINIMAP_ICON_SIZE = BUILDER
            .comment("Size of the ore icons on the minimap. 0 keeps the veins off the minimap")
            .defineInRange("minimap_icon_size", 10, 0, 32);

    public FabOresClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, BUILDER.build());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientVeins.clear());
        modEventBus.addListener(ModConfigEvent.Reloading.class, event -> Minecraft.getInstance().execute(ClientVeins::changed));
    }
}
