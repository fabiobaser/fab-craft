package dev.fabmods.crops;

import com.mojang.logging.LogUtils;
import dev.fabmods.crops.cabinet.SeedCabinetPayloads;
import dev.fabmods.crops.command.FabCropsCommand;
import dev.fabmods.crops.compat.mysticalagriculture.MysticalAgriculturePack;
import dev.fabmods.core.multiblock.Mbd2Definitions;
import dev.fabmods.crops.greenhouse.ManagedGreenhouse;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FabCrops.MOD_ID)
public class FabCrops {
    public static final String MOD_ID = "fabcrops";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FabCrops(IEventBus modEventBus, ModContainer modContainer) {
        ModContent.register(modEventBus);
        modEventBus.addListener(MysticalAgriculturePack::addPack);
        modEventBus.addListener(SeedCabinetPayloads::register);
        NeoForge.EVENT_BUS.addListener(FabCropsCommand::register);
        // The Managed Greenhouse: its MBD2 definition in assets/fabcrops/mbd2/, and its logic.
        Mbd2Definitions.register(modEventBus, modContainer, FabCrops.class);
        ManagedGreenhouse.register();
        LOGGER.info("Fab Crops {} loaded", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
