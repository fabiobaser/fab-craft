package dev.fabmods.core;

import com.mojang.logging.LogUtils;
import dev.fabmods.core.multiblock.Mbd2Definitions;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(FabCore.MOD_ID)
public class FabCore {
    public static final String MOD_ID = "fabcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FabCore(IEventBus modEventBus, ModContainer modContainer) {
        ModContent.register(modEventBus);
        Mbd2Definitions.register(modEventBus, modContainer);
        LOGGER.info("Fab Core {} loaded", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
