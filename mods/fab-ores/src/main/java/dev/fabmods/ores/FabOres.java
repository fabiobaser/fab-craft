package dev.fabmods.ores;

import com.mojang.logging.LogUtils;
import dev.fabmods.ores.command.FabOresCommand;
import dev.fabmods.ores.prospecting.KnownVeins;
import dev.fabmods.ores.vein.GeneratedVeins;
import dev.fabmods.ores.vein.VanillaVeins;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FabOres.MOD_ID)
public class FabOres {
    public static final String MOD_ID = "fabores";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FabOres(IEventBus modEventBus, ModContainer modContainer) {
        ModContent.register(modEventBus);
        KnownVeins.register(modEventBus);
        GeneratedVeins.register();
        VanillaVeins.register();
        NeoForge.EVENT_BUS.addListener(FabOresCommand::register);
        LOGGER.info("Fab Ores {} loaded", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
