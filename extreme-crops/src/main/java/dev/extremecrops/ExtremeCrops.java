package dev.extremecrops;

import com.mojang.logging.LogUtils;
import dev.extremecrops.command.ExtremeCropsCommand;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(ExtremeCrops.MOD_ID)
public class ExtremeCrops {
    public static final String MOD_ID = "extremecrops";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ExtremeCrops(IEventBus modEventBus, ModContainer modContainer) {
        ModContent.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(ExtremeCropsCommand::register);
        LOGGER.info("Extreme Crops {} loaded", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
